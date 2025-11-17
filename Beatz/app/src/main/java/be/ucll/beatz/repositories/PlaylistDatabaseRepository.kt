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
                    Playlist(name = "favorites", image = "https://ljwuuingiufvyscnwdac.supabase.co/storage/v1/object/sign/songs/heart.jpg?token=eyJraWQiOiJzdG9yYWdlLXVybC1zaWduaW5nLWtleV81NjUzMWFkOC1iMTVjLTQ1YTMtOWFhNC05NjU5ODhkMTEyOTYiLCJhbGciOiJIUzI1NiJ9.eyJ1cmwiOiJzb25ncy9oZWFydC5qcGciLCJpYXQiOjE3NjMzODg0NDQsImV4cCI6MTc5NDkyNDQ0NH0.31eauDXgxO-eZAHbO8WKVorad4yGiCoiLkJGcUEBsMk")
                )
                addSongToPlaylist("favorites", 3)
                addSongToPlaylist("favorites", 10)
                addSongToPlaylist("favorites", 6)
            }

            if (dao.getPlaylistOrNull("Workout") == null) {
                dao.insertPlaylist(
                    Playlist(name = "Workout", image = "https://ljwuuingiufvyscnwdac.supabase.co/storage/v1/object/sign/songs/gym.png?token=eyJraWQiOiJzdG9yYWdlLXVybC1zaWduaW5nLWtleV81NjUzMWFkOC1iMTVjLTQ1YTMtOWFhNC05NjU5ODhkMTEyOTYiLCJhbGciOiJIUzI1NiJ9.eyJ1cmwiOiJzb25ncy9neW0ucG5nIiwiaWF0IjoxNzYzMzg4NDI4LCJleHAiOjE3OTQ5MjQ0Mjh9.cjfb3YmWXLvS4ATR_Ug-I8ho9qlYQlMy9u_xwarbgis")
                )
                addSongToPlaylist("Workout", 5)
                addSongToPlaylist("Workout", 20)
                addSongToPlaylist("Workout", 11)
            }

            if (dao.getPlaylistOrNull("History") != null) {
                removePlaylist("History")
            }
            dao.insertPlaylist(
                Playlist(name = "History", image = "https://ljwuuingiufvyscnwdac.supabase.co/storage/v1/object/sign/songs/clock.png?token=eyJraWQiOiJzdG9yYWdlLXVybC1zaWduaW5nLWtleV81NjUzMWFkOC1iMTVjLTQ1YTMtOWFhNC05NjU5ODhkMTEyOTYiLCJhbGciOiJIUzI1NiJ9.eyJ1cmwiOiJzb25ncy9jbG9jay5wbmciLCJpYXQiOjE3NjMzODg0MDIsImV4cCI6MTc5NDkyNDQwMn0.fmtj9HE95DEO3kNOgQ3jyn_eSY8gA6Xq725BPZhTV8s")
            )
        }
}