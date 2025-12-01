package be.ucll.beatz.viewmodels

import androidx.lifecycle.ViewModel
import be.ucll.beatz.models.Song
import be.ucll.beatz.repositories.PlaybackManager
import kotlinx.coroutines.flow.StateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class LyricsViewModel: ViewModel() {
    val currentSong: StateFlow<Song?> = PlaybackManager.currentSong
    val playbackPosition: StateFlow<Long> = PlaybackManager.positionMs

    fun currentSongClick(song: Song) {
        val songs = song
    }
    fun setCurrentSong(song: Song) {
        PlaybackManager.play(song)
    }

    @Serializable
    private data class JsonLyricLine(val time: String? = null, val line: String)

    // A small structure for the UI to use - includes raw time and parsed line text.
    data class FormattedLyricLine(val time: String? = null, val timeMs: Long = Long.MAX_VALUE, val line: String)

    // Returns a list of `FormattedLyricLine` sorted by time and with empty lines filtered out.
    fun formatJsonLyrics(lyricsJson: String?): List<FormattedLyricLine> {
        if (lyricsJson.isNullOrBlank()) return emptyList()
        val parsed = try {
            val json = Json { ignoreUnknownKeys = true }
            json.decodeFromString<List<JsonLyricLine>>(lyricsJson)
        } catch (e: Exception) {
            null
        }

        if (parsed == null) return lyricsJson.lines()
            .map { FormattedLyricLine(null, Long.MAX_VALUE, if (it.trim().isEmpty()) "♪" else it.trim()) }

        // Keep original JSON order; do not sort by timestamp so empty entries remain at their original positions
        return parsed
            .map { JsonLyricLine -> FormattedLyricLine(JsonLyricLine.time, parseTimeToMs(JsonLyricLine.time), if (JsonLyricLine.line.trim().isEmpty()) "♪" else JsonLyricLine.line.trim()) }
    }

    // Seek to a specific time string; if parsing fails, no-op
    fun seekToTime(time: String?) {
        val ms = parseTimeToMs(time)
        if (ms == Long.MAX_VALUE) return
        PlaybackManager.seekToPosition(ms)
    }

    fun parseTimeToMs(time: String?): Long {
        if (time.isNullOrBlank()) return Long.MAX_VALUE

        try {
            val parts = time.split(":")
            if (parts.size < 2) return Long.MAX_VALUE

            val minutes = parts[0].toLongOrNull() ?: 0L
            var seconds = 0L
            var fractionMs = 0L

            // If there's a dot in the seconds part (mm:ss.xx), parse the fraction from that
            if (parts[1].contains('.')) {
                val secParts = parts[1].split('.')
                seconds = secParts.getOrNull(0)?.toLongOrNull() ?: 0L
                val fracStr = secParts.getOrNull(1) ?: ""
                if (fracStr.isNotEmpty()) {
                    fractionMs = when (fracStr.length) {
                        1 -> (fracStr.toLongOrNull() ?: 0L) * 100L // .1 => 100 ms
                        2 -> (fracStr.toLongOrNull() ?: 0L) * 10L  // .12 => 120 ms (centiseconds)
                        else -> fracStr.take(3).toLongOrNull() ?: 0L // .123 => 123 ms (milliseconds)
                    }
                }
            } else {
                // No dot. If a third part exists, interpret it as centiseconds (mm:ss:cc)
                seconds = parts[1].toLongOrNull() ?: 0L
                if (parts.size >= 3) {
                    val centis = parts[2].toLongOrNull() ?: 0L
                    fractionMs = centis * 10L
                }
            }

            return minutes * 60_000L + seconds * 1000L + fractionMs
        } catch (e: Exception) {
            return Long.MAX_VALUE
        }
    }
}
