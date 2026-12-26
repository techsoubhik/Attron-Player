package com.altron.player.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

enum class NavScreen(val title: String) {
    VIDEOS("Videos"),
    MUSIC("Music"),
    PLAYLISTS("Playlists"),
    SETTINGS("Settings")
}

@Composable
fun AltronBottomBar(
    currentScreen: NavScreen,
    onScreenSelected: (NavScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Videos") },
            label = { Text("Videos") },
            selected = currentScreen == NavScreen.VIDEOS,
            onClick = { onScreenSelected(NavScreen.VIDEOS) }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.MusicNote, contentDescription = "Music") },
            label = { Text("Music") },
            selected = currentScreen == NavScreen.MUSIC,
            onClick = { onScreenSelected(NavScreen.MUSIC) }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.List, contentDescription = "Playlists") },
            label = { Text("Playlists") },
            selected = currentScreen == NavScreen.PLAYLISTS,
            onClick = { onScreenSelected(NavScreen.PLAYLISTS) }
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Settings") },
            selected = currentScreen == NavScreen.SETTINGS,
            onClick = { onScreenSelected(NavScreen.SETTINGS) }
        )
    }
}
