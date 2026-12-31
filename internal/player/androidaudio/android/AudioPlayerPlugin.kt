package dev.mygo

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Base64
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.drm.DefaultDrmSessionManager
import androidx.media3.exoplayer.drm.DrmSessionManagerProvider
import androidx.media3.exoplayer.drm.ExoMediaDrm
import androidx.media3.exoplayer.drm.FrameworkMediaDrm
import androidx.media3.exoplayer.drm.MediaDrmCallback
import androidx.media3.exoplayer.drm.MediaDrmCallbackException
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * AudioPlayerPlugin plays the app's tracks in the app itself on Android, in
 * place of the hidden web view the desktops use: Media3's ExoPlayer reads
 * the app's local HLS manifests and files, and decrypts them with Widevine
 * through the system's MediaDrm, asking for the licences at the app's
 * /license as the page does. Go drives it with calls (load, play, pause,
 * seek, volume, rate, unload, meta, stop) and hears it through "event"
 * events shaped as the ones the page posts to /event.
 */
@OptIn(UnstableApi::class)
class AudioPlayerPlugin : MyGoPlugin {
    private var player: ExoPlayer? = null
    private var base = ""
    private var gen = 0
    private var want = false      // the app asked it to play and has not paused it since
    private var audible = false   // it was playing, to tell a pause that ends it
    private var replacing = false // an old track is being unloaded for the next one
    private var asked = 0
    private var endSeq = 0
    private var durationMs = 0L
    private var askedNotes = false
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            val p = player ?: return
            if (gen != 0 && p.isPlaying) emit("time", p.currentPosition / 1000.0)
            handler.postDelayed(this, 250)
        }
    }
    // endStop lets the foreground service go once a track ended (or was
    // unloaded) and nothing followed: the next track cancels it as soon as
    // it is asked to play. Stopping it on every track change would make
    // Android 12+ refuse to start it again from the background.
    private val endStop = Runnable {
        if (player?.isPlaying != true) {
            AudioControls.forget()
            AudioControls.state(PluginHost.context, false, player?.currentPosition ?: 0, true)
        }
    }

    // pauseStop lets the foreground service go shortly after the app
    // paused, unless a track change follows (Go pauses the old track just
    // before unloading it for the next one).
    private val pauseStop = Runnable {
        if (!replacing && player?.isPlaying != true) {
            AudioControls.state(PluginHost.context, false, player?.currentPosition ?: 0, true)
        }
    }

    private fun cancelPauseStop() {
        handler.removeCallbacks(pauseStop)
    }

    private fun stopSoon() {
        cancelPauseStop()
        handler.postDelayed(pauseStop, 400)
    }

    private fun holdForeground() {
        cancelEndStop()
        handler.postDelayed(endStop, 10000)
    }

    private fun cancelEndStop() {
        handler.removeCallbacks(endStop)
    }

    private fun emit(type: String, t: Double = 0.0, msg: String = "", seq: Int = 0) {
        PluginHost.emit(
            "androidaudio", "event",
            JSONObject().put("gen", gen).put("type", type).put("t", t).put("msg", msg).put("seq", seq),
        )
    }

    override fun call(method: String, args: JSONObject, reply: PluginReply) {
        when (method) {
            "start" -> { start(args); reply.success(null) }
            "stop" -> { stop(); reply.success(null) }
            "load" -> { load(args); reply.success(null) }
            "play" -> { play(args); reply.success(null) }
            "pause" -> { pause(args); reply.success(null) }
            "seek" -> { seek(args); reply.success(null) }
            "volume" -> { player?.volume = args.optDouble("v", 1.0).toFloat().coerceIn(0f, 1f); reply.success(null) }
            "rate" -> { rate(args); reply.success(null) }
            "unload" -> { if (args.optInt("gen") == gen) unload(); reply.success(null) }
            "meta" -> { meta(args); reply.success(null) }
            "modes" -> reply.success(null)
            "leave" -> reply.success(null)
            "pickFolder" -> { LocalMusic.pick(PluginHost.context, reply); return }
            "chooseFolder" -> { LocalMusic.choose(PluginHost.context, args.optString("folder", ""), reply); return }
            "localFolder" -> { LocalMusic.folder(PluginHost.context, reply); return }
            "forgetFolder" -> { LocalMusic.forget(PluginHost.context, reply); return }
            else -> reply.failure(PluginFailure("NoMethod", method))
        }
    }

    // remote takes what the notification's and the lock screen's controls ask
    // as if the app's own had been pressed: the app hears it as the system's
    // doing, as WebKit tells it on the desktops.
    private fun remote(action: String, arg: Double) {
        val p = player ?: return
        when (action) {
            "toggle", "play", "pause" -> {
                val play = when (action) {
                    "play" -> true
                    "pause" -> false
                    else -> !p.isPlaying
                }
                replacing = false
                if (play) {
                    want = true
                    emit("system-play", p.currentPosition / 1000.0, "", asked)
                    p.play()
                } else {
                    want = false
                    emit("system-pause", p.currentPosition / 1000.0, "", asked)
                    p.pause()
                }
                AudioControls.state(PluginHost.context, play, p.currentPosition, true)
            }
            "next" -> emit("system-next", p.currentPosition / 1000.0)
            "prev" -> emit("system-previous", p.currentPosition / 1000.0)
            "seek" -> emit("system-seek", arg)
            "mode" -> emit("system-mode", p.currentPosition / 1000.0)
        }
    }

    // meta names what plays for the notification and the lock screen.
    private fun meta(args: JSONObject) {
        var art: android.graphics.Bitmap? = null
        val b64 = args.optString("artwork")
        if (b64.isNotEmpty()) {
            try {
                val bytes = Base64.decode(b64, Base64.DEFAULT)
                art = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } catch (_: Exception) {
            }
        }
        AudioControls.meta(
            PluginHost.context,
            args.optString("title"),
            args.optString("artist"),
            args.optString("album"),
            art,
            durationMs,
        )
    }

    private fun start(args: JSONObject) {
        stop()
        base = args.optString("base")
        val ctx = PluginHost.context
        // Only the media button session: no notification and no foreground
        // service, so nothing shows over the app or in the notification shade.
        AudioControls.onAction = { action, arg -> remote(action, arg) }
        AudioControls.start(ctx)
        val p = ExoPlayer.Builder(ctx).setWakeMode(C.WAKE_MODE_LOCAL).build()
        p.setAudioAttributes(
            AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build(),
            true,
        )
        p.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                val cur = player ?: return
                if (isPlaying) {
                    replacing = false
                    cancelPauseStop()
                    cancelEndStop()
                    if (!want) {
                        // The system (audio focus coming back) played it again.
                        want = true
                        emit("system-play", cur.currentPosition / 1000.0, "", asked)
                    }
                    audible = true
                    emit("playing", cur.currentPosition / 1000.0)
                    AudioControls.state(PluginHost.context, true, cur.currentPosition, true)
                    return
                }
                if (replacing) return
                val state = cur.playbackState
                if (state == Player.STATE_IDLE || state == Player.STATE_ENDED) {
                    audible = false
                    return
                }
                if (!audible) return
                // Reaching the buffer's end and waiting for the network is
                // the player's own doing, not the system pausing it: keep
                // playing as far as the app knows, and let it carry on when
                // the data arrives.
                if (state == Player.STATE_BUFFERING) return
                audible = false
                if (want && cur.playWhenReady) {
                    // Audio focus lost or a call came in: ExoPlayer paused by
                    // itself, and will play again when focus returns.
                    want = false
                    emit("system-pause", cur.currentPosition / 1000.0, "", asked)
                    AudioControls.state(PluginHost.context, false, cur.currentPosition, true)
                } else {
                    emit("pause", cur.currentPosition / 1000.0)
                    stopSoon()
                }
            }

            override fun onPlaybackStateChanged(state: Int) {
                val cur = player ?: return
                when (state) {
                    Player.STATE_BUFFERING -> emit("waiting", cur.currentPosition / 1000.0)
                    Player.STATE_ENDED -> {
                        audible = false
                        want = false
                        endSeq++
                        val d = cur.duration
                        val secs = if (d == C.TIME_UNSET || d < 0) 0.0 else d / 1000.0
                        // Keep the foreground service while the next song
                        // loads: started again from the background with the
                        // screen off, Android 12+ refuses it, and the next
                        // songs would play without it. If nothing follows,
                        // endStop stops the service a moment later.
                        holdForeground()
                        emit("ended", secs, "", endSeq)
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                cancelEndStop()
                cancelPauseStop()
                replacing = false
                audible = false
                want = false
                AudioControls.state(PluginHost.context, false, player?.currentPosition ?: 0, true)
                emit("error", (player?.currentPosition ?: 0) / 1000.0, describe(error))
            }
        })
        player = p
        handler.post(tick)
        PluginHost.emit(
            "androidaudio", "event",
            JSONObject().put("gen", 0).put("type", "ready").put("t", 0).put("msg", "").put("seq", 0),
        )
    }

    private fun load(args: JSONObject) {
        val p = player ?: return
        cancelPauseStop()
        holdForeground()
        val g = args.optInt("gen")
        val file = args.optBoolean("file")
        gen = g
        want = false
        audible = false
        durationMs = (args.optDouble("dur", 0.0) * 1000).toLong()
        // A local track of the phone plays where it is, through its content
        // URI, not through the app's server.
        val localUri = args.optString("uri")
        val url = when {
            localUri.isNotEmpty() -> localUri
            file -> "$base/m/$g/0"
            else -> "$base/m/$g/track.m3u8"
        }
        val dataSource = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(15000)
            .setReadTimeoutMs(30000)
            .setAllowCrossProtocolRedirects(true)
        val item = MediaItem.fromUri(Uri.parse(url))
        val source = when {
            localUri.isNotEmpty() -> {
                val localSource = androidx.media3.datasource.DefaultDataSource.Factory(PluginHost.context)
                ProgressiveMediaSource.Factory(localSource).createMediaSource(item)
            }
            file -> ProgressiveMediaSource.Factory(dataSource).createMediaSource(item)
            else -> {
                val drm = DefaultDrmSessionManager.Builder()
                    .setUuidAndExoMediaDrmProvider(C.WIDEVINE_UUID, FrameworkMediaDrm.DEFAULT_PROVIDER)
                    .setMultiSession(false)
                    .build(LocalDrmCallback("$base/license?gen=$g"))
                HlsMediaSource.Factory(dataSource)
                    .setDrmSessionManagerProvider(DrmSessionManagerProvider { drm })
                    .setAllowChunklessPreparation(true)
                    .createMediaSource(item)
            }
        }
        p.setMediaSource(source)
        p.playWhenReady = false
        p.prepare()
    }

    // askNotifications has the system ask, once, for the notification the
    // foreground service shows while playing (Android 13 and later). The
    // service runs without it, but the notification would be hidden.
    private fun askNotifications() {
        if (askedNotes || Build.VERSION.SDK_INT < 33) return
        val ctx = PluginHost.context
        if (ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return
        askedNotes = true
        PluginHost.requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS)) {
            AudioControls.state(PluginHost.context, AudioControls.playing, AudioControls.positionMs, true)
        }
    }

    private fun play(args: JSONObject) {
        if (args.optInt("gen") != gen) return
        val p = player ?: return
        cancelPauseStop()
        cancelEndStop()
        replacing = false
        want = true
        asked = args.optInt("asked", asked)
        askNotifications()
        p.play()
    }

    private fun pause(args: JSONObject) {
        if (args.optInt("gen") != gen) return
        val p = player ?: return
        replacing = false
        cancelEndStop()
        want = false
        asked = args.optInt("asked", asked)
        p.pause()
        stopSoon()
    }

    private fun seek(args: JSONObject) {
        if (args.optInt("gen") != gen) return
        player?.seekTo((args.optDouble("t", 0.0) * 1000).toLong())
    }

    private fun rate(args: JSONObject) {
        if (args.optInt("gen") != gen) return
        player?.setPlaybackSpeed(args.optDouble("r", 1.0).toFloat().coerceIn(0.25f, 3f))
    }

    private fun unload() {
        val p = player ?: return
        cancelEndStop()
        cancelPauseStop()
        replacing = true
        p.stop()
        p.clearMediaItems()
        gen = 0
        want = false
        audible = false
        // Go closes the old track before opening the next one: hold the
        // foreground service through that gap, and let endStop stop it if
        // no next track starts.
        holdForeground()
    }

    private fun stop() {
        handler.removeCallbacks(tick)
        cancelEndStop()
        cancelPauseStop()
        replacing = false
        val p = player
        player = null
        gen = 0
        want = false
        audible = false
        p?.release()
        AudioControls.onAction = null
        AudioControls.stop(PluginHost.context)
    }

    private fun describe(e: PlaybackException): String {
        return when (e.errorCode) {
            // The phone's key system is not there or would not provision:
            // retrying the track would not help.
            PlaybackException.ERROR_CODE_DRM_SCHEME_UNSUPPORTED,
            PlaybackException.ERROR_CODE_DRM_SYSTEM_ERROR,
            PlaybackException.ERROR_CODE_DRM_PROVISIONING_FAILED -> "keySystemError keySystemNoAccess"
            PlaybackException.ERROR_CODE_DRM_LICENSE_ACQUISITION_FAILED,
            PlaybackException.ERROR_CODE_DRM_LICENSE_EXPIRED,
            PlaybackException.ERROR_CODE_DRM_DISALLOWED_OPERATION,
            PlaybackException.ERROR_CODE_DRM_CONTENT_ERROR,
            PlaybackException.ERROR_CODE_DRM_DEVICE_REVOKED -> "keySystemError keySystemLicenseRequestFailed"
            else -> "media error " + e.errorCodeName + ": " + (e.message ?: "")
        }
    }
}

