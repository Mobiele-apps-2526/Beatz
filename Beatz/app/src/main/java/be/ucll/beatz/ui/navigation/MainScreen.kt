package be.ucll.beatz.ui.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import be.ucll.beatz.models.Playlist
import be.ucll.beatz.repositories.IPlaylistRepository
import be.ucll.beatz.repositories.PlaybackManager
import be.ucll.beatz.ui.components.BottomNavBar
import be.ucll.beatz.ui.components.MiniPlayer
import be.ucll.beatz.ui.views.*
import be.ucll.beatz.viewmodels.*

sealed class Screen(val route: String) {
    data object Search : Screen("search")
    data object Library : Screen("library")
    data object Player : Screen("player")
    data object Lyrics : Screen("lyrics")
    data object Queue : Screen("queue")

    data object PlaylistDetail : Screen("playlistDetail/{playlistId}") {
        fun createRoute(id: String) = "playlistDetail/$id"
    }
}

@Composable
fun MainScreen(
    playlistRepository: IPlaylistRepository,
    searchViewModel: SearchViewModel,
    lyricsViewModel: LyricsViewModel,
    queueViewModel: QueueViewModel,
) {
    val navController = rememberNavController()

    val currentSong by PlaybackManager.currentSong.collectAsState()
    val playbackPosition by PlaybackManager.positionMs.collectAsState()

    val duration = currentSong?.duration?.times(1000L) ?: 1L
    val progress = (playbackPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    val isPlaying = PlaybackManager.isPlaying()

    val libraryViewModel = remember { LibraryViewModel(playlistRepository) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Search.route

    val showMiniPlayer = currentRoute != Screen.Player.route && currentSong != null
    val showBottomNav = currentRoute in listOf(
        Screen.Search.route,
        Screen.Library.route,
        Screen.PlaylistDetail.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                Column {
                    if (showMiniPlayer) {
                        MiniPlayer(
                            currentSong = currentSong,
                            progress = progress,
                            isPlaying = isPlaying,
                            onMiniPlayerClick = {
                                navController.navigate(Screen.Player.route)
                            },
                            onPlayPauseClick = {
                                if (isPlaying) PlaybackManager.pause()
                                else PlaybackManager.resume()
                            },
                            modifier = Modifier.padding(8.dp)
                        )
                    }

                    BottomNavBar(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            navController.navigate(route) {
                                popUpTo(Screen.Search.route)
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Search.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            composable(Screen.Search.route) {
                SearchView(
                    viewModel = searchViewModel,
                    libraryViewModel = libraryViewModel
                )
            }

            composable(Screen.Library.route) {
                LibraryView(
                    viewModel = libraryViewModel,
                    onPlaylistClick = { playlist ->
                        libraryViewModel.selectPlaylist(playlist)
                        navController.navigate(
                            Screen.PlaylistDetail.createRoute(playlist.id)
                        )
                    }
                )
            }

            composable(
                route = Screen.PlaylistDetail.route,
                arguments = listOf(navArgument("playlistId") { type = NavType.StringType })
            ) { entry ->
                val playlistId = entry.arguments?.getString("playlistId")!!
                val playlist = libraryViewModel.getPlaylistById(playlistId)

                PlaylistView(
                    viewModel = libraryViewModel,
                    playlist = playlist,
                    onBackClick = { navController.popBackStack() },
                    onSongClick = {
                        navController.navigate(Screen.Player.route)
                    }
                )
            }

            composable(Screen.Player.route) {
                currentSong?.let { song ->
                    PlayerView(
                        currentSong = song,
                        isPlaying = isPlaying,
                        onPlayPauseClick = {
                            if (isPlaying) PlaybackManager.pause()
                            else PlaybackManager.resume()
                        },
                        onNextClick = { PlaybackManager.next() },
                        onPrevClick = { PlaybackManager.previous() },
                        playbackProgress = progress,
                        onSeek = { seekProgress ->
                            val durationMs = song.duration?.times(1000L) ?: 0L
                            PlaybackManager.seekToPosition((seekProgress * durationMs).toLong())
                        },
                        onBackClick = { navController.popBackStack() },
                        onLyricsClick = { 
                            navController.navigate(Screen.Lyrics.route) {
                                popUpTo(Screen.Player.route) { inclusive = true }
                            }
                        },
                        onQueueClick = { 
                            navController.navigate(Screen.Queue.route) {
                                popUpTo(Screen.Player.route) { inclusive = true }
                            }
                        }
                    )
                }
            }

            composable(Screen.Lyrics.route) {
                LyricsView(
                    viewModel = lyricsViewModel,
                    onMiniPlayerClick = { 
                        navController.navigate(Screen.Player.route) {
                            popUpTo(Screen.Lyrics.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Queue.route) {
                QueueView(
                    viewModel = queueViewModel,
                    onBackClick = { navController.popBackStack() },
                    onMiniPlayerClick = { 
                        navController.navigate(Screen.Player.route) {
                            popUpTo(Screen.Queue.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}