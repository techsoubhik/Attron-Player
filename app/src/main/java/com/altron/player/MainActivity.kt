package com.altron.player

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.altron.player.core.data.AltronDatabase
import com.altron.player.core.data.PlaylistRepository
import com.altron.player.core.data.PlaylistViewModel
import com.altron.player.core.data.PlaylistViewModelFactory
import com.altron.player.ui.components.AltronBottomBar
import com.altron.player.ui.components.NavScreen
import com.altron.player.ui.playlists.PlaylistsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AltronApp()
        }
    }
}

@Composable
fun AltronApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val database = remember {
        Room.databaseBuilder(
            context.applicationContext,
            AltronDatabase::class.java,
            "altron_database"
        ).build()
    }
    val repository = remember { PlaylistRepository(database.playlistDao()) }
    val playlistViewModel: PlaylistViewModel = viewModel(
        factory = PlaylistViewModelFactory(repository)
    )

    val navController = rememberNavController()
    var currentScreen by remember { mutableStateOf(NavScreen.VIDEOS) }
    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            AltronBottomBar(
                currentScreen = currentScreen,
                onScreenSelected = { screen ->
                    currentScreen = screen
                    navController.navigate(screen.name) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavScreen.VIDEOS.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavScreen.VIDEOS.name) {
                // Videos Screen stub
            }
            composable(NavScreen.MUSIC.name) {
                // Music Screen stub
            }
            composable(NavScreen.PLAYLISTS.name) {
                PlaylistsScreen(
                    viewModel = playlistViewModel,
                    onPlaylistClick = { playlist ->
                        // navigate to playlist detail
                    }
                )
            }
            composable(NavScreen.SETTINGS.name) {
                // Settings Screen stub
            }
        }
    }
}
