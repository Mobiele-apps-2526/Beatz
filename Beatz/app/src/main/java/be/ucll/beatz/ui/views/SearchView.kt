package be.ucll.beatz.ui.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import be.ucll.beatz.models.Genre
import be.ucll.beatz.models.Mood
import be.ucll.beatz.models.Song
import be.ucll.beatz.ui.components.AddToPlaylistDialog
import be.ucll.beatz.ui.components.SongList
import be.ucll.beatz.viewmodels.LibraryViewModel
import be.ucll.beatz.viewmodels.SearchViewModel

@Composable
fun SearchView(
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = viewModel(),
    libraryViewModel: LibraryViewModel? = null
) {
    val songs by viewModel.suggestions.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val playlists by libraryViewModel?.playlists?.collectAsState() ?: remember { mutableStateOf(emptyList()) }
    
    // State for the add to playlist dialog
    var showAddToPlaylistDialog by remember { mutableStateOf(false) }
    var selectedSongForPlaylist by remember { mutableStateOf<Song?>(null) }

    Column(modifier.fillMaxSize()) {
        SimpleSearchBar(
            query = searchQuery,
            onQueryChange = viewModel::onQueryChange,
            modifier = Modifier.fillMaxWidth()
        )

        Filters(
            onGenreSelected = viewModel::onGenreSelected,
            onMoodSelected = viewModel::onMoodSelected,
            viewModel = viewModel
        )
        if (songs.isEmpty()) {
            Text(
                text = "No songs found"
            )
        } else {
            Text(
                text = "${songs.size} songs found"
            )
            SongList(
                songs = songs,
                onListItemClick = { song -> viewModel.playSong(song) },
                modifier = Modifier.weight(1f),
                onAddToQueue = { song -> viewModel.addToQueue(song) },
                onAddToPlaylist = if (libraryViewModel != null) {
                    { song ->
                        selectedSongForPlaylist = song
                        showAddToPlaylistDialog = true
                    }
                } else null
            )
        }
    }
    
    // Add to Playlist Dialog
    if (showAddToPlaylistDialog && selectedSongForPlaylist != null) {
        AddToPlaylistDialog(
            song = selectedSongForPlaylist!!,
            playlists = playlists,
            onPlaylistSelected = { playlist ->
                selectedSongForPlaylist?.id?.let { songId ->
                    libraryViewModel?.addSongToPlaylist(playlist.name, songId)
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

@Composable
fun SimpleSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text("Search songs by title or artists") },
        modifier = modifier.padding(16.dp),
        singleLine = true
    )
}

@Composable
fun Filters(
    onGenreSelected: (Genre?) -> Unit,
    onMoodSelected: (Mood?) -> Unit,
    viewModel: SearchViewModel
) {
    Row(Modifier.fillMaxWidth()) {
        val genreNames = listOf("All") + Genre.entries.map { it.displayName }
        val availableMoods by viewModel.availableMoods.collectAsState()

        DropDown(
            label = "Genre",
            items = genreNames,
            onItemSelected = { name ->
                onGenreSelected(if (name == "All") null else Genre.fromDisplayName(name))
            },
            modifier = Modifier.weight(1f)
        )
        DropDown(
            label = "Mood",
            items = availableMoods,
            onItemSelected = { name ->
                onMoodSelected(if (name == "All") null else Mood.fromDisplayName(name))
            },
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropDown(
    label: String,
    items: List<String>,
    onItemSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedText by remember { mutableStateOf("All") }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        OutlinedTextField(
            value = selectedText,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(),
            textStyle = TextStyle(color = resolveItemColor(selectedText))
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item, color = resolveItemColor(item)) },
                    onClick = {
                        selectedText = item
                        onItemSelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

fun resolveItemColor(item: String?): Color {
    if (item == null || item == "All") return Color.White

    Genre.fromDisplayName(item)?.let { return it.color }
    Mood.fromDisplayName(item)?.let { return it.color }

    return Color.White // Fallback white
}
