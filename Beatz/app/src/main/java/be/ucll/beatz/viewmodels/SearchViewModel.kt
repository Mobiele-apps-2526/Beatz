package be.ucll.beatz.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import be.ucll.beatz.models.Song
import be.ucll.beatz.repositories.SongRepository
import be.ucll.beatz.repositories.PlaybackManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.content.Context

class SearchViewModel : ViewModel() {
    private val songRepository = SongRepository()

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong

    init {
        viewModelScope.launch {
            val loadedSongs = songRepository.getSongs("20")
            _songs.value = loadedSongs
        }
    }

    // Initialize the PlaybackManager
    fun initializePlayback(context: Context) {
        PlaybackManager.initialize(context)
    }

    fun playSong(song: Song) {
        PlaybackManager.clearQueue()
        PlaybackManager.addToQueue(song)
        PlaybackManager.play(song)
        _currentSong.value = song
    }
}
