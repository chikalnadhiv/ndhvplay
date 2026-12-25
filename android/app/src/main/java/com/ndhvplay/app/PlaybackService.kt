package com.ndhvplay.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.IBinder
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.core.app.NotificationCompat
import androidx.media.app.NotificationCompat.MediaStyle
import androidx.media.session.MediaButtonReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.net.URL

class PlaybackService : Service() {
    companion object {
        private const val CHANNEL_ID = "ndhvplay_playback_v2"
        private const val NOTIFICATION_ID = 1001
        private const val STATUS_NOTIFICATION_ID = 1002

        const val ACTION_UPDATE = "com.ndhvplay.app.ACTION_UPDATE"
        const val ACTION_STOP_SERVICE = "com.ndhvplay.app.ACTION_STOP_SERVICE"
        const val EXTRA_TITLE = "title"
        const val EXTRA_ARTIST = "artist"
        const val EXTRA_THUMB = "thumb"
        const val EXTRA_PLAYING = "playing"
        const val EXTRA_POSITION_MS = "position_ms"
        const val EXTRA_DURATION_MS = "duration_ms"

        var onPlayPause: (() -> Unit)? = null
        var onNext: (() -> Unit)? = null
        var onPrev: (() -> Unit)? = null
        var onStop: (() -> Unit)? = null
        var onSeekTo: ((Long) -> Unit)? = null

        fun update(
            context: Context,
            title: String,
            artist: String,
            thumbUrl: String?,
            isPlaying: Boolean,
            positionMs: Long,
            durationMs: Long,
        ) {
            val intent = Intent(context, PlaybackService::class.java).apply {
                action = ACTION_UPDATE
                putExtra(EXTRA_TITLE, title)
                putExtra(EXTRA_ARTIST, artist)
                putExtra(EXTRA_THUMB, thumbUrl)
                putExtra(EXTRA_PLAYING, isPlaying)
                putExtra(EXTRA_POSITION_MS, positionMs)
                putExtra(EXTRA_DURATION_MS, durationMs)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, PlaybackService::class.java).apply {
                action = ACTION_STOP_SERVICE
            }
            context.startService(intent)
        }
    }

    private lateinit var mediaSession: MediaSessionCompat
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var artJob: Job? = null
    private var lastThumbUrl: String? = null
    private var cachedArt: Bitmap? = null

    private var currentTitle = "ndhvplay"
    private var currentArtist = ""
    private var currentPlaying = false
    private var currentPositionMs = 0L
    private var currentDurationMs = 0L

