package com.altron.player.core.data

import kotlinx.coroutines.flow.Flow

class PlaylistRepository(private val playlistDao: PlaylistDao) {

    suspend fun createPlaylist(name: String): Long {
        val entity = PlaylistEntity(name = name)
        return playlistDao.createPlaylist(entity)
    }

    suspend fun deletePlaylist(playlist: PlaylistEntity) {
        playlistDao.deletePlaylist(playlist)
    }

    fun getAllPlaylists(): Flow<List<PlaylistEntity>> {
        return playlistDao.getAllPlaylists()
    }

    suspend fun addMediaToPlaylist(playlistId: Long, mediaUri: String) {
        val crossRef = PlaylistCrossRef(playlistId = playlistId, mediaUri = mediaUri)
        playlistDao.addMediaToPlaylist(crossRef)
    }

    suspend fun removeMediaFromPlaylist(playlistId: Long, mediaUri: String) {
        playlistDao.removeMediaFromPlaylist(playlistId, mediaUri)
    }

    fun getMediaUrisForPlaylist(playlistId: Long): Flow<List<String>> {
        return playlistDao.getMediaUrisForPlaylist(playlistId)
    }
}
