package be.ucll.beatz.repositories

import be.ucll.beatz.models.Song
import be.ucll.beatz.services.SongApi

class SongRepository : ISongRepository {
    override suspend fun getSongs(limit: String): List<Song> {
        val songs = SongApi.retrofitService.getSongs(limit = limit)
        println("Fetched ${songs.size} songs from Supabase")
        songs.forEach { println(it) }
        return songs
    }

    override suspend fun getSong(songId: Int): Song {
        // Supabase returns a list even when filtering by ID
        val result = SongApi.retrofitService.getSong(
            id = "eq.$songId",
            select = "*"
        )

        if (result.isEmpty()) {
            throw Exception("No song found with id=$songId")
        }

        val song = result.first()
        println("Fetched song: $song")
        return song
    }
}