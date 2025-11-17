package be.ucll.beatz.repositories

import be.ucll.beatz.models.Playlist

interface IPlaylistRepository {
    suspend fun getPlaylists(): List<Playlist>
    suspend fun getPlaylist(name: String): Playlist

    suspend fun removePlaylist(name: String)
    suspend fun addSongToPlaylist(playlistName: String, songId: Int)

    suspend fun removeSongFromPlaylist(playlistName: String, songId: Int)
}