package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.BitmapFactory
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

/**
 * Play-Policy-compliant Foreground Media Playback Service (`foregroundServiceType="mediaPlayback"`).
 *
 * Provides unified background playback, lock-screen media controls, Bluetooth/headset media buttons,
 * and MediaStyle notification controls for BOTH Story Narration (TTS/Recorded) and Devotional Songs (ExoPlayer).
 */
class DevotionalMediaPlaybackService : Service() {

    companion object {
        private const val TAG = "DevotionalMediaSvc"
        private const val CHANNEL_ID = "divya_kathalu_media_playback"
        private const val NOTIFICATION_ID = 4108

        const val ACTION_UPDATE = "com.example.media.ACTION_UPDATE"
        const val ACTION_PLAY_PAUSE = "com.example.media.ACTION_PLAY_PAUSE"
        const val ACTION_NEXT = "com.example.media.ACTION_NEXT"
        const val ACTION_PREVIOUS = "com.example.media.ACTION_PREVIOUS"
        const val ACTION_STOP = "com.example.media.ACTION_STOP"

        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_SUBTITLE = "extra_subtitle"
        const val EXTRA_IS_PLAYING = "extra_is_playing"
        const val EXTRA_IMAGE_RES = "extra_image_res"
        const val EXTRA_POSITION_MS = "extra_position_ms"
        const val EXTRA_DURATION_MS = "extra_duration_ms"

        interface TransportBridge {
            fun onMediaPlayPause()
            fun onMediaNext()
            fun onMediaPrevious()
            fun onMediaStop()
        }

        @Volatile
        private var bridge: TransportBridge? = null

        fun attachBridge(transportBridge: TransportBridge?) {
            bridge = transportBridge
        }

        fun updatePlaybackNotification(
            context: Context,
            title: String,
            subtitle: String,
            isPlaying: Boolean,
            imageRes: Int,
            positionMs: Long,
            durationMs: Long
        ) {
            if (title.isBlank()) return
            val intent = Intent(context.applicationContext, DevotionalMediaPlaybackService::class.java).apply {
                action = ACTION_UPDATE
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_SUBTITLE, subtitle)
                putExtra(EXTRA_IS_PLAYING, isPlaying)
                putExtra(EXTRA_IMAGE_RES, imageRes)
                putExtra(EXTRA_POSITION_MS, positionMs)
                putExtra(EXTRA_DURATION_MS, durationMs)
            }
            try {
                if (isPlaying) {
                    ContextCompat.startForegroundService(context.applicationContext, intent)
                } else {
                    context.applicationContext.startService(intent)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Unable to dispatch media notification update: ${e.message}")
            }
        }

        fun stopPlaybackService(context: Context) {
            try {
                context.applicationContext.stopService(
                    Intent(context.applicationContext, DevotionalMediaPlaybackService::class.java)
                )
            } catch (_: Exception) {
            }
        }
    }

    private var mediaSession: MediaSession? = null
    private var lastTitle: String = ""
    private var lastSubtitle: String = ""
    private var lastImageRes: Int = 0
    private var lastPositionMs: Long = 0L
    private var lastDurationMs: Long = 0L

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
        mediaSession = MediaSession(this, "DivyaKathaluMediaSession").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    bridge?.onMediaPlayPause()
                }

                override fun onPause() {
                    bridge?.onMediaPlayPause()
                }

                override fun onSkipToNext() {
                    bridge?.onMediaNext()
                }

                override fun onSkipToPrevious() {
                    bridge?.onMediaPrevious()
                }

                override fun onStop() {
                    bridge?.onMediaStop()
                    stopSelfSafely()
                }
            })
            isActive = true
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> bridge?.onMediaPlayPause()
            ACTION_NEXT -> bridge?.onMediaNext()
            ACTION_PREVIOUS -> bridge?.onMediaPrevious()
            ACTION_STOP -> {
                bridge?.onMediaStop()
                stopSelfSafely()
                return START_NOT_STICKY
            }
            ACTION_UPDATE -> {
                val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
                val subtitle = intent.getStringExtra(EXTRA_SUBTITLE).orEmpty()
                val isPlaying = intent.getBooleanExtra(EXTRA_IS_PLAYING, false)
                val imageRes = intent.getIntExtra(EXTRA_IMAGE_RES, 0)
                val posMs = intent.getLongExtra(EXTRA_POSITION_MS, 0L)
                val durMs = intent.getLongExtra(EXTRA_DURATION_MS, 0L)
                lastTitle = title
                lastSubtitle = subtitle
                lastImageRes = imageRes
                lastPositionMs = posMs
                lastDurationMs = durMs
                publishState(title, subtitle, isPlaying, imageRes, posMs, durMs)
            }
        }
        return START_NOT_STICKY
    }

    private fun publishState(
        title: String,
        subtitle: String,
        isPlaying: Boolean,
        imageRes: Int,
        positionMs: Long,
        durationMs: Long
    ) {
        val artwork = runCatching {
            if (imageRes != 0) BitmapFactory.decodeResource(resources, imageRes) else null
        }.getOrNull()

        mediaSession?.setMetadata(
            MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, subtitle.ifBlank { "Divya Kathalu" })
                .putLong(MediaMetadata.METADATA_KEY_DURATION, durationMs.coerceAtLeast(0L))
                .apply {
                    if (artwork != null) {
                        putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, artwork)
                    }
                }
                .build()
        )

        val actions = PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_SKIP_TO_NEXT or
            PlaybackState.ACTION_SKIP_TO_PREVIOUS or
            PlaybackState.ACTION_STOP

        mediaSession?.setPlaybackState(
            PlaybackState.Builder()
                .setActions(actions)
                .setState(
                    if (isPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED,
                    positionMs.coerceAtLeast(0L),
                    if (isPlaying) 1.0f else 0.0f
                )
                .build()
        )

        val notification = buildMediaNotification(title, subtitle, isPlaying, artwork)
        try {
            if (isPlaying) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notification,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notification)
                }
            } else {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    stopForeground(STOP_FOREGROUND_DETACH)
                } else {
                    @Suppress("DEPRECATION")
                    stopForeground(false)
                }
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to promote media playback notification: ${e.message}")
        }
    }

    @Suppress("DEPRECATION")
    private fun buildMediaNotification(
        title: String,
        subtitle: String,
        isPlaying: Boolean,
        artwork: android.graphics.Bitmap?
    ): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            10,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevAction = Notification.Action.Builder(
            android.R.drawable.ic_media_previous,
            "Previous",
            servicePendingIntent(ACTION_PREVIOUS, 11)
        ).build()

        val playPauseAction = Notification.Action.Builder(
            if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
            if (isPlaying) "Pause" else "Play",
            servicePendingIntent(ACTION_PLAY_PAUSE, 12)
        ).build()

        val nextAction = Notification.Action.Builder(
            android.R.drawable.ic_media_next,
            "Next",
            servicePendingIntent(ACTION_NEXT, 13)
        ).build()

        val stopAction = Notification.Action.Builder(
            android.R.drawable.ic_menu_close_clear_cancel,
            "Stop",
            servicePendingIntent(ACTION_STOP, 14)
        ).build()

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            Notification.Builder(this)
        }

        val mediaStyle = Notification.MediaStyle()
            .setMediaSession(mediaSession?.sessionToken)
            .setShowActionsInCompactView(0, 1, 2)

        return builder
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(subtitle.ifBlank { "Divya Kathalu" })
            .setLargeIcon(artwork)
            .setContentIntent(openAppIntent)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setOngoing(isPlaying)
            .addAction(prevAction)
            .addAction(playPauseAction)
            .addAction(nextAction)
            .addAction(stopAction)
            .setStyle(mediaStyle)
            .build()
    }

    private fun servicePendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, DevotionalMediaPlaybackService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Divya Kathalu Audio Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Lock-screen & notification playback controls for devotional stories and songs"
                setShowBadge(false)
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private fun stopSelfSafely() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                stopForeground(STOP_FOREGROUND_REMOVE)
            } else {
                @Suppress("DEPRECATION")
                stopForeground(true)
            }
        } catch (_: Exception) {
        }
        stopSelf()
    }

    override fun onDestroy() {
        try {
            mediaSession?.isActive = false
            mediaSession?.release()
        } catch (_: Exception) {
        }
        mediaSession = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