/**
 * LocalDrmCallback asks the app's own server for the licences, as the page's
 * EME does: the server passes them to Spotify with the listener's identity.
 * A key system that has never been provisioned asks for its provisioning
 * request to be served: that goes to the key system's own provisioning
 * service, as a browser's does.
 */
@OptIn(UnstableApi::class)
private class LocalDrmCallback(private val licenseUrl: String) : MediaDrmCallback {
    override fun executeKeyRequest(uuid: UUID, request: ExoMediaDrm.KeyRequest): ByteArray {
        return fetch(licenseUrl, "POST", request.data, "application/octet-stream")
    }

    override fun executeProvisionRequest(uuid: UUID, request: ExoMediaDrm.ProvisionRequest): ByteArray {
        // The provisioning service speaks JSON: the request (which the key
        // system hands over already base64) as signedRequest; its answer
        // names the signedResponse the key system would otherwise have gone
        // to the licence server for.
        val url = request.defaultUrl.ifEmpty {
            "https://www.googleapis.com/certificateprovisioning/v1/devicecertificates/create"
        }
        val payload = ("{\"signedRequest\":\"" + String(request.data, Charsets.UTF_8).trim() + "\"}").toByteArray(Charsets.UTF_8)
        return fetch(url, "POST", payload, "application/json")
    }

