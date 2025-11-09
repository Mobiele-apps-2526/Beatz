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

    fun play(song: Song) {
        if (controller == null) {
            println("PlaybackManager not initialized yet")
            return
        }

        val index = queue.indexOf(song)

        if (index != -1) {
              // Song is in the queue, skip to
                controller?.seekTo(index, 0)
                controller?.prepare()
                controller?.play()
            } else {
                // Song not in queue, play it
                controller?.setMediaItem(MediaItem.fromUri(song.audio))
                controller?.prepare()
                controller?.play()
        }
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

    fun skipTo(song: Song) {
        val index = queue.indexOf(song)
        if (index == -1) {
            println("Song not found in queue")
            return
        }

        repeat(index) {
            queue.removeAt(0)
            controller?.removeMediaItem(0)
        }

        // Seek to start of this song (now at index 0)
        controller?.seekTo(0, 0)
        controller?.play()
    }

    fun addToQueue(song: Song) {
        if (controller == null) {
            println("PlaybackManager not initialized yet")
            return
        }

        queue.add(song)
        controller?.addMediaItem(MediaItem.fromUri(song.audio))
    }

    fun clearQueue() {
        if (controller == null) {
            println("PlaybackManager not initialized yet")
            return
        }

        // Keep current song, remove everything after it
        val currentIndex = controller?.currentMediaItemIndex ?: 0

        // If there are items after the current one, remove them from both queue and controller
        val targetSize = currentIndex + 1
        while (queue.size > targetSize) {
            // remove last element from our queue
            queue.removeAt(queue.size - 1)

            // remove last media item from controller if present
            val mediaCount = controller?.mediaItemCount ?: 0
            if (mediaCount > 0) {
                controller?.removeMediaItem(mediaCount - 1)
            }
        }
    }

    fun getQueue(): List<Song> = queue.toList()

    fun getCurrentSong(): Song {
        val index = controller?.currentMediaItemIndex ?: 0
        val safeIndex = index.coerceIn(0, queue.size - 1)
        return queue[safeIndex]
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