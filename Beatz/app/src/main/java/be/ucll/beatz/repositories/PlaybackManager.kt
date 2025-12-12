package be.ucll.beatz.repositories

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import be.ucll.beatz.models.DownloadInfo
import be.ucll.beatz.models.DownloadStatus
import be.ucll.beatz.models.Song
import be.ucll.beatz.services.DownloadDatabase
import be.ucll.beatz.services.PlaybackService
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

object PlaybackManager {

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var isInitialized = false

    private val queue = mutableListOf<Song>()
    
    // StateFlow for the queue so UI can react to changes
    private val _queueFlow = MutableStateFlow<List<Song>>(emptyList())
    val queueFlow: StateFlow<List<Song>> = _queueFlow.asStateFlow()

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private var lastSeekTime = 0L
    private val pollingScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private lateinit var downloadDao: be.ucll.beatz.services.DownloadDao
    private lateinit var appContext: Context
    private val dbScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    
    // Track the last known index to detect direction of navigation
    private var lastPlayedIndex = 0
    
    // Listener for media item transitions (gapless playback)
    private val playerListener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val newIndex = controller?.currentMediaItemIndex ?: return
            
            // NO automatic cache cleanup during navigation
            // Cache is only cleaned when queue is explicitly cleared or entirely finished
            
            // Update tracking
            lastPlayedIndex = newIndex
            
