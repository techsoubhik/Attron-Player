package com.altron.player.core.model

import android.net.Uri
import androidx.media3.common.Player

/**
 * Represents a local video file indexed from Android MediaStore.
 */
data class VideoItem(
    val id: Long,
    val uri: Uri,
    val title: String,
    val displayName: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val width: Int,
    val height: Int,
    val mimeType: String,
    val folderId: String,
    val folderName: String,
    val dateAddedSeconds: Long,
    val dateModifiedSeconds: Long,
    val lastPositionMs: Long = 0L
)

/**
 * Represents a directory bucket containing one or more local videos.
 */
data class VideoFolder(
    val id: String,
    val name: String,
    val videoCount: Int,
    val totalSizeBytes: Long,
    val latestVideoUri: Uri?
)

/**
 * Represents a selectable audio or subtitle track inside the current media item.
 */
data class MediaTrackInfo(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String?,
    val isSelected: Boolean
)

/**
 * Supported video surface scaling modes.
 */
enum class PlayerResizeMode {
    FIT,
    FILL,
    ZOOM,
    FIXED_WIDTH,
    FIXED_HEIGHT
}

/**
 * Reactive snapshot of the Media3 player state exposed to the UI layer.
 */
data class PlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isEnded: Boolean = false,
    val currentMediaId: String? = null,
    val currentTitle: String = "",
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedPositionMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val isShuffleEnabled: Boolean = false,
    val resizeMode: PlayerResizeMode = PlayerResizeMode.FIT,
    val audioTracks: List<MediaTrackInfo> = emptyList(),
    val subtitleTracks: List<MediaTrackInfo> = emptyList(),
    val errorMessage: String? = null
)
