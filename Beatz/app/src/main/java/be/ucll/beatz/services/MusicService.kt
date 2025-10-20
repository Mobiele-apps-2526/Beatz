package be.ucll.beatz.services

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class MusicService : Service() {

    private val binder = MusicBinder()
    private lateinit var player: ExoPlayer
    private val playlist = mutableListOf<MediaItem>()

    inner class MusicBinder : Binder() {
        fun getService(): MusicService = this@MusicService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        player = ExoPlayer.Builder(this).build()
    }

    override fun onDestroy() {
        super.onDestroy()
        player.release()
    }
    fun pause() {
        player.pause()
    }

    fun resume() {
        player.play()
    }

    fun stop() {
        player.stop()
    }

    fun addSong(url: String) {
        val item = MediaItem.fromUri(url)
        playlist.add(item)
        player.addMediaItem(item)

        // If nothing is playing yet, start
        if (!player.isPlaying) {
            player.prepare()
            player.play()
        }
    }

    fun getPlaylist(): List<MediaItem> = playlist
}
