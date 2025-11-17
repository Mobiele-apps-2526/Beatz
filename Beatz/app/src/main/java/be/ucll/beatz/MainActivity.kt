package be.ucll.beatz

import android.os.Bundle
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
import be.ucll.beatz.ui.theme.BeatzTheme
import be.ucll.beatz.ui.views.SearchView
import be.ucll.beatz.viewmodels.SearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private val searchViewModel: SearchViewModel by viewModels()
    private val songRepository = SongRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        PlaybackManager.initialize(this)

        lifecycleScope.launch {
            val songs = withContext(Dispatchers.IO) {
                try {
                    songRepository.getSongs("20")
                } catch (e: Exception) {
                    e.printStackTrace()
                    // Return an empty list on error
                    emptyList()
                }
            }
            // Always update the ViewModel with the result, even if it's empty.
            // The UI will then correctly display the state.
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