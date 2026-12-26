package com.altron.player.core.data

import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.altron.player.core.model.VideoFolder
import com.altron.player.core.model.VideoItem
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Sort options for querying local video files.
 */
enum class VideoSortOrder(val sqlOrder: String) {
    DATE_DESC("${MediaStore.Video.Media.DATE_MODIFIED} DESC"),
    DATE_ASC("${MediaStore.Video.Media.DATE_MODIFIED} ASC"),
    NAME_ASC("${MediaStore.Video.Media.DISPLAY_NAME} COLLATE NOCASE ASC"),
    NAME_DESC("${MediaStore.Video.Media.DISPLAY_NAME} COLLATE NOCASE DESC"),
    DURATION_DESC("${MediaStore.Video.Media.DURATION} DESC"),
    SIZE_DESC("${MediaStore.Video.Media.SIZE} DESC")
}

/**
 * Repository for scanning and observing local videos and folders via Android MediaStore.
 */
class MediaRepository(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val contentResolver: ContentResolver = context.applicationContext.contentResolver

    private val videoCollectionUri: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
    } else {
        MediaStore.Video.Media.EXTERNAL_CONTENT_URI
    }

    private val projection = arrayOf(
        MediaStore.Video.Media._ID,
        MediaStore.Video.Media.TITLE,
        MediaStore.Video.Media.DISPLAY_NAME,
        MediaStore.Video.Media.DURATION,
        MediaStore.Video.Media.SIZE,
        MediaStore.Video.Media.WIDTH,
        MediaStore.Video.Media.HEIGHT,
        MediaStore.Video.Media.MIME_TYPE,
        MediaStore.Video.Media.BUCKET_ID,
        MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
        MediaStore.Video.Media.DATE_ADDED,
        MediaStore.Video.Media.DATE_MODIFIED
    )

    suspend fun getAllVideos(
        sortOrder: VideoSortOrder = VideoSortOrder.DATE_DESC
    ): List<VideoItem> = withContext(ioDispatcher) {
        queryVideos(
            selection = "${MediaStore.Video.Media.DURATION} > 0",
            selectionArgs = null,
            sortOrder = sortOrder
        )
    }

    suspend fun getVideosByFolder(
        folderId: String,
        sortOrder: VideoSortOrder = VideoSortOrder.DATE_DESC
    ): List<VideoItem> = withContext(ioDispatcher) {
        queryVideos(
            selection = "${MediaStore.Video.Media.BUCKET_ID} = ? AND ${MediaStore.Video.Media.DURATION} > 0",
            selectionArgs = arrayOf(folderId),
            sortOrder = sortOrder
        )
    }

    suspend fun searchVideos(
        query: String,
        sortOrder: VideoSortOrder = VideoSortOrder.NAME_ASC
    ): List<VideoItem> = withContext(ioDispatcher) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return@withContext getAllVideos(sortOrder)

        val pattern = "%$trimmed%"
        queryVideos(
            selection = "(${MediaStore.Video.Media.DISPLAY_NAME} LIKE ? OR ${MediaStore.Video.Media.TITLE} LIKE ?) " +
                "AND ${MediaStore.Video.Media.DURATION} > 0",
            selectionArgs = arrayOf(pattern, pattern),
            sortOrder = sortOrder
        )
    }

    suspend fun getVideoFolders(): List<VideoFolder> = withContext(ioDispatcher) {
        val videos = getAllVideos(VideoSortOrder.DATE_DESC)
        videos
            .groupBy { it.folderId }
            .map { (bucketId, items) ->
                val latest = items.firstOrNull()
                VideoFolder(
                    id = bucketId,
                    name = latest?.folderName ?: "Internal Storage",
                    videoCount = items.size,
                    totalSizeBytes = items.sumOf { it.sizeBytes },
                    latestVideoUri = latest?.uri
                )
            }
            .sortedBy { it.name.lowercase() }
    }

    fun observeVideos(
        sortOrder: VideoSortOrder = VideoSortOrder.DATE_DESC
    ): Flow<List<VideoItem>> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                launch(ioDispatcher) {
                    trySend(getAllVideos(sortOrder))
                }
            }
        }

        contentResolver.registerContentObserver(videoCollectionUri, true, observer)
        trySend(getAllVideos(sortOrder))

        awaitClose {
            contentResolver.unregisterContentObserver(observer)
        }
    }.flowOn(ioDispatcher)

    private fun queryVideos(
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: VideoSortOrder
    ): List<VideoItem> {
        val results = mutableListOf<VideoItem>()

        contentResolver.query(
            videoCollectionUri,
            projection,
            selection,
            selectionArgs,
            sortOrder.sqlOrder
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
            val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
            val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
            val bucketIdCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_ID)
            val bucketNameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
            val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
            val dateModifiedCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_MODIFIED)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    id
                )
                val displayName = cursor.getString(nameCol).orEmpty()
                val title = cursor.getString(titleCol)?.takeIf { it.isNotBlank() }
                    ?: displayName.substringBeforeLast('.')

                results += VideoItem(
                    id = id,
                    uri = contentUri,
                    title = title,
                    displayName = displayName,
                    durationMs = cursor.getLong(durationCol),
                    sizeBytes = cursor.getLong(sizeCol),
                    width = cursor.getInt(widthCol),
                    height = cursor.getInt(heightCol),
                    mimeType = cursor.getString(mimeCol) ?: "video/*",
                    folderId = cursor.getString(bucketIdCol) ?: "root",
                    folderName = cursor.getString(bucketNameCol) ?: "Internal Storage",
                    dateAddedSeconds = cursor.getLong(dateAddedCol),
                    dateModifiedSeconds = cursor.getLong(dateModifiedCol)
                )
            }
        }

        return results
    }
}
