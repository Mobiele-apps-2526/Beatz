package be.ucll.beatz.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import be.ucll.beatz.models.Playlist
import be.ucll.beatz.models.Song
import be.ucll.beatz.ui.components.AddToPlaylistDialog
import be.ucll.beatz.ui.components.SongCard
import be.ucll.beatz.viewmodels.LibraryViewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistView(
    viewModel: LibraryViewModel,
    playlist: Playlist,
    onBackClick: () -> Unit,
    onSongClick: (Song) -> Unit,
    modifier: Modifier = Modifier
) {
    val playlistSongs by viewModel.playlistSongs.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val allPlaylists by viewModel.playlists.collectAsState()
    
    // State for the add to playlist dialog
    var showAddToPlaylistDialog by remember { mutableStateOf(false) }
    var selectedSongForPlaylist by remember { mutableStateOf<Song?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top bar with back button
        TopAppBar(
            title = { },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
        )

        // Playlist header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Playlist cover
            AsyncImage(
                model = playlist.image,
                contentDescription = "${playlist.name} cover",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(180.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Playlist name
            Text(
                text = playlist.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Song count
            Text(
                text = "${playlist.songIds.size} songs",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Play all button
            if (playlistSongs.isNotEmpty()) {
                Button(
                    onClick = {
                        viewModel.playPlaylist(playlistSongs)
                    },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play all",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Play All")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Song list
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (playlistSongs.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No songs in this playlist",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(playlistSongs) { song ->
                    SongCard(
                        song = song,
                        onItemClick = { 
                            viewModel.playSong(it)
                            onSongClick(it) 
                        },
                        onAddToQueue = { viewModel.addToQueue(it) },
                        onAddToPlaylist = { songToAdd ->
                            selectedSongForPlaylist = songToAdd
                            showAddToPlaylistDialog = true
                        },
                        onRemoveFromPlaylist = { songToRemove ->
                            songToRemove.id.let { id ->
                                viewModel.removeSongFromPlaylist(playlist.name, id)
                            }
                        }
                    )
                }
            }
        }
    }
    
    // Add to Playlist Dialog
    if (showAddToPlaylistDialog && selectedSongForPlaylist != null) {
        AddToPlaylistDialog(
            song = selectedSongForPlaylist!!,
            playlists = allPlaylists,
            onPlaylistSelected = { targetPlaylist ->
                selectedSongForPlaylist?.id?.let { songId ->
                    viewModel.addSongToPlaylist(targetPlaylist.name, songId)
                }
                showAddToPlaylistDialog = false
                selectedSongForPlaylist = null
            },
            onDismiss = {
                showAddToPlaylistDialog = false
                selectedSongForPlaylist = null
            }
        )
    }
}
