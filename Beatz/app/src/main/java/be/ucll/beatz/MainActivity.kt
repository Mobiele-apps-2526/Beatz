package be.ucll.beatz

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import be.ucll.beatz.repositories.PlaybackManager
import be.ucll.beatz.repositories.SongRepository
import be.ucll.beatz.services.PlaylistDatabase
import be.ucll.beatz.ui.navigation.MainScreen
import be.ucll.beatz.ui.theme.BeatzTheme
import be.ucll.beatz.viewmodels.LyricsViewModel
import be.ucll.beatz.viewmodels.QueueViewModel
import be.ucll.beatz.viewmodels.SearchViewModel
import com.example.monkeyfinder.repositories.PlaylistDatabaseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val lyricsViewmodel: LyricsViewModel by viewModels()
    private val searchViewModel: SearchViewModel by viewModels()
    private val queueViewModel: QueueViewModel by viewModels()
    private val songRepository = SongRepository()
    private lateinit var playlistRepository: PlaylistDatabaseRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        PlaybackManager.initialize(this)

        playlistRepository = PlaylistDatabaseRepository(
            PlaylistDatabase.getInstance(applicationContext).playlistDao()
        )

        lifecycleScope.launch(Dispatchers.IO) {
            playlistRepository.seed()
            Log.d("PlaylistDatabaseRepository", "Playlists seeded")
            Log.d("PlaylistDatabaseRepository", playlistRepository.getPlaylist("favorites").toString())
        }

        lifecycleScope.launch {
            val songs = withContext(Dispatchers.IO) {
                try {
                    songRepository.getSongs("50")
                } catch (e: Exception) {
                    e.printStackTrace()
                    emptyList()
                }
            }
            if (songs.isNotEmpty()) {
                searchViewModel.setSongs(songs)
                lyricsViewmodel.setCurrentSong(songs[0])
            }
        }

        setContent {
            BeatzTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(
                        playlistRepository = playlistRepository,
                        searchViewModel = searchViewModel,
                        lyricsViewModel = lyricsViewmodel,
                        queueViewModel = queueViewModel
                    )
                }
            }
        }
    }
}