    override fun onCreate() {
        super.onCreate()
        createChannel()
        mediaSession = MediaSessionCompat(this, "ndhvplay").apply {
            setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() { onPlayPause?.invoke() }
                override fun onPause() { onPlayPause?.invoke() }
                override fun onSkipToNext() { onNext?.invoke() }
                override fun onSkipToPrevious() { onPrev?.invoke() }
                override fun onStop() { onStop?.invoke() }
                override fun onSeekTo(pos: Long) { onSeekTo?.invoke(pos) }
            })
            isActive = true
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent != null) {
            when (intent.action) {
                ACTION_STOP_SERVICE -> {
                    getSystemService(NotificationManager::class.java).cancel(STATUS_NOTIFICATION_ID)
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                    return START_NOT_STICKY
                }
                ACTION_UPDATE -> {
                    currentTitle = intent.getStringExtra(EXTRA_TITLE) ?: "ndhvplay"
                    currentArtist = intent.getStringExtra(EXTRA_ARTIST) ?: ""
                    val thumb = intent.getStringExtra(EXTRA_THUMB)
                    currentPlaying = intent.getBooleanExtra(EXTRA_PLAYING, false)
                    currentPositionMs = intent.getLongExtra(EXTRA_POSITION_MS, 0L)
                    currentDurationMs = intent.getLongExtra(EXTRA_DURATION_MS, 0L)

                    if (thumb != lastThumbUrl) {
                        lastThumbUrl = thumb
                        cachedArt = null
                        artJob?.cancel()
                        if (!thumb.isNullOrEmpty()) {
                            artJob = scope.launch(Dispatchers.IO) {
                                val bmp = runCatching {
                                    URL(thumb).openStream().use { BitmapFactory.decodeStream(it) }
                                }.getOrNull()
                                if (bmp != null) {
                                    launch(Dispatchers.Main.immediate) {
                                        cachedArt = bmp
                                        publishSessionAndNotification()
                                    }
                                }
                            }
                        }
                    }
                    publishSessionAndNotification()
                }
                else -> MediaButtonReceiver.handleIntent(mediaSession, intent)
            }
        }
        return START_NOT_STICKY
    }

    private fun publishSessionAndNotification() {
        val state = if (currentPlaying) PlaybackStateCompat.STATE_PLAYING else PlaybackStateCompat.STATE_PAUSED
        val actions = PlaybackStateCompat.ACTION_PLAY or
            PlaybackStateCompat.ACTION_PAUSE or
            PlaybackStateCompat.ACTION_PLAY_PAUSE or
            PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
            PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS or
            PlaybackStateCompat.ACTION_SEEK_TO or
            PlaybackStateCompat.ACTION_STOP

        mediaSession.setPlaybackState(
            PlaybackStateCompat.Builder()
                .setActions(actions)
                .setState(state, currentPositionMs, if (currentPlaying) 1.0f else 0.0f)
                .build(),
        )

        val meta = MediaMetadataCompat.Builder()
            .putString(MediaMetadataCompat.METADATA_KEY_TITLE, currentTitle)
            .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, currentArtist)
            .putLong(MediaMetadataCompat.METADATA_KEY_DURATION, currentDurationMs)
        cachedArt?.let { meta.putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, it) }
        mediaSession.setMetadata(meta.build())

        val notification = buildNotification()
        startForeground(NOTIFICATION_ID, notification)

        val nm = getSystemService(NotificationManager::class.java)
        if (currentPlaying) {
            val statusNotif = NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_ndhvplay)
                .setContentTitle("ndhvplay")
                .setContentText(if (currentArtist.isNotEmpty()) "$currentTitle • $currentArtist" else currentTitle)
                .setContentIntent(
                    PendingIntent.getActivity(
                        this,
                        1,
                        Intent(this, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        },
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                    ),
                )
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .build()
            nm.notify(STATUS_NOTIFICATION_ID, statusNotif)
        } else {
            nm.cancel(STATUS_NOTIFICATION_ID)
        }
    }

    private fun buildNotification(): Notification {
        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val prevAction = NotificationCompat.Action(
            android.R.drawable.ic_media_previous,
            "Previous",
            MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_SKIP_TO_PREVIOUS),
        )
        val playPauseAction = NotificationCompat.Action(
            if (currentPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
            if (currentPlaying) "Pause" else "Play",
            MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_PLAY_PAUSE),
        )
        val nextAction = NotificationCompat.Action(
            android.R.drawable.ic_media_next,
            "Next",
            MediaButtonReceiver.buildMediaButtonPendingIntent(this, PlaybackStateCompat.ACTION_SKIP_TO_NEXT),
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_ndhvplay)
            .setContentTitle(currentTitle)
            .setContentText(currentArtist.ifEmpty { "ndhvplay" })
            .setLargeIcon(cachedArt)
            .setContentIntent(contentPending)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOnlyAlertOnce(true)
            .setOngoing(currentPlaying)
            .addAction(prevAction)
            .addAction(playPauseAction)
            .addAction(nextAction)
            .setStyle(
                MediaStyle()
                    .setMediaSession(mediaSession.sessionToken)
                    .setShowActionsInCompactView(0, 1, 2),
            )
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID,
                        "Playback",
                        NotificationManager.IMPORTANCE_DEFAULT,
                    ).apply {
                        setSound(null, null)
                        enableVibration(false)
                        setShowBadge(false)
                    },
                )
            }
        }
    }

    override fun onDestroy() {
        getSystemService(NotificationManager::class.java).cancel(STATUS_NOTIFICATION_ID)
        artJob?.cancel()
        mediaSession.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
