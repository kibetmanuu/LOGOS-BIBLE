package ke.nucho.logosbible.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import ke.nucho.logosbible.MainActivity
import ke.nucho.logosbible.data.remote.RetrofitClient

class AudioPlayerService : Service() {

    private val binder = AudioBinder()
    private var player: ExoPlayer? = null

    var onPlaybackStateChanged: ((Boolean) -> Unit)? = null
    var onError: ((String) -> Unit)? = null

    inner class AudioBinder : Binder() {
        fun getService() = this@AudioPlayerService
    }

    override fun onBind(intent: Intent): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        player = ExoPlayer.Builder(this).build().apply {
            addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    onPlaybackStateChanged?.invoke(isPlaying)
                    updateNotification(isPlaying)
                }
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    onError?.invoke("Playback error: ${error.message}")
                }
            })
        }
    }

    fun playUrl(url: String, title: String) {
        player?.let { exo ->
            // ✅ Add api-key header to the audio request
            val dataSourceFactory = DefaultHttpDataSource.Factory()
                .setDefaultRequestProperties(
                    mapOf("api-key" to RetrofitClient.API_KEY)
                )
                .setConnectTimeoutMs(30_000)
                .setReadTimeoutMs(30_000)
                .setAllowCrossProtocolRedirects(true)

            val mediaSource = ProgressiveMediaSource.Factory(dataSourceFactory)
                .createMediaSource(MediaItem.fromUri(url))

            exo.setMediaSource(mediaSource)
            exo.prepare()
            exo.play()
        }
        startForeground(NOTIFICATION_ID, buildNotification(title, true))
    }

    fun togglePlayPause() {
        player?.let {
            if (it.isPlaying) it.pause() else it.play()
        }
    }

    fun isPlaying()    = player?.isPlaying     ?: false
    fun getDuration()  = player?.duration      ?: 0L
    fun getPosition()  = player?.currentPosition ?: 0L
    fun seekTo(ms: Long) { player?.seekTo(ms) }

    fun stop() {
        player?.stop()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Audio Bible",
                NotificationManager.IMPORTANCE_LOW
            ).apply { description = "Bible audio playback" }
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }
    }

    private fun buildNotification(title: String, isPlaying: Boolean): Notification {
        val intent  = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("✝ Logos Bible — Audio")
            .setContentText(title)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(pending)
            .setOngoing(isPlaying)
            .build()
    }

    private fun updateNotification(isPlaying: Boolean) {
        val nm = getSystemService(NotificationManager::class.java)
        nm.notify(NOTIFICATION_ID, buildNotification("Playing", isPlaying))
    }

    companion object {
        const val CHANNEL_ID       = "logos_audio_channel"
        const val NOTIFICATION_ID  = 1
    }
}