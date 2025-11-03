package be.ucll.beatz.ui.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import be.ucll.beatz.models.Song
import be.ucll.beatz.viewmodels.SearchViewModel
import coil.compose.rememberAsyncImagePainter


@Composable fun SearchView(
    viewModel: SearchViewModel,
    modifier: Modifier = Modifier
) {
    val songs by viewModel.songs.collectAsState()

    SongList(
        songs = songs,
        onListItemClick = { song -> viewModel.playSong(song) },
        modifier = modifier
    )
}

@Composable
fun SongList(
    songs: List<Song>,
    onListItemClick: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Box(modifier = Modifier.weight(weight = 0.9f, fill = true)) {
            LazyColumn {
                items(songs) { song ->
                    SongCard(
                        song = song,
                        onItemClick = onListItemClick
                    )
                }
            }
        }
    }
}

@Composable
fun SongCard(
    song: Song,
    onItemClick: (Song) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        ),
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable { onItemClick(song) },
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    )
    {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .padding(start = 16.dp)
            ) {


                Image(
                    painter = rememberAsyncImagePainter(song.image),
                    contentDescription = "AlbumArt",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(60.dp).clip(RoundedCornerShape(16.dp))
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Column {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(2.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artists.joinToString(", "),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(2.dp)
                )
            }

        }

    }
    HorizontalDivider(
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
        thickness = 0.8.dp,
        modifier = Modifier.padding(start = 20.dp).padding(end = 20.dp)

        )
}