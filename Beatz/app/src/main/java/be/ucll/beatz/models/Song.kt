package be.ucll.beatz.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Song(
    val id: Int,
    val title: String,
    val artists: List<String> = emptyList(),
    val genre: Genre,
    val moods: List<String> = emptyList(),
    val audio: String = "",
    val image: String = "",
    val lyrics: String = "",
    val color: String = "",
    val duration: Int = 0
)


@Serializable
enum class Genre {
    @SerialName("House") HOUSE,
    @SerialName("Electronic") ELECTRONIC,
    @SerialName("Drum & Bass") DRUM_AND_BASS,
    @SerialName("Indie Dance") INDIE_DANCE,
    @SerialName("Electronic Pop") ELECTRONIC_POP,
    @SerialName("Melodic Dubstep") MELODIC_DUBSTEP,
    @SerialName("Bass") BASS
}

