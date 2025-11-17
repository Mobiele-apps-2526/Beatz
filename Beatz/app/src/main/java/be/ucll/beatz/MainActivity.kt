package be.ucll.beatz

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import be.ucll.beatz.repositories.PlaybackManager
import be.ucll.beatz.repositories.SongRepository
import be.ucll.beatz.services.PlaylistDatabase
import be.ucll.beatz.ui.theme.BeatzTheme
import be.ucll.beatz.ui.views.SearchView
import be.ucll.beatz.viewmodels.SearchViewModel
import com.example.monkeyfinder.repositories.PlaylistDatabaseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
class MainActivity : ComponentActivity() {

    private val searchViewModel: SearchViewModel by viewModels()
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
            Log.d("PlaylistDatabaseRepository", playlistRepository.getPlaylists().toString())
            Log.d("PlaylistDatabaseRepository", playlistRepository.getPlaylist("favorites").toString())
            Log.d("PlaylistDatabaseRepository", playlistRepository.getPlaylist("Workout").toString())
        }

        lifecycleScope.launch {
            val songs = withContext(Dispatchers.IO) {
                try {
                    songRepository.getSongs("20")
                } catch (e: Exception) {
                    e.printStackTrace()
                    emptyList()
                }
            }
            searchViewModel.setSongs(songs)
        }

        setContent {
            BeatzTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SearchView(viewModel = searchViewModel)
                }
            }
        }
    }
}