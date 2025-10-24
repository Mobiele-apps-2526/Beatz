package be.ucll.beatz

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import be.ucll.beatz.ui.theme.BeatzTheme
import be.ucll.beatz.ui.views.SearchView
import be.ucll.beatz.viewmodels.SearchViewModel

class MainActivity : ComponentActivity() {
    private val searchViewModel: SearchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize PlaybackManager here
        searchViewModel.initializePlayback(this)

        setContent {
            BeatzTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SearchView(viewModel = searchViewModel, modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}