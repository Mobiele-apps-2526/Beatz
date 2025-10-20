package be.ucll.beatz.repositories

import be.ucll.beatz.models.Song
import be.ucll.beatz.services.SongApi

class SongRepository : ISongRepository {
    override suspend fun getSongs(): List<Song> {
        val songs = SongApi.retrofitService.getSongs()
        println("Fetched ${songs.size} songs from Supabase")
        songs.forEach { println(it) } // logs each song
        return songs
    }

    override suspend fun getSong(songId: Int): Song {
        val song = SongApi.retrofitService.getSong(songId)
        println("Fetched song: $song")
        return song
    }
}