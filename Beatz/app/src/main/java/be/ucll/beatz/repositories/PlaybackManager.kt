package be.ucll.beatz.repositories

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import be.ucll.beatz.models.Song
import be.ucll.beatz.services.PlaybackService
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors

object PlaybackManager {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var isInitialized = false

        private val queue = mutableListOf<Song>()
    fun initialize(context: Context, onReady: (() -> Unit)? = null) {
        if (isInitialized) {
            onReady?.invoke()
            return
        }

        val sessionToken = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()

        controllerFuture?.addListener({
            controller = controllerFuture?.get()
            isInitialized = true
            onReady?.invoke()
        }, MoreExecutors.directExecutor())
    }

    fun addToQueue(song: Song) {
        if (controller == null) {
            println("PlaybackManager not initialized yet")
            return
        }
        val item = MediaItem.fromUri(song.audio)

        controller?.addMediaItem(item)
        queue.add(song)
    }

    fun clearQueue() {
        controller?.clearMediaItems()
        queue.clear()
    }

    fun getQueue():  List<Song> {
        return queue.toList()
    }

    fun play() {
        controller?.prepare() // ensures everything is ready
        controller?.play()
    }

    fun pause() {
        controller?.pause()
    }

    fun next() {
        controller?.seekToNextMediaItem()
        controller?.play()
    }

    fun previous() {
        controller?.seekToPreviousMediaItem()
        controller?.play()
    }

    fun toggleShuffle() {
        controller?.shuffleModeEnabled = !(controller?.shuffleModeEnabled ?: false)
    }

    fun toggleRepeatOnce() {
        controller?.repeatMode =
            if (controller?.repeatMode == Player.REPEAT_MODE_ONE)
                Player.REPEAT_MODE_OFF
            else
                Player.REPEAT_MODE_ONE
    }

    fun toggleRepeatAll() {
        controller?.repeatMode =
            if (controller?.repeatMode == Player.REPEAT_MODE_ALL)
                Player.REPEAT_MODE_OFF
            else
                Player.REPEAT_MODE_ALL
    }
}