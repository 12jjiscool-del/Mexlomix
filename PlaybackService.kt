package com.slimrgt.mexlomix

import android.app.*
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder

class PlaybackService : Service() {
    private var player: MediaPlayer? = null
    private val channelId = "mexlomix_playback"

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "MEXLOMIX playback", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopPlayer()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_PLAY -> {
                val raw = intent.getStringExtra(EXTRA_URI) ?: return START_NOT_STICKY
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "MEXLOMIX sound"
                startForeground(1, buildNotification(title))
                try {
                    stopPlayer()
                    player = MediaPlayer().apply {
                        setDataSource(this@PlaybackService, Uri.parse(raw))
                        setOnCompletionListener { stopPlayer(); stopForeground(STOP_FOREGROUND_REMOVE); stopSelf() }
                        prepare()
                        start()
                    }
                } catch (_: Exception) {
                    stopPlayer()
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun buildNotification(title: String): Notification {
        val stopIntent = Intent(this, PlaybackService::class.java).setAction(ACTION_STOP)
        val stopPending = PendingIntent.getService(this, 2, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return Notification.Builder(this, channelId)
            .setContentTitle("MEXLOMIX")
            .setContentText("Playing: $title")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .addAction(Notification.Action.Builder(android.R.drawable.ic_media_pause, "Stop", stopPending).build())
            .build()
    }

    private fun stopPlayer() {
        try { player?.stop() } catch (_: Exception) {}
        try { player?.release() } catch (_: Exception) {}
        player = null
    }

    override fun onDestroy() { stopPlayer(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_PLAY = "com.slimrgt.mexlomix.PLAY"
        const val ACTION_STOP = "com.slimrgt.mexlomix.STOP"
        const val EXTRA_URI = "uri"
        const val EXTRA_TITLE = "title"
    }
}
