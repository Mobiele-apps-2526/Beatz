package be.ucll.beatz.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import be.ucll.beatz.models.Song
import be.ucll.beatz.repositories.PlaybackManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class QueueViewModel : ViewModel() {
    // Use the reactive queue flow from PlaybackManager
    val queue: StateFlow<List<Song>> = PlaybackManager.queueFlow
    val currentSong = PlaybackManager.currentSong

    init {
        // No static initialization - queue is managed dynamically
    }

    fun getQueue(): List<Song> {
        return PlaybackManager.getQueue()
    }

    fun currentSongClick(song: Song) {
        // Refresh queue state
    }

    fun updateQueue() {
        // Queue is now reactive via StateFlow, no manual update needed
    }

    fun clearQueue() {
        PlaybackManager.clearQueue()
    }

    fun selectSong(song: Song) {
        PlaybackManager.skipTo(song)
    }

    fun reorderQueue(fromIndex: Int, toIndex: Int) {
        // The queue flow is for upcoming songs (after current)
        // We need to adjust indices to account for the current song
        val currentIndex = PlaybackManager.getCurrentIndex()
        val adjustedFromIndex = currentIndex + 1 + fromIndex
        val adjustedToIndex = currentIndex + 1 + toIndex
        PlaybackManager.reorderQueue(adjustedFromIndex, adjustedToIndex)
    }

    fun removeSongFromQueue(song: Song) {
        val fullQueue = PlaybackManager.getFullQueue()
        val index = fullQueue.indexOf(song)
        if (index != -1) {
            PlaybackManager.removeFromQueue(index)
        }
    }

    fun addSongToQueue(song: Song) {
        PlaybackManager.addToQueue(song)
    }
}
