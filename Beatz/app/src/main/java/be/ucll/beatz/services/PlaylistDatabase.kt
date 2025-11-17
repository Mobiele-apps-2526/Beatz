package be.ucll.beatz.services

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import be.ucll.beatz.models.Playlist

@Database(entities = [Playlist::class], version = 1)
@TypeConverters(Playlist::class)
abstract class PlaylistDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao
    companion object {
        private var INSTANCE: PlaylistDatabase? = null
        fun getInstance(context: Context): PlaylistDatabase {
            synchronized(this) {
                var instance = INSTANCE
                if(instance == null) {
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        PlaylistDatabase::class.java,
                        "playlist_database"
                    ).build()
                    INSTANCE = instance
                }
                return instance
            }
        }
    }
}