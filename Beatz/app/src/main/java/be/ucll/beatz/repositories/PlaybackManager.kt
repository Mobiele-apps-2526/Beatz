package be.ucll.beatz.repositories

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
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

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private var lastSeekTime = 0L
    private val pollingScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private lateinit var downloadDao: be.ucll.beatz.services.DownloadDao
    private lateinit var appContext: Context
    private val dbScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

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

        dbScope.launch {
            val downloadInfo = downloadDao.getDownload(song.id)
            val uri = if (downloadInfo?.status == DownloadStatus.COMPLETED && downloadInfo.localPath != null) {
                "file://${downloadInfo.localPath}"
            } else {
                song.audio
            }

            withContext(Dispatchers.Main) {
                if (uri != null) {
                    controller?.setMediaItem(MediaItem.fromUri(uri))
                    controller?.prepare()
                    controller?.play()
                    _currentSong.value = song
                }
            }
            download(song, File(appContext.cacheDir, "${song.id}.mp3"))
            removeDownload(song)
        }
    }

    /** Add song to queue (does not download automatically) */
    fun addToQueue(song: Song) {
        if (controller == null) return
        queue.add(song)

        dbScope.launch {
            val downloadInfo = downloadDao.getDownload(song.id)
            if (downloadInfo == null) {
                downloadDao.insert(
                    DownloadInfo(
                        songId = song.id,
                        localPath = null,
                        status = DownloadStatus.IDLE
                    )
                )
            }
        }

        song.audio?.let { audioUrl ->
            controller?.addMediaItem(MediaItem.fromUri(audioUrl))
        }
    }

    /** Download a song to local storage */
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
                    }
                }
                // Remove from database
                downloadDao.update(downloadInfo.copy(status = DownloadStatus.IDLE, localPath = null, error = null))
            }
        }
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
            while (queue.size > targetSize) {
                queue.removeAt(queue.size - 1)
                val mediaCount = ctrl.mediaItemCount
                if (mediaCount > 0) ctrl.removeMediaItem(mediaCount - 1)
            }
        }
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
        }
    }
    fun getCurrentSong(): Song? = _currentSong.value
    fun getCurrentPositionMs(): Long = _positionMs.value
}