            if (newIndex in queue.indices) {
                _currentSong.value = queue[newIndex]
            }
            updateQueueFlow()
        }
        
        override fun onPlaybackStateChanged(playbackState: Int) {
            // When entire queue finishes (STATE_ENDED), clean up ALL cached songs
            if (playbackState == Player.STATE_ENDED) {
                println("Queue ended - cleaning up all cached songs")
                cleanupAllCache()
            }
        }
    }

    /** Initialize the MediaController and download DAO */
    fun initialize(context: Context, onReady: (() -> Unit)? = null) {
        if (isInitialized) {
            onReady?.invoke()
            return
        }

        appContext = context.applicationContext
        downloadDao = DownloadDatabase.getInstance(appContext).downloadDao()

        val sessionToken = SessionToken(appContext, ComponentName(appContext, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(appContext, sessionToken).buildAsync()

        controllerFuture?.addListener({
            controller = controllerFuture?.get()
            isInitialized = true
            
            // Add listener for media item transitions
            controller?.addListener(playerListener)

            // Start polling playback position
            pollingScope.launch {
                while (true) {
                    try {
                        val currentTime = System.currentTimeMillis()
                        if (currentTime - lastSeekTime > 300L) {
                            _positionMs.value = controller?.currentPosition ?: 0L
                        }
                    } catch (_: Exception) {}
                    delay(100L)
                }
            }

            onReady?.invoke()
        }, MoreExecutors.directExecutor())
    }

    /** Play a song, preferring local file if downloaded */
    fun play(song: Song) {
        if (controller == null) {
            println("PlaybackManager not initialized yet")
            return
        }

        // Check if song is already in queue
        val existingIndex = queue.indexOfFirst { it.id == song.id }
        
        if (existingIndex != -1) {
            // Song is already in queue, seek to it
            controller?.seekToDefaultPosition(existingIndex)
            controller?.play()
            _currentSong.value = song
            lastPlayedIndex = existingIndex
        } else {
            // Song is not in queue, add it to the beginning and play
            dbScope.launch {
                val downloadInfo = downloadDao.getDownload(song.id)
                val uri = if (downloadInfo?.status == DownloadStatus.COMPLETED && downloadInfo.localPath != null) {
                    "file://${downloadInfo.localPath}"
                } else {
                    song.audio
                }

                withContext(Dispatchers.Main) {
                    if (uri != null) {
                        // Add to beginning of queue
                        queue.add(0, song)
                        controller?.addMediaItem(0, MediaItem.fromUri(uri))
                        controller?.seekToDefaultPosition(0)
                        controller?.prepare()
                        controller?.play()
                        _currentSong.value = song
                        lastPlayedIndex = 0
                        updateQueueFlow()
                    }
                }
                // Download for caching - will be cleaned up after song finishes playing
                downloadSongForCache(song)
            }
        }
        updateQueueFlow()
    }

    /** Add song to queue and download for caching */
    fun addToQueue(song: Song) {
        if (controller == null) return
        
        // Check if song is already in queue
        if (queue.any { it.id == song.id }) {
            println("Song already in queue: ${song.title}")
            return
        }
        
        queue.add(song)

        // Check if we have a cached file, use it preferably for offline playback
        dbScope.launch {
            val downloadInfo = downloadDao.getDownload(song.id)
            val uri = if (downloadInfo?.status == DownloadStatus.COMPLETED && downloadInfo.localPath != null) {
                val cachedFile = File(downloadInfo.localPath)
                if (cachedFile.exists()) {
                    println("Using cached file for: ${song.title}")
                    "file://${downloadInfo.localPath}"
                } else {
                    song.audio
                }
            } else {
                song.audio
            }
            
            withContext(Dispatchers.Main) {
                uri?.let {
                    controller?.addMediaItem(MediaItem.fromUri(it))
                }
            }
            
            // Start downloading for cache if not already cached
            if (downloadInfo?.status != DownloadStatus.COMPLETED) {
                downloadSongForCache(song)
            }
        }
        
        updateQueueFlow()
    }

    /** Download a song for caching (runs in background) */
    private fun downloadSongForCache(song: Song) {
        dbScope.launch {
            val downloadInfo = downloadDao.getDownload(song.id)
            
            // Skip if already downloaded or downloading
            if (downloadInfo?.status == DownloadStatus.COMPLETED || 
                downloadInfo?.status == DownloadStatus.DOWNLOADING) {
                println("Song already cached or downloading: ${song.title}")
                return@launch
            }
            
            val targetFile = File(appContext.cacheDir, "${song.id}.mp3")
            
            val info = DownloadInfo(
                songId = song.id,
                status = DownloadStatus.DOWNLOADING,
                localPath = null
            )
            downloadDao.insert(info)
            
            try {
                println("Downloading song for cache: ${song.title}")
                val url = song.audio ?: throw Exception("No audio URL")
                val connection = java.net.URL(url).openStream()
                targetFile.outputStream().use { fileOut ->
                    connection.copyTo(fileOut)
                }

                // Update status
                downloadDao.update(info.copy(status = DownloadStatus.COMPLETED, localPath = targetFile.absolutePath))
                println("Downloaded song to cache: ${song.title}")
            } catch (e: Exception) {
                downloadDao.update(info.copy(status = DownloadStatus.FAILED, error = e.message))
                println("Failed to cache song: ${song.title} - ${e.message}")
            }
        }
    }

    /** Download a song to local storage (public API for manual downloads) */
    fun download(song: Song, targetFile: File) {
        dbScope.launch {
            val info = DownloadInfo(
                songId = song.id,
                status = DownloadStatus.DOWNLOADING,
                localPath = null
            )
            downloadDao.insert(info)

            try {
                // simple example using URL stream (replace with your preferred downloader)
                val url = song.audio ?: throw Exception("No audio URL")
                val connection = java.net.URL(url).openStream()
                targetFile.outputStream().use { fileOut ->
                    connection.copyTo(fileOut)
                }

                // update status
                downloadDao.update(info.copy(status = DownloadStatus.COMPLETED, localPath = targetFile.absolutePath))
            } catch (e: Exception) {
                downloadDao.update(info.copy(status = DownloadStatus.FAILED, error = e.message))
            }
        }
    }

    fun removeDownload(song: Song) {
        dbScope.launch {
            val downloadInfo = downloadDao.getDownload(song.id)
            if (downloadInfo != null) {
                // Delete local file if exists
                downloadInfo.localPath?.let { path ->
                    val file = File(path)
                    if (file.exists()) {
                        file.delete()
                        println("Deleted cached file: ${song.title}")
                    }
                }
                // Remove from database
                downloadDao.update(downloadInfo.copy(status = DownloadStatus.IDLE, localPath = null, error = null))
            }
        }
    }

    /** Clean up all cached songs in the queue */
    private fun cleanupAllCache() {
        val songsToCleanup = queue.toList() // Copy to avoid concurrent modification
        for (song in songsToCleanup) {
            removeDownload(song)
        }
        println("Cleaned up ${songsToCleanup.size} cached songs")
    }

    /** Get current download status */
    fun getDownloadStatus(songId: String, callback: (DownloadStatus?) -> Unit) {
        dbScope.launch {
            val status = downloadDao.getDownload(songId.toInt())?.status
            withContext(Dispatchers.Main) {
                callback(status)
            }
        }
    }

    fun pause() {
        controller?.pause()
    }

    /** Resume playback without restarting the song */
    fun resume() {
        controller?.play()
    }

    fun next() {
        val ctrl = controller ?: return
        val targetIndex = ctrl.currentMediaItemIndex + 1
        
        if (targetIndex >= queue.size) {
            println("No next song in queue")
            return
        }
        
        // Try to use cached file before playing
        val targetSong = queue[targetIndex]
        ensureCachedMediaItem(targetIndex, targetSong) {
            ctrl.seekToNextMediaItem()
            ctrl.play()
            lastPlayedIndex = ctrl.currentMediaItemIndex
            _currentSong.value = targetSong
            updateQueueFlow()
        }
    }

    fun previous() {
        val ctrl = controller ?: return
        val targetIndex = ctrl.currentMediaItemIndex - 1
        
        if (targetIndex < 0) {
            // Just restart current song
            ctrl.seekTo(0)
            ctrl.play()
            return
        }
        
        // Try to use cached file before playing
        val targetSong = queue[targetIndex]
        ensureCachedMediaItem(targetIndex, targetSong) {
            ctrl.seekToPreviousMediaItem()
            ctrl.play()
            lastPlayedIndex = ctrl.currentMediaItemIndex
            _currentSong.value = targetSong
            updateQueueFlow()
        }
    }

    /** Ensures the MediaItem at the given index uses the cached file if available */
    private fun ensureCachedMediaItem(index: Int, song: Song, onReady: () -> Unit) {
        dbScope.launch {
            val downloadInfo = downloadDao.getDownload(song.id)
            
            if (downloadInfo?.status == DownloadStatus.COMPLETED && downloadInfo.localPath != null) {
                val cachedFile = File(downloadInfo.localPath)
                if (cachedFile.exists()) {
                    // Replace MediaItem with cached file
                    withContext(Dispatchers.Main) {
                        controller?.let { ctrl ->
                            val cachedUri = "file://${downloadInfo.localPath}"
                            // Remove old item and add cached one at same position
                            if (index < ctrl.mediaItemCount) {
                                ctrl.removeMediaItem(index)
                                ctrl.addMediaItem(index, MediaItem.fromUri(cachedUri))
                            }
                            println("Swapped to cached file for: ${song.title}")
                        }
                        onReady()
                    }
                    return@launch
                }
            }
            
            // No cache available, just play normally
            withContext(Dispatchers.Main) {
                onReady()
            }
        }
    }

    fun seekToPosition(positionMs: Long) {
        if (controller == null) return
        lastSeekTime = System.currentTimeMillis()
        controller?.seekTo(positionMs)
        _positionMs.value = positionMs
    }

    fun getQueue(): List<Song> = queue.toList()
    fun clearQueue() {
        controller?.let { ctrl ->
            // Keep current song, remove everything else
            val currentIndex = ctrl.currentMediaItemIndex
            val targetSize = currentIndex + 1
            
            // Collect songs to remove for cache cleanup
            val songsToRemove = if (queue.size > targetSize) {
                queue.subList(targetSize, queue.size).toList()
            } else {
                emptyList()
            }
            
            while (queue.size > targetSize) {
                queue.removeAt(queue.size - 1)
                val mediaCount = ctrl.mediaItemCount
                if (mediaCount > 0) ctrl.removeMediaItem(mediaCount - 1)
            }
            
            // Clean up cache for removed songs
            for (song in songsToRemove) {
                removeDownload(song)
            }
        }
        updateQueueFlow()
    }

    fun skipTo(song: Song) {
        val index = queue.indexOf(song)
        if (index == -1) {
            println("Song not found in queue")
            return
        }

        controller?.let { ctrl ->
            // Remove songs before the selected one
            repeat(index) {
                queue.removeAt(0)
                if (ctrl.mediaItemCount > 0) ctrl.removeMediaItem(0)
            }

            // Seek to start of the selected song
            ctrl.seekTo(0, 0)
            ctrl.play()
            _currentSong.value = song
            updateQueueFlow()
        }
    }
    fun getCurrentSong(): Song? = _currentSong.value
    fun getCurrentPositionMs(): Long = _positionMs.value

    fun reorderQueue(fromIndex: Int, toIndex: Int) {
        if (fromIndex < 0 || fromIndex >= queue.size ||
            toIndex < 0 || toIndex >= queue.size) {
            return
        }

        val item = queue.removeAt(fromIndex)
        queue.add(toIndex, item)

        controller?.let { ctrl ->
            ctrl.moveMediaItem(fromIndex, toIndex)
        }
        updateQueueFlow()
    }

    fun removeFromQueue(index: Int) {
        if (index < 0 || index >= queue.size) return

        queue.removeAt(index)
        controller?.let { ctrl ->
            if (index < ctrl.mediaItemCount) {
                ctrl.removeMediaItem(index)
            }
        }
        updateQueueFlow()
    }

    fun isPlaying(): Boolean = controller?.isPlaying == true

    fun getDurationMs(): Long = controller?.duration ?: 0L

    /** Update the queue state flow for reactive UI updates */
    private fun updateQueueFlow() {
        // Get current playing index to show only upcoming songs
        val currentIndex = controller?.currentMediaItemIndex ?: 0
        // Queue shows songs AFTER the current one (upcoming songs)
        _queueFlow.value = if (currentIndex + 1 < queue.size) {
            queue.subList(currentIndex + 1, queue.size).toList()
        } else {
            emptyList()
        }
    }
    
    /** Get the full queue including the current song */
    fun getFullQueue(): List<Song> = queue.toList()
    
    /** Get the current playing index */
    fun getCurrentIndex(): Int = controller?.currentMediaItemIndex ?: 0
}