    private fun fetch(url: String, method: String, body: ByteArray?, contentType: String): ByteArray {
        try {
            val c = URL(url).openConnection() as HttpURLConnection
            try {
                c.requestMethod = method
                c.connectTimeout = 15000
                c.readTimeout = 30000
                if (body != null) {
                    c.doOutput = true
                    c.setRequestProperty("Content-Type", contentType)
                    c.outputStream.use { it.write(body) }
                }
                val code = c.responseCode
                val stream = if (code in 200..299) c.inputStream else c.errorStream
                val bytes = stream?.use { it.readBytes() } ?: ByteArray(0)
                val snippet = if (code in 200..299) "" else " body=" + String(bytes, 0, minOf(bytes.size, 200)).replace("\n", " ")
                android.util.Log.i("MySpotifyAudio", "$method ${Uri.parse(url).path} -> $code, ${bytes.size} bytes$snippet")
                if (code !in 200..299) throw IOException("${Uri.parse(url).path} http=$code ${String(bytes, 0, minOf(bytes.size, 160))}")
                return bytes
            } finally {
                c.disconnect()
            }
        } catch (e: Exception) {
            val uri = Uri.parse(url)
            throw MediaDrmCallbackException(DataSpec(uri), uri, emptyMap(), 0, e)
        }
    }
}
