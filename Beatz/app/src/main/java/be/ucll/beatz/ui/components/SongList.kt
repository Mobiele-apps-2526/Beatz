package be.ucll.beatz.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import be.ucll.beatz.models.Song

@Composable
fun SongList(
    songs: List<Song>,
    onListItemClick: (Song) -> Unit,
    modifier: Modifier = Modifier,
    onAddToQueue: ((Song) -> Unit)? = null,
    onAddToPlaylist: ((Song) -> Unit)? = null
) {
    Column(modifier = modifier) {
        Box(modifier = Modifier.weight(weight = 0.9f, fill = true)) {
            LazyColumn {
                items(songs) { song ->
                    SongCard(
                        song = song,
                        onItemClick = onListItemClick,
                        onAddToQueue = onAddToQueue,
                        onAddToPlaylist = onAddToPlaylist
                    )
                }
            }
        }
    }
}