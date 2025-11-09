package be.ucll.beatz.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import be.ucll.beatz.models.Song
import be.ucll.beatz.repositories.PlaybackManager
import be.ucll.beatz.repositories.SongRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class QueueViewModel : ViewModel() {
    val queue = MutableStateFlow<List<Song>>(emptyList())
    private val songRepository = SongRepository()

    private val _currentSong = MutableStateFlow<Song>(getCurrentSong())
    val currentSong: StateFlow<Song> = _currentSong

    init {
        viewModelScope.launch {
            val songs = songRepository.getSongs("5")
            queue.value = songs
            for (song in songs) {
                PlaybackManager.addToQueue(song)
            }
        }
    }
    fun getQueue(): List<Song> {
        val queue: List<Song> = PlaybackManager.getQueue()
        return queue
    }

    fun getCurrentSong(): Song {
        val currentSong = PlaybackManager.getCurrentSong()
        return currentSong
    }

    fun currentSongClick(song: Song) {
        queue.value = getQueue()
    }

    fun updateQueue() {
        queue.value = getQueue()
        _currentSong.value = getCurrentSong()
    }

    fun clearQueue() {
        PlaybackManager.clearQueue()
        updateQueue()
    }
    fun selectSong(song: Song) {
        PlaybackManager.skipTo(song)
        updateQueue()
    }
}