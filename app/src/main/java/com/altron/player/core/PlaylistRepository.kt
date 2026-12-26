package com.altron.player.core.data

import kotlinx.coroutines.flow.Flow

class PlaylistRepository(private val playlistDao: PlaylistDao) {

    val allPlaylists: Flow<List<Playlist>> = playlistDao.getAllPlaylists()

    suspend fun createPlaylist(name: String, description: String = ""): Long {
        val playlist = Playlist(
            name = name,
            description = description
        )
        return playlistDao.insertPlaylist(playlist)
    }

    suspend fun deletePlaylist(playlist: Playlist) {
        playlistDao.deletePlaylist(playlist)
    }

    fun getItemsForPlaylist(playlistId: Long): Flow<List<PlaylistItem>> {
        return playlistDao.getItemsForPlaylist(playlistId)
    }

    suspend fun addMediaToPlaylist(playlistId: Long, mediaUri: String, title: String = "") {
        val item = PlaylistItem(
            playlistId = playlistId,
            mediaUri = mediaUri,
            title = title
        )
        playlistDao.insertPlaylistItem(item)
    }

    suspend fun removeMediaFromPlaylist(playlistId: Long, mediaUri: String) {
        playlistDao.removeItemFromPlaylist(playlistId, mediaUri)
    }
}
