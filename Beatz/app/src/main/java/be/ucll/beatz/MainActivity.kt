package be.ucll.beatz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import be.ucll.beatz.ui.theme.BeatzTheme
import be.ucll.beatz.ui.views.QueueView
import be.ucll.beatz.ui.views.SearchView
import be.ucll.beatz.viewmodels.QueueViewModel
import be.ucll.beatz.viewmodels.SearchViewModel

class MainActivity : ComponentActivity() {
    private val searchViewModel: SearchViewModel by viewModels()
    private val queueViewModel: QueueViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize PlaybackManager here
        searchViewModel.initializePlayback(this)

        setContent {
            BeatzTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val currentSong by searchViewModel.currentSong.collectAsState()

                    if (currentSong != null) {
                        QueueView(queueViewModel)
                    } else {
                        SearchView(viewModel = searchViewModel, modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}