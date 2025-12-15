package be.ucll.beatz.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import be.ucll.beatz.repositories.PlaybackManager
import be.ucll.beatz.ui.components.MiniPlayer
import be.ucll.beatz.viewmodels.LyricsViewModel
import kotlinx.coroutines.launch

@Composable
fun LyricsView(
    viewModel: LyricsViewModel,
    onMiniPlayerClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val currentSong by viewModel.currentSong.collectAsState()
    val songColor = Color(currentSong?.color?.toColorInt() ?: 0xFF1C1B1F.toInt())
    val playbackPosition by viewModel.playbackPosition.collectAsState()
    
    // Calculate progress
    val duration = currentSong?.duration?.times(1000L) ?: 1L
    val progress = if (duration > 0) (playbackPosition.toFloat() / duration.toFloat()) else 0f
    val isPlaying = PlaybackManager.isPlaying()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(songColor)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            // Mini Player at top
            currentSong?.let { song ->
                MiniPlayer(
                    currentSong = song,
                    progress = progress,
                    isPlaying = isPlaying,
                    onMiniPlayerClick = onMiniPlayerClick,
                    onPlayPauseClick = {
                        if (isPlaying) {
                            PlaybackManager.pause()
                        } else {
                            PlaybackManager.resume()
                        }
                    },
                    modifier = Modifier.padding(8.dp)
                )
            }
            
            LyricsScreen(viewModel, Modifier.weight(1f))
        }
    }
}

@Composable
fun LyricsScreen(viewModel: LyricsViewModel, modifier: Modifier = Modifier) {
    val currentSong by viewModel.currentSong.collectAsState()
    val lyricsJson = currentSong?.lyrics

    if (lyricsJson.isNullOrBlank()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No lyrics available for this song.", color = Color.White)
        }
        return
    }

    val lines = viewModel.formatJsonLyrics(lyricsJson)
    val currentPos by viewModel.playbackPosition.collectAsState(initial = 0L)
    val scope = rememberCoroutineScope()

    var userSelectedIndex by remember { mutableStateOf(-1) }

    val currentIndex = lines.indexOfLast { it.timeMs <= currentPos }

        // Reset userSelectedIndex if playback continues after click
        LaunchedEffect(currentIndex, userSelectedIndex) {
            if (userSelectedIndex != -1 && currentIndex > userSelectedIndex) {
                userSelectedIndex = -1
            }
        }

    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val itemHeight = 48.dp
    val itemHeightPx = with(density) { itemHeight.toPx() }

    // Auto-scroll
    LaunchedEffect(currentIndex) {
        if (currentIndex >= 0) {
            val viewportHeightPx = listState.layoutInfo.viewportEndOffset
            val centerOffset = (viewportHeightPx / 2f - itemHeightPx / 2f).toInt().coerceAtLeast(0)
            scope.launch {
                listState.animateScrollToItem(currentIndex, centerOffset)
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        itemsIndexed(lines) { index, line ->
            val isCurrent = index == currentIndex
            val isSelected = index == userSelectedIndex

            Text(
                text = line.line,
                color = if (isCurrent || isSelected) Color.White else Color(0xFF9E9E9E),
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(itemHeight)
                    .clickable {
                        if (line.timeMs < Long.MAX_VALUE) {
                            scope.launch {
                                viewModel.seekToTime(line.time)
                                userSelectedIndex = index
                                listState.animateScrollToItem(index)
                            }
                        }
                    }
                    .padding(vertical = 2.dp)
            )
        }
    }
}
