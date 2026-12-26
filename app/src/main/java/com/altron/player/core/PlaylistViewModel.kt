package com.altron.player.core.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
//   'PlaylistRepository',
//   'AltronDatabase',
//   'Playlist' (and any Flow collector utilities).

// Below is a clean, fixed template. Ensure the imported classes match your exact package.

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlaylistViewModel(
    application: Application,
    private val playlistRepository: PlaylistRepository
) : AndroidViewModel(application) {

    val allPlaylists: StateFlow<List<Playlist>> = playlistRepository.allPlaylists
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun createPlaylist(name: String, description: String = "") {
        viewModelScope.launch {
            playlistRepository.createPlaylist(name, description)
        }
    }

    fun deletePlaylist(playlist: Playlist) {
        viewModelScope.launch {
            playlistRepository.deletePlaylist(playlist)
        }
    }

    fun removeMediaFromPlaylist(playlistId: Long, mediaUri: String) {
        viewModelScope.launch {
            playlistRepository.removeMediaFromPlaylist(playlistId, mediaUri)
        }
    }
}
