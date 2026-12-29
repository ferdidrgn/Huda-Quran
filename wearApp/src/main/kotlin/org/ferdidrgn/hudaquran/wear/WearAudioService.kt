package org.ferdidrgn.hudaquran.wear

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.IBinder
import android.os.PowerManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Plays a surah or juz on the watch itself, ayah by ayah, also with the screen off. */
class WearAudioService : Service() {
    private var player: MediaPlayer? = null
    private var urls: List<String> = emptyList()
    private var index = 0

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val queue = intent?.getStringArrayListExtra(EXTRA_URLS)
        if (queue.isNullOrEmpty()) {
            stopSelf()
            return START_NOT_STICKY
        }
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.wear_player_title), NotificationManager.IMPORTANCE_LOW),
        )
        val stop = PendingIntent.getService(
            this, 0, Intent(this, WearAudioService::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        startForeground(
            1,
            Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.ic_wear_quran_tile)
                .setContentTitle(getString(R.string.wear_player_title))
                .setOngoing(true)
                .addAction(Notification.Action.Builder(null, getString(R.string.wear_stop), stop).build())
                .build(),
        )
        urls = queue
        index = 0
        playing = true
        playCurrent()
        return START_NOT_STICKY
    }

    private fun playCurrent() {
        player?.release()
        player = null
        val url = urls.getOrNull(index) ?: return stopSelf()
        player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            setWakeMode(applicationContext, PowerManager.PARTIAL_WAKE_LOCK)
            setOnPreparedListener { it.start() }
            setOnCompletionListener { index++; playCurrent() }
            setOnErrorListener { _, _, _ -> stopSelf(); true }
            setDataSource(url)
            prepareAsync()
        }
    }

    override fun onDestroy() {
        player?.release()
        player = null
        playing = false
        super.onDestroy()
    }

    companion object {
        const val EXTRA_URLS = "urls"
        private const val CHANNEL = "wear_audio"
        var playing by mutableStateOf(false)
    }
}
