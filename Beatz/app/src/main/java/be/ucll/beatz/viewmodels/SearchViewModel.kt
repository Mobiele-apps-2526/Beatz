package be.ucll.beatz.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import be.ucll.beatz.models.Song
import be.ucll.beatz.repositories.SongRepository
import be.ucll.beatz.services.MusicService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
class SearchViewModel : ViewModel() {
    private var musicService: MusicService? = null
    private val songRepository = SongRepository()

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs

    fun setMusicService(service: MusicService?) {
        musicService = service
    }

    init {
        viewModelScope.launch {
            val loadedSongs = songRepository.getSongs()
            _songs.value = loadedSongs
        }
    }

    fun playSong(song: Song) {
        if (musicService != null) {
            musicService?.playSong(song.audio)
        }
    }
}