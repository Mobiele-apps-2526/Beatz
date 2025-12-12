package be.ucll.beatz.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import be.ucll.beatz.models.Playlist
import be.ucll.beatz.models.Song
import be.ucll.beatz.repositories.IPlaylistRepository
import be.ucll.beatz.repositories.PlaybackManager
import be.ucll.beatz.repositories.SongRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LibraryViewModel(
    private val playlistRepository: IPlaylistRepository
) : ViewModel() {

    private val _playlists = MutableStateFlow<List<Playlist>>(emptyList())
    val playlists: StateFlow<List<Playlist>> = _playlists.asStateFlow()

    private val _selectedPlaylist = MutableStateFlow<Playlist?>(null)
    val selectedPlaylist: StateFlow<Playlist?> = _selectedPlaylist.asStateFlow()

    private val _playlistSongs = MutableStateFlow<List<Song>>(emptyList())
    val playlistSongs: StateFlow<List<Song>> = _playlistSongs.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val songRepository = SongRepository()
    private var allSongs: List<Song> = emptyList()

    init {
        loadPlaylists()
        loadAllSongs()
    }

    private fun loadPlaylists() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _playlists.value = playlistRepository.getPlaylists()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun loadAllSongs() {
        viewModelScope.launch {
            try {
                allSongs = songRepository.getSongs("50")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun selectPlaylist(playlist: Playlist) {
        _selectedPlaylist.value = playlist
        loadPlaylistSongs(playlist)
    }

    fun clearSelectedPlaylist() {
        _selectedPlaylist.value = null
        _playlistSongs.value = emptyList()
    }

    /** Get a playlist by its id (same as name) */
    fun getPlaylistById(id: String): Playlist {
        return _playlists.value.find { it.id == id }
            ?: _selectedPlaylist.value
            ?: Playlist(name = id, image = "")
    }

    private fun loadPlaylistSongs(playlist: Playlist) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val songs = playlist.songIds.mapNotNull { songId ->
                    allSongs.find { it.id == songId }
                }
                _playlistSongs.value = songs
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun playSong(song: Song) {
        // Clear queue and add remaining songs from playlist
        PlaybackManager.clearQueue()
        val currentSongs = _playlistSongs.value
        val startIndex = currentSongs.indexOf(song)
        if (startIndex >= 0) {
            // Add all songs from the clicked one onwards
            currentSongs.drop(startIndex).forEach { PlaybackManager.addToQueue(it) }
        }
        PlaybackManager.play(song)
    }

    /** Play entire playlist from the beginning */
    fun playPlaylist(songs: List<Song>) {
        if (songs.isEmpty()) return
        PlaybackManager.clearQueue()
        // Add all songs to queue
        songs.forEach { PlaybackManager.addToQueue(it) }
        // Start playing the first song
        PlaybackManager.play(songs.first())
    }

    /** Add a single song to the queue */
    fun addToQueue(song: Song) {
        PlaybackManager.addToQueue(song)
    }

    fun refreshPlaylists() {
        loadPlaylists()
    }

    /** Add a song to a specific playlist */
    fun addSongToPlaylist(playlistName: String, songId: Int) {
        viewModelScope.launch {
            try {
                playlistRepository.addSongToPlaylist(playlistName, songId)
                // Refresh playlists to update song counts
                loadPlaylists()
                // If we're viewing this playlist, refresh its songs too
                _selectedPlaylist.value?.let { selected ->
                    if (selected.name == playlistName) {
                        val updatedPlaylist = playlistRepository.getPlaylist(playlistName)
                        _selectedPlaylist.value = updatedPlaylist
                        loadPlaylistSongs(updatedPlaylist)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    /** Remove a song from a specific playlist */
    fun removeSongFromPlaylist(playlistName: String, songId: Int) {
        viewModelScope.launch {
            try {
                playlistRepository.removeSongFromPlaylist(playlistName, songId)
                // Refresh playlists to update song counts
                loadPlaylists()
                // If we're viewing this playlist, refresh its songs too
                _selectedPlaylist.value?.let { selected ->
                    if (selected.name == playlistName) {
                        val updatedPlaylist = playlistRepository.getPlaylist(playlistName)
                        _selectedPlaylist.value = updatedPlaylist
                        loadPlaylistSongs(updatedPlaylist)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
