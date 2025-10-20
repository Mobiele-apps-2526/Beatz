package be.ucll.beatz.models


import android.R
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.Date

@Entity(tableName = "songs")
@Serializable
data class Song(
    @PrimaryKey
    val id: Int,
    val title: String,
    val artists: Array<String>,
    val genre: Genre,
    val moods: Array<String>,
    val audio: String,
    val image: String,
    val lyrics: String,
    val color: String,
    val duration: Int
)

enum class Genre(val value: String){
    HOUSE("House"),
    ELECTRONIC("Electronic"),
    DRUM_AND_BASS("Drum & Bass"),
    INDIE_DANCE("Indie Dance"),
    ELECTRONIC_POP("Electronic Pop"),
    MELODIC_DUBSTEP("Melodic Dubstep"),
    BASS("Bass")
}


