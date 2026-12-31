package dev.mygo

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState

/**
 * AudioControls keeps the system's media session for what the app plays: the
 * media keys, a headset's buttons, the lock screen and the notification reach
 * the player through `onAction`, as if the app's own controls were pressed.
 * While music plays, PlaybackService holds the app in the foreground with a
 * MediaStyle notification built from what is set here.
 */
object AudioControls {
    // onAction is what the media keys, the notification and the lock screen
    // ask: "play"/"pause", "next", "prev", "seek" (seconds), "mode" or "stop".
    var onAction: ((String, Double) -> Unit)? = null

    private var session: MediaSession? = null

    /** Whether the player is playing, as last told to state. */
    internal var playing = false
        private set
    internal var positionMs = 0L
        private set
    internal var title = ""
        private set
    internal var artist = ""
        private set
    internal var album = ""
        private set
    internal var art: Bitmap? = null
        private set
    internal var durationMs = 0L
        private set

    internal val mediaSession: MediaSession? get() = session

    private fun ensureSession(context: Context) {
        if (session != null) return
        val s = MediaSession(context.applicationContext, "MySpotifyAudio")
        s.setFlags(MediaSession.FLAG_HANDLES_MEDIA_BUTTONS or MediaSession.FLAG_HANDLES_TRANSPORT_CONTROLS)
        s.setCallback(object : MediaSession.Callback() {
            override fun onPlay() { onAction?.invoke("play", 0.0) }
            override fun onPause() { onAction?.invoke("pause", 0.0) }
            override fun onSkipToNext() { onAction?.invoke("next", 0.0) }
            override fun onSkipToPrevious() { onAction?.invoke("prev", 0.0) }
            override fun onSeekTo(pos: Long) { onAction?.invoke("seek", pos / 1000.0) }
            override fun onStop() { onAction?.invoke("pause", 0.0) }
        })
        s.isActive = true
        session = s
    }

    /** start makes the session that hears the media keys and prepares notifications. */
    fun start(context: Context) {
        ensureSession(context)
        PlaybackService.ensureChannel(context)
    }

    /** stop lets the session, the notification and the foreground service go. */
    fun stop(context: Context) {
        session?.isActive = false
        session?.release()
        session = null
        playing = false
        positionMs = 0
        PlaybackService.stop(context)
    }

    /** meta names what plays to the system. */
    fun meta(context: Context, t: String, a: String, al: String, art: Bitmap?, durMs: Long) {
        title = t
        artist = a
        album = al
        this.art = art
        durationMs = durMs
        val s = session ?: return
        s.setMetadata(
            MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, t)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, a)
                .putString(MediaMetadata.METADATA_KEY_ALBUM, al)
                .putLong(MediaMetadata.METADATA_KEY_DURATION, durMs)
                .also { if (art != null) it.putBitmap(MediaMetadata.METADATA_KEY_ART, art) }
                .build(),
        )
        PlaybackService.refresh(context)
    }

    /** state tells the system whether it plays and where it is. */
    fun state(context: Context, isPlaying: Boolean, posMs: Long, notify: Boolean) {
        playing = isPlaying
        positionMs = posMs
        val s = session ?: return
        val actions = PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_SKIP_TO_NEXT or
            PlaybackState.ACTION_SKIP_TO_PREVIOUS or PlaybackState.ACTION_SEEK_TO
        val st = if (isPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED
        s.setPlaybackState(
            PlaybackState.Builder()
                .setActions(actions)
                .setState(st, posMs, if (isPlaying) 1f else 0f)
                .build(),
        )
        if (isPlaying) PlaybackService.holdForeground(context) else PlaybackService.refresh(context)
    }

    /** forget clears what was shown of the track let go. */
    fun forget() {
        playing = false
    }
}
