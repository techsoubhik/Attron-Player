package com.altron.player

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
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
import com.altron.player.core.data.AltronDatabase
import com.altron.player.core.data.PlaylistRepository
import com.altron.player.core.data.PlaylistViewModel
import com.altron.player.core.data.PlaylistViewModelFactory
import com.altron.player.ui.AltronTheme
import com.altron.player.ui.components.AltronBottomBar
import com.altron.player.ui.screens.FolderDetailsScreen
import com.altron.player.ui.screens.FoldersScreen
import com.altron.player.ui.screens.HomeScreen
import com.altron.player.ui.screens.PlaylistsScreen
import com.altron.player.ui.screens.VideoPlayerScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AltronTheme {
                // Main app content goes here
            }
        }
    }
}
