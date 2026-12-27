package com.altron.player.core.model

import android.net.Uri
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "video_items")
data class VideoItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val uriString: String,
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
) {
    val uri: Uri
        get() = Uri.parse(uriString)
}
