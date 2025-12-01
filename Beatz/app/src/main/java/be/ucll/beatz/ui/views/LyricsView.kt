package be.ucll.beatz.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.foundation.clickable
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import be.ucll.beatz.ui.theme.SongCard
import be.ucll.beatz.viewmodels.LyricsViewModel

@Composable
fun LyricsView(viewModel: LyricsViewModel) {
    val currentSong by viewModel.currentSong.collectAsState()
    val songColor = Color(currentSong?.color?.toColorInt() ?: 0xFF1C1B1F.toInt())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(songColor)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            NowPlaying(viewModel)
            LyricsScreen(viewModel)
        }
    }
}

@Composable
fun LyricsScreen(viewModel: LyricsViewModel) {
    val currentSong by viewModel.currentSong.collectAsState()
    val lyricsJson = currentSong?.lyrics

    if (lyricsJson.isNullOrBlank()) {
        Text("No lyrics available for this song.", color = Color.White)
        return
    }

    val lines = viewModel.formatJsonLyrics(lyricsJson)
    val currentPos by viewModel.playbackPosition.collectAsState(initial = 0L)
    val currentIndex = lines.indexOfLast { it.timeMs <= currentPos }
    if (lines.isEmpty()) {
        Text("No lyrics available for this song.", color = Color.White)
    } else {
        val listState = rememberLazyListState()
        val viewportHeight = remember { androidx.compose.runtime.mutableStateOf(0) }
        val density = LocalDensity.current
        val itemHeight = 48.dp
        val itemHeightPx = with(density) { itemHeight.toPx() }

        // When the currentIndex changes, animate scroll to place the current item roughly in the center
        LaunchedEffect(currentIndex, viewportHeight.value) {
            if (currentIndex >= 0 && viewportHeight.value > 0) {
                val centerOffset = (viewportHeight.value / 2f - itemHeightPx / 2f).toInt().coerceAtLeast(0)
                listState.animateScrollToItem(currentIndex, centerOffset)
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .onSizeChanged { viewportHeight.value = it.height },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            itemsIndexed(lines) { index, line ->
                val isClickable = (line.time != null && line.timeMs < Long.MAX_VALUE)
                val clickModifier = if (isClickable) Modifier.clickable { viewModel.seekToTime(line.time) } else Modifier

                Text(
                    text = line.line,
                    color = if (index == currentIndex) Color.White else Color(0xFF9E9E9E),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight)
                        .then(clickModifier)
                        .padding(vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun NowPlaying(viewModel: LyricsViewModel) {
    val currentSong by viewModel.currentSong.collectAsState()
    currentSong?.let { song ->
        SongCard(
            song = song,
            onItemClick = { viewModel.currentSongClick(it) }
        )
    }
}
