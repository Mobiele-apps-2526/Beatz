package be.ucll.beatz.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

@Entity(tableName = "playlists")
data class Playlist(
    @PrimaryKey val name: String,
    val songIds: List<Int> = emptyList(),
    val duration: Int = 0,
    val image: String
) {
    // Use name as the unique identifier for navigation
    val id: String get() = name
    companion object {
        @TypeConverter
        @JvmStatic
        fun fromSongIds(songIds: List<Int>): String {
            return songIds.joinToString(",")
        }

        @TypeConverter
        @JvmStatic
        fun toSongIds(data: String): List<Int> {
            if (data.isBlank()) return emptyList()
            return data.split(",").map { it.toInt() }
        }
    }
}