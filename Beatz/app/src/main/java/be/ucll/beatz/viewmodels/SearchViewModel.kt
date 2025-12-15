package be.ucll.beatz.viewmodels

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import be.ucll.beatz.models.Genre
import be.ucll.beatz.models.Mood
import be.ucll.beatz.models.Song
import be.ucll.beatz.repositories.PlaybackManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import androidx.compose.runtime.State
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SearchViewModel : ViewModel() {

    private val _songs = MutableStateFlow<List<Song>>(emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _genreFilter = MutableStateFlow<Genre?>(null)

    private val _moodFilter = MutableStateFlow<Mood?>(null)

    val suggestions: StateFlow<List<Song>> = combine(
        _songs, _searchQuery, _genreFilter, _moodFilter
    ) { songs, query, genre, mood ->
        songs.filter { song ->
            val matchesTitle = song.title.contains(query, ignoreCase = true)
            val matchesArtists = song.artists.toString().contains(query, ignoreCase = true)
            val matchesGenre = genre?.let { song.genre == it } ?: true
            val matchesMood = mood?.let { m -> song.moods?.contains(m) == true } ?: true
            (matchesTitle || matchesArtists) && matchesGenre && matchesMood
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val availableMoods: StateFlow<List<String>> = combine(
        _songs, _searchQuery, _genreFilter
    ) { songs, query, genre ->
        val filteredSongs = songs.filter { song ->
            val matchesTitle = song.title.contains(query, ignoreCase = true)
            val matchesArtists = song.artists.toString().contains(query, ignoreCase = true)
            val matchesGenre = genre?.let { song.genre == it } ?: true
            (matchesTitle || matchesArtists) && matchesGenre
        }

        val moods = filteredSongs
            .flatMap { it.moods ?: emptyList() }
            .distinct()
            .sortedBy { it.displayName }

        listOf("All") + moods.map { it.displayName }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = listOf("All")
    )
    fun onQueryChange(query: String) {
        _searchQuery.value = query
    }


    fun onGenreSelected(genre: Genre?) {
        _genreFilter.value = genre
        // Reset mood filter when genre changes if the current mood is no longer available
        _moodFilter.value?.let { currentMood ->
            viewModelScope.launch {
                availableMoods.first().let { moods ->
                    if (!moods.contains(currentMood.displayName)) {
                        _moodFilter.value = null
                    }
                }
            }
        }
    }

    fun onMoodSelected(mood: Mood?) {
        _moodFilter.value = mood
    }

    fun playSong(song: Song) {
        PlaybackManager.clearQueue()
        PlaybackManager.addToQueue(song)
        PlaybackManager.play(song)
    }

    fun setSongs(allSongs: List<Song>) {
        _songs.value = allSongs
    }

    fun addToQueue(song: Song) {
        PlaybackManager.addToQueue(song)
    }
}