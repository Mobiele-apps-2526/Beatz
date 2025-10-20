package be.ucll.beatz.repositories

import be.ucll.beatz.models.Song

interface ISongRepository {
    suspend fun getSongs(): List<Song>
    suspend fun getSong(songId: Int): Song
}