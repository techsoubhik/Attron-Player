package com.altron.player.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.VideoFrameDecoder
import coil.request.ImageRequest
import coil.request.videoFrameMillis
import com.altron.player.core.model.VideoItem
import com.altron.player.ui.theme.AltronColors
import com.altron.player.ui.theme.lightGlassSurface
import java.util.Locale

@Composable
fun HomeScreen(
    continueWatching: List<VideoItem>,
    allVideos: List<VideoItem>,
    onVideoClick: (VideoItem) -> Unit,
    onVideoMoreClick: (VideoItem) -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSeeAllContinueClick: () -> Unit = {},
    onSeeAllVideosClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val videoImageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components { add(VideoFrameDecoder.Factory()) }
            .build()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AltronColors.ScreenBackgroundBrush),
        contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HomeTopGlassBar(
                onSearchClick = onSearchClick,
                onSettingsClick = onSettingsClick
            )
        }

        if (continueWatching.isNotEmpty()) {
            item {
                SectionHeaderRow(
                    title = "Continue Watching",
                    countLabel = null,
                    actionLabel = "See All >",
                    onActionClick = onSeeAllContinueClick
                )
            }

            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(continueWatching, key = { "cw_${it.id}" }) { video ->
                        ContinueWatchingCard(
                            video = video,
                            imageLoader = videoImageLoader,
                            onClick = { onVideoClick(video) }
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeaderRow(
                title = "All Videos",
                countLabel = "${allVideos.size} items",
                actionLabel = "See All >",
                onActionClick = onSeeAllVideosClick
            )
        }

        items(allVideos, key = { it.id }) { video ->
            VideoListCard(
                video = video,
                imageLoader = videoImageLoader,
                onClick = { onVideoClick(video) },
                onMoreClick = { onVideoMoreClick(video) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}

@Composable
private fun HomeTopGlassBar(
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .lightGlassSurface(
                shape = RoundedCornerShape(28.dp),
                backgroundColor = Color(0xF2FFFFFF),
                elevation = 8.dp
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.linearGradient(
                        listOf(AltronColors.AccentCyan, AltronColors.AccentIndigo)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Altron Player Logo",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = "Altron Player",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f)
        )

        CircleGlassIconButton(
            icon = Icons.Rounded.Search,
            contentDescription = "Search videos",
            onClick = onSearchClick
        )

        Spacer(modifier = Modifier.width(8.dp))

        CircleGlassIconButton(
            icon = Icons.Rounded.Settings,
            contentDescription = "Settings",
            onClick = onSettingsClick
        )
    }
}

@Composable
private fun CircleGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(36.dp)
            .lightGlassSurface(
                shape = CircleShape,
                backgroundColor = Color(0xFFF6F7FE),
                elevation = 2.dp
            )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = AltronColors.PrimaryText,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    countLabel: String?,
    actionLabel: String,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )
        if (countLabel != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = countLabel,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = actionLabel,
            color = AltronColors.AccentIndigo,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable(onClick = onActionClick)
        )
    }
}

@Composable
private fun ContinueWatchingCard(
    video: VideoItem,
    imageLoader: ImageLoader,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val progress = if (video.durationMs > 0L) {
        (video.lastPositionMs.toFloat() / video.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val remainingMs = (video.durationMs - video.lastPositionMs).coerceAtLeast(0L)
    val resolutionTag = formatResolutionTag(video.width, video.height)

    Column(
        modifier = Modifier
            .width(172.dp)
            .lightGlassSurface(shape = RoundedCornerShape(18.dp), elevation = 6.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                .background(Color(0xFF1F2B4D)),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(video.uri)
                    .videoFrameMillis(1000L)
                    .crossfade(true)
                    .build(),
                imageLoader = imageLoader,
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xE6FFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Resume playback",
                    tint = AltronColors.PrimaryText,
                    modifier = Modifier.size(24.dp)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color(0x55FFFFFF))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceAtLeast(0.08f))
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(AltronColors.AccentIndigo, AltronColors.AccentCyan)
                            )
                        )
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatDuration(remainingMs)} left",
                    style = MaterialTheme.typography.labelSmall,
                    color = AltronColors.SecondaryText,
                    modifier = Modifier.weight(1f)
                )
                ResolutionPill(tag = resolutionTag)
            }
        }
    }
}

@Composable
private fun VideoListCard(
    video: VideoItem,
    imageLoader: ImageLoader,
    onClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extension = video.displayName.substringAfterLast('.', "MP4").uppercase(Locale.US)
    val metaLine = "${formatResolutionTag(video.width, video.height)}  •  ${formatFileSize(video.sizeBytes)}  •  $extension"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .lightGlassSurface(shape = RoundedCornerShape(18.dp), elevation = 5.dp)
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 104.dp, height = 62.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E293B))
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(video.uri)
                    .videoFrameMillis(1000L)
                    .crossfade(true)
                    .build(),
                imageLoader = imageLoader,
                contentDescription = video.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(5.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xB30F172A))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = formatDuration(video.durationMs),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = metaLine,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        IconButton(onClick = onMoreClick) {
            Icon(
                imageVector = Icons.Rounded.MoreHoriz,
                contentDescription = "More options",
                tint = AltronColors.SecondaryText
            )
        }
    }
}

@Composable
private fun ResolutionPill(tag: String) {
    val is4k = tag.startsWith("4K")
    val bgColor = if (is4k) AltronColors.BadgeCyanBg else AltronColors.BadgePurpleBg
    val textColor = if (is4k) AltronColors.BadgeCyanText else AltronColors.BadgePurpleText

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = tag,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

internal fun formatResolutionTag(width: Int, height: Int): String {
    val maxDim = maxOf(width, height)
    return when {
        maxDim >= 3840 -> "4K"
        maxDim >= 2560 -> "2K"
        maxDim >= 1920 -> "1080p"
        maxDim >= 1280 -> "720p"
        maxDim > 0 -> "${minOf(width, height)}p"
        else -> "HD"
    }
}

internal fun formatDuration(durationMs: Long): String {
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

internal fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val gb = bytes / (1024.0 * 1024.0 * 1024.0)
    return if (gb >= 1.0) {
        String.format(Locale.US, "%.1f GB", gb)
    } else {
        val mb = bytes / (1024.0 * 1024.0)
        String.format(Locale.US, "%.0f MB", mb)
    }
}
