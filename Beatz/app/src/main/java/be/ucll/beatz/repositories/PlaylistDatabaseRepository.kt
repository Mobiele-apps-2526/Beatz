package com.example.monkeyfinder.repositories

import be.ucll.beatz.models.Playlist
import be.ucll.beatz.repositories.IPlaylistRepository
import be.ucll.beatz.services.PlaylistDao

    class PlaylistDatabaseRepository(val dao: PlaylistDao) : IPlaylistRepository {
        override suspend fun getPlaylists(): List<Playlist> {
            if (dao.getPlaylists().isEmpty()) seed()
            return dao.getPlaylists()
        }
        override suspend fun getPlaylist(name: String): Playlist {
            return dao.getPlaylist(name)
        }
        override suspend fun removePlaylist(name: String) {
            val playlist = dao.getPlaylist(name)
            dao.removePlaylist(playlist)
        }
        override suspend fun addSongToPlaylist(playlistName: String, songId: Int) {
            val playlist = dao.getPlaylist(playlistName)
            val updated = playlist.copy(songIds = playlist.songIds + songId)
            dao.updatePlaylist(updated)
        }
        override suspend fun removeSongFromPlaylist(playlistName: String, songId: Int) {
            val playlist = dao.getPlaylist(playlistName)
            val updated = playlist.copy(songIds = playlist.songIds.filter { it != songId })
            dao.updatePlaylist(updated)
        }
        suspend fun seed() {
            if (dao.getPlaylistOrNull("favorites") == null) {
                dao.insertPlaylist(
                    Playlist(name = "favorites", image = "https://...heart.jpg")
                )
                addSongToPlaylist("favorites", 3)
                addSongToPlaylist("favorites", 10)
                addSongToPlaylist("favorites", 6)
            }

            if (dao.getPlaylistOrNull("Workout") == null) {
                dao.insertPlaylist(
                    Playlist(name = "Workout", image = "https://...gym.png")
                )
                addSongToPlaylist("Workout", 5)
                addSongToPlaylist("Workout", 20)
                addSongToPlaylist("Workout", 11)
            }
        }
}