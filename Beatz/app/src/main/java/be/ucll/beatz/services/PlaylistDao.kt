package be.ucll.beatz.services

import androidx.room.Dao
import androidx.room.Delete
import be.ucll.beatz.models.Playlist
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY name DESC")
    suspend fun getPlaylists(): List<Playlist>

    @Query("SELECT * FROM playlists WHERE name = :playlistName")
    suspend fun getPlaylist(playlistName: String): Playlist

    @Insert
    suspend fun insertPlaylist(playlist: Playlist)

    @Delete
    suspend fun removePlaylist(playlist: Playlist)

    @Update
    suspend fun updatePlaylist(playlist: Playlist)

    @Query("SELECT * FROM playlists WHERE name = :playlistName")
    suspend fun getPlaylistOrNull(playlistName: String): Playlist?
}