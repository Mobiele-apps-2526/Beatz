package be.ucll.beatz.repositories

import be.ucll.beatz.models.Song
import be.ucll.beatz.services.SongApi

class SongRepository : ISongRepository {
    override suspend fun getSongs(): List<Song> {
        return SongApi.retrofitService.getSongs()
    }

    override suspend fun getSong(songId: Int): Song {
        return SongApi.retrofitService.getSong(songId)
    }
}