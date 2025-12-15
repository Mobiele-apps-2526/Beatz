package be.ucll.beatz.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import be.ucll.beatz.models.Song
import coil.compose.rememberAsyncImagePainter


@Composable
fun SongCard(
    song: Song,
    onItemClick: (Song) -> Unit,
    onAddToQueue: ((Song) -> Unit)? = null,
    onAddToPlaylist: ((Song) -> Unit)? = null,
    onRemoveFromPlaylist: ((Song) -> Unit)? = null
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
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(2.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = song.artists?.joinToString(", ") ?: "Unknown Artist",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(2.dp)
                )
            }

            // Add to playlist button (only show if callback is provided)
            if (onAddToPlaylist != null) {
                IconButton(
                    onClick = { onAddToPlaylist(song) }
                ) {
                    Icon(
                        imageVector = Icons.Default.PlaylistAdd,
                        contentDescription = "Add to playlist",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Add to queue button (only show if callback is provided)
            if (onAddToQueue != null) {
                IconButton(
                    onClick = { onAddToQueue(song) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add to queue",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Remove from playlist button (only show if callback is provided)
            if (onRemoveFromPlaylist != null) {
                IconButton(
                    onClick = { onRemoveFromPlaylist(song) }
                ) {
                    Icon(
                        imageVector = Icons.Default.RemoveCircleOutline,
                        contentDescription = "Remove from playlist",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

    }
    HorizontalDivider(
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
        thickness = 0.8.dp,
        modifier = Modifier.padding(start = 20.dp).padding(end = 20.dp)

    )
}