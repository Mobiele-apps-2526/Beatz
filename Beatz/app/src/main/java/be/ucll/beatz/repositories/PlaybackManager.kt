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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object PlaybackManager {
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var isInitialized = false

    private val queue = mutableListOf<Song>()

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    // Track when we last performed a seek to avoid polling from overwriting it
    private var lastSeekTime = 0L

    // Coroutine scope for polling the position
    private val pollingScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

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
            // Start polling playback position periodically
            pollingScope.launch {
                while (true) {
                    try {
                        val currentTime = System.currentTimeMillis()
                        // Only update position from polling if we haven't seeked recently
                        // Wait 300ms after a seek before resuming normal polling
                        if (currentTime - lastSeekTime > 300L) {
                            val pos = controller?.currentPosition ?: 0L
                            _positionMs.value = pos
                        }
                    } catch (_: Exception) {
                        // ignore
                    }
                    delay(100L)  // Reduced from 250ms to 100ms for faster updates
                }
            }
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
            // Song is in the queue, skip to it
            controller?.seekTo(index, 0)
            controller?.prepare()
            controller?.play()
            _currentSong.value = song
        } else {
            // Song not in queue, play it
            song.audio?.let { audioUrl ->
                controller?.setMediaItem(MediaItem.fromUri(audioUrl))
                controller?.prepare()
                controller?.play()
                _currentSong.value = song
            }
        }
    }

    fun pause() {
        controller?.pause()
    }

    fun next() {
        controller?.seekToNextMediaItem()
        controller?.play()

        val newIndex = controller?.currentMediaItemIndex ?: return
        if (newIndex in queue.indices) {
            _currentSong.value = queue[newIndex]
        }
    }

    fun previous() {
        controller?.seekToPreviousMediaItem()
        controller?.play()

        val newIndex = controller?.currentMediaItemIndex ?: return
        if (newIndex in queue.indices) {
            _currentSong.value = queue[newIndex]
        }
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
        _currentSong.value = song
    }

    fun addToQueue(song: Song) {
        if (controller == null) {
            println("PlaybackManager not initialized yet")
            return
        }

        song.audio?.let { audioUrl ->
            queue.add(song)
            controller?.addMediaItem(MediaItem.fromUri(audioUrl))
        }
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

    fun getCurrentSong(): Song? = _currentSong.value
    fun getCurrentPositionMs(): Long = _positionMs.value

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

    // Seek within the current media item
    fun seekToPosition(positionMs: Long) {
        if (controller == null) {
            println("PlaybackManager not initialized yet")
            return
        }
        // Record the seek time to prevent polling from overwriting
        lastSeekTime = System.currentTimeMillis()

        controller?.seekTo(positionMs)
        // Immediately update the position state to provide instant feedback
        _positionMs.value = positionMs
    }
}