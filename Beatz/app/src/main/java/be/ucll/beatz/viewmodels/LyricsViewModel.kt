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
            .map { jsonLine ->
                val timeMs = parseTimeToMs(jsonLine.time)
                val displayLine = if (jsonLine.line.trim().isEmpty()) "♪" else jsonLine.line.trim()
                FormattedLyricLine(jsonLine.time, timeMs, displayLine).also {
                    println("LyricsViewModel: Formatted line - time=${jsonLine.time}, timeMs=$timeMs, line='$displayLine'")
                }
            }
    }

    // Seek to a specific time string; if parsing fails, no-op
    fun seekToTime(time: String?) {
        val ms = parseTimeToMs(time)
        println("LyricsViewModel: Seeking to time='$time' parsed as ${ms}ms")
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

            // Parse the seconds part, which may contain a decimal (mm:ss.cs format)
            if (parts[1].contains('.')) {
                val secParts = parts[1].split('.')
                seconds = secParts.getOrNull(0)?.toLongOrNull() ?: 0L
                val fracStr = secParts.getOrNull(1) ?: ""

                if (fracStr.isNotEmpty()) {
                    // The decimal part represents centiseconds (hundredths of a second)
                    // So we need to convert to milliseconds: centiseconds * 10
                    val centiseconds = when (fracStr.length) {
                        1 -> (fracStr.toLongOrNull() ?: 0L) * 10L  // .8 => 80 centiseconds
                        2 -> fracStr.toLongOrNull() ?: 0L          // .78 => 78 centiseconds
                        else -> fracStr.take(2).toLongOrNull() ?: 0L // .783 => 78 centiseconds
                    }
                    fractionMs = centiseconds * 10L  // Convert centiseconds to milliseconds
                }
            } else {
                // No dot in the seconds part
                seconds = parts[1].toLongOrNull() ?: 0L

                // If a third part exists, interpret it as centiseconds (mm:ss:cc)
                if (parts.size >= 3) {
                    val centis = parts[2].toLongOrNull() ?: 0L
                    fractionMs = centis * 10L
                }
            }

            return minutes * 60_000L + seconds * 1_000L + fractionMs
        } catch (e: Exception) {
            return Long.MAX_VALUE
        }
    }
}