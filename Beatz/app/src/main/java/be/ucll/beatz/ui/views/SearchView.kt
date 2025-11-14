package be.ucll.beatz.ui.views

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import be.ucll.beatz.ui.theme.SongList
import be.ucll.beatz.viewmodels.SearchViewModel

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