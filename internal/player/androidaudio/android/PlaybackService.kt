package dev.mygo

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder

/**
 * PlaybackService keeps the app in the foreground while music plays: a
 * mediaPlayback foreground service with a MediaStyle notification bound to
 * AudioControls' MediaSession. Without it Android treats the process as a
 * cached app as soon as the app leaves the screen, and kills it for using CPU
 * or to free memory, cutting playback with the screen off.
 */
class PlaybackService : Service() {
    companion object {
        private const val CHANNEL_ID = "myspotify-playback"
        private const val NOTIFICATION_ID = 0x4d59

        private const val ACTION_UPDATE = "dev.mygo.PlaybackService.UPDATE"
        private const val ACTION_PLAY = "dev.mygo.PlaybackService.PLAY"
        private const val ACTION_PAUSE = "dev.mygo.PlaybackService.PAUSE"
        private const val ACTION_NEXT = "dev.mygo.PlaybackService.NEXT"
        private const val ACTION_PREV = "dev.mygo.PlaybackService.PREV"

        @Volatile private var running = false
        @Volatile private var foreground = false

        fun ensureChannel(ctx: Context) {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL_ID) != null) return
            val ch = NotificationChannel(CHANNEL_ID, "Reproducción", NotificationManager.IMPORTANCE_LOW)
            ch.description = "Controles de reproducción de MySpotify"
            ch.setShowBadge(false)
            ch.lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            nm.createNotificationChannel(ch)
        }

        /** holdForeground brings the service up (or keeps it up) while playing. */
        fun holdForeground(ctx: Context) {
            ensureChannel(ctx)
            val i = Intent(ctx, PlaybackService::class.java)
                .setAction(ACTION_UPDATE)
                .putExtra("fg", true)
            try {
                ctx.startForegroundService(i)
            } catch (e: Exception) {
                // From the background Android 12+ may refuse a foreground
                // start without a media button or a notification action:
                // show the notification without the guarantee rather than
                // crash.
                try {
                    ctx.startService(i)
                } catch (_: Exception) {
                    show(ctx)
                }
            }
        }

        /** refresh updates the notification while playing, and stops the service when paused. */
        fun refresh(ctx: Context) {
            if (!running) return
            try {
                ctx.startService(Intent(ctx, PlaybackService::class.java).setAction(ACTION_UPDATE))
            } catch (_: Exception) {
            }
        }

        /** stop removes the notification and stops the service. */
        fun stop(ctx: Context) {
            running = false
            foreground = false
            try {
                ctx.stopService(Intent(ctx, PlaybackService::class.java))
            } catch (_: Exception) {
            }
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.cancel(NOTIFICATION_ID)
        }

        private fun show(ctx: Context) {
            try {
                val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(NOTIFICATION_ID, build(ctx))
            } catch (_: Exception) {
            }
        }

        private fun build(ctx: Context): Notification {
            val open = Intent(ctx, MyGoActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            val content = PendingIntent.getActivity(
                ctx, 0, open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            fun action(code: Int, name: String, icon: Int, title: String): Notification.Action {
                val i = Intent(ctx, PlaybackService::class.java).setAction(name)
                val p = PendingIntent.getService(
                    ctx, code, i, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
                )
                return Notification.Action.Builder(icon, title, p).build()
            }
            val playing = AudioControls.playing
            val prev = action(1, ACTION_PREV, android.R.drawable.ic_media_previous, "Anterior")
            val toggle = if (playing) {
                action(2, ACTION_PAUSE, android.R.drawable.ic_media_pause, "Pausar")
            } else {
                action(3, ACTION_PLAY, android.R.drawable.ic_media_play, "Reproducir")
            }
            val next = action(4, ACTION_NEXT, android.R.drawable.ic_media_next, "Siguiente")
            val subtitle = listOf(AudioControls.artist, AudioControls.album)
                .filter { it.isNotEmpty() }
                .joinToString(" · ")
            val b = Notification.Builder(ctx, CHANNEL_ID)
                .setSmallIcon(ctx.applicationInfo.icon)
                .setContentTitle(AudioControls.title.ifEmpty { "MySpotify" })
                .setContentText(subtitle)
                .setContentIntent(content)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setShowWhen(false)
                .setOngoing(playing)
                .addAction(prev)
                .addAction(toggle)
                .addAction(next)
                .setStyle(
                    Notification.MediaStyle()
                        .setMediaSession(AudioControls.mediaSession?.sessionToken)
                        .setShowActionsInCompactView(0, 1, 2),
                )
            AudioControls.art?.let { b.setLargeIcon(it) }
            return b.build()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        running = true
        ensureChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY -> AudioControls.onAction?.invoke("play", 0.0)
            ACTION_PAUSE -> AudioControls.onAction?.invoke("pause", 0.0)
            ACTION_NEXT -> AudioControls.onAction?.invoke("next", 0.0)
            ACTION_PREV -> AudioControls.onAction?.invoke("prev", 0.0)
        }
        running = true
        val mustPromote = intent?.getBooleanExtra("fg", false) == true
        if (AudioControls.playing) {
            promote()
        } else {
            // Paused or not playing: let the system stop the app as any other
            // background app, and take the notification away.
            if (mustPromote) {
                // A startForegroundService() must always reach
                // startForeground() once, even if playback stopped meanwhile.
                promote()
            }
            shutdown()
        }
        return START_NOT_STICKY
    }

    private fun promote() {
        val n = build(this)
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                startForeground(NOTIFICATION_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            } else {
                startForeground(NOTIFICATION_ID, n)
            }
            foreground = true
        } catch (_: Exception) {
            foreground = false
            show(this)
            stopSelf()
        }
    }

    private fun shutdown() {
        if (foreground) {
            try {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } catch (_: Exception) {
            }
            foreground = false
        }
        running = false
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(NOTIFICATION_ID)
        stopSelf()
    }

    override fun onDestroy() {
        running = false
        foreground = false
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(NOTIFICATION_ID)
        super.onDestroy()
    }
}
