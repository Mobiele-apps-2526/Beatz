package be.ucll.beatz.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import be.ucll.beatz.ui.theme.ClickableText
import be.ucll.beatz.ui.theme.SongCard
import be.ucll.beatz.ui.theme.SongList
import be.ucll.beatz.viewmodels.LyricsViewModel
import be.ucll.beatz.viewmodels.QueueViewModel

@Composable
fun QueueView(
    viewModel: QueueViewModel,
    modifier: Modifier = Modifier
) {
    val queue by viewModel.queue.collectAsState()
    val currentSong by viewModel.currentSong.collectAsState()
    val songColor = Color(
        currentSong?.color?.toColorInt() ?: 0xFFFFFFFF.toInt()
    )
    Box( modifier = Modifier
        .fillMaxSize()
        .background(songColor)
        .padding(16.dp)) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            NowPlaying(viewModel)
            Spacer(modifier = Modifier.height(4.dp))
            Row() {
                Text(
                    text = "Queue",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .padding(8.dp)
                )
                Spacer(Modifier.width(200.dp))
                ClickableText(text = "Clear", onClick = { viewModel.clearQueue() })
            }
            Spacer(modifier = Modifier.height(4.dp))
            SongList(
                songs = queue,
                onListItemClick = { song -> viewModel.selectSong(song) },
                modifier = modifier)
        }
    }
}

@Composable
fun NowPlaying(viewModel: QueueViewModel) {
    val currentSong by viewModel.currentSong.collectAsState()

    // Only show SongCard if there's a song
    currentSong?.let { song ->
        SongCard(
            song = song,
            onItemClick = { viewModel.currentSongClick(it) }
        )
    }
}