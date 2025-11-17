package be.ucll.beatz.models

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Song(
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String,
    @SerialName("artists") val artists: List<String>? = null,
    @SerialName("genre") val genre: Genre? = null,
    @SerialName("moods") val moods: List<Mood>? = null,
    @SerialName("audio") val audio: String? = null,
    @SerialName("image") val image: String? = null,
    @SerialName("lyrics") val lyrics: String? = null,
    @SerialName("color") val color: String? = null,
    @SerialName("duration") val duration: Int? = null
)

@Serializable
enum class Genre(val displayName: String, val colorHex: Long) {
    @SerialName("House") HOUSE("House", 0xFFFFFF00),
    @SerialName("Electronic") ELECTRONIC("Electronic", 0xFFFFFFFF),
    @SerialName("Drum & Bass") DRUM_AND_BASS("Drum & Bass", 0xFFFF00FF),
    @SerialName("Indie Dance") INDIE_DANCE("Indie Dance", 0xFFFFA500),
    @SerialName("Electronic Pop") ELECTRONIC_POP("Electronic Pop", 0xFFD8BFD8),
    @SerialName("Melodic Dubstep") MELODIC_DUBSTEP("Melodic Dubstep", 0xFF00FFFF),
    @SerialName("Bass") BASS("Bass", 0xFF000000);

    val color: Color get() = Color(colorHex)

    companion object {
        fun fromDisplayName(name: String): Genre? = Genre.entries.find { it.displayName == name }
    }
}

@Serializable
enum class Mood(val displayName: String, val colorHex: Long) {
    @SerialName("Dreamy") DREAMY("Dreamy", 0xFFB3CFF0),
    @SerialName("Euphoric") EUPHORIC("Euphoric", 0xFFFFD54F),
    @SerialName("Happy") HAPPY("Happy", 0xFFFFEB3B),
    @SerialName("Hopeful") HOPEFUL("Hopeful", 0xFF8BC34A),
    @SerialName("Restless") RESTLESS("Restless", 0xFFE57373),
    @SerialName("Romantic") ROMANTIC("Romantic", 0xFFE1BEE7),
    @SerialName("Mysterious") MYSTERIOUS("Mysterious", 0xFF512DA8),
    @SerialName("Energetic") ENERGETIC("Energetic", 0xFFFF9800),
    @SerialName("Epic") EPIC("Epic", 0xFF455A64),
    @SerialName("Glamorous") GLAMOROUS("Glamorous", 0xFFCE93D8),
    @SerialName("Sad") SAD("Sad", 0xFF90A4AE),
    @SerialName("Angry") ANGRY("Angry", 0xFFD32F2F),
    @SerialName("Dark") DARK("Dark", 0xFF212121),
    @SerialName("Gloomy") GLOOMY("Gloomy", 0xFF37474F),
    @SerialName("Powerful") POWERFUL("Powerful", 0xFF004D40),
    @SerialName("Majestic") MAJESTIC("Majestic", 0xFF283593),
    @SerialName("Dramatic") DRAMATIC("Dramatic", 0xFFBF360C),
    @SerialName("Positive") POSITIVE("Positive", 0xFF00E676),
    @SerialName("Exciting") EXCITING("Exciting", 0xFFFF7043),
    @SerialName("Chasing") CHASING("Chasing", 0xFF1976D2),
    @SerialName("Eccentric") ECCENTRIC("Eccentric", 0xFFFFC107),
    @SerialName("Heavy") HEAVY("Heavy", 0xFF263238),
    @SerialName("Suspense") SUSPENSE("Suspense", 0xFF3E2723),
    @SerialName("Elegant") ELEGANT("Elegant", 0xFFBDBDBD),
    @SerialName("Floating") FLOATING("Floating", 0xFF81D4FA),
    @SerialName("Quirky") QUIRKY("Quirky", 0xFFFF8A65),
    @SerialName("Sentimental") SENTIMENTAL("Sentimental", 0xFFCE775F),
    @SerialName("Scary") SCARY("Scary", 0xFF000000),
    @SerialName("Fear") FEAR("Fear", 0xFF424242),
    @SerialName("Peaceful") PEACEFUL("Peaceful", 0xFF9E9E9E);

    val color: Color get() = Color(colorHex)

    companion object {
        fun fromDisplayName(name: String): Mood? = Mood.entries.find { it.displayName == name }
    }
}