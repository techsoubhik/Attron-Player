package com.altron.player.ui.screens

import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.altron.player.core.model.PlaybackState
import com.altron.player.core.model.PlayerResizeMode
import com.altron.player.ui.theme.AltronColors
import java.util.Locale

@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(
    player: Player,
    playbackState: PlaybackState,
    subtitleMeta: String,
    brightnessLevel: Float,
    volumeLevel: Float,
    onBrightnessChange: (Float) -&gt; Unit,
    onVolumeChange: (Float) -&gt; Unit,
    onBackClick: () -&gt; Unit,
    onPipClick: () -&gt; Unit,
    onSubtitleClick: () -&gt; Unit,
    onAudioTrackClick: () -&gt; Unit,
    onPlayPauseClick: () -&gt; Unit,
    onSeekTo: (Long) -&gt; Unit,
    onSeekBy: (Long) -&gt; Unit,
    onCycleSpeed: () -&gt; Unit,
    onCycleResize: () -&gt; Unit,
    onRotateClick: () -&gt; Unit,
    onNextClick: () -&gt; Unit,
    modifier: Modifier = Modifier
) {
    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(isLocked) {
                detectTapGestures(
                    onTap = { controlsVisible = !controlsVisible },
                    onDoubleTap = { offset -&gt;
                        if (!isLocked) {
                            if (offset.x &lt; size.width / 2f) onSeekBy(-10_000L) else onSeekBy(10_000L)
                        }
                    }
                )
            }
    ) {
        AndroidView(
            factory = { ctx -&gt;
                PlayerView(ctx).apply {
                    this.player = player
                    useController = false
                    keepScreenOn = true
                }
            },
            update = { view -&gt;
                view.player = player
                view.resizeMode = when (playbackState.resizeMode) {
                    PlayerResizeMode.FIT -&gt; AspectRatioFrameLayout.RESIZE_MODE_FIT
                    PlayerResizeMode.FILL -&gt; AspectRatioFrameLayout.RESIZE_MODE_FILL
                    PlayerResizeMode.ZOOM -&gt; AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    PlayerResizeMode.FIXED_WIDTH -&gt; AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                    PlayerResizeMode.FIXED_HEIGHT -&gt; AspectRatioFrameLayout.RESIZE_MODE_FIXED_HEIGHT
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (!isLocked) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pointerInput(brightnessLevel) {
                            detectVerticalDragGestures { _, dragAmount -&gt;
                                val delta = -dragAmount / size.height.toFloat()
                                onBrightnessChange((brightnessLevel + delta).coerceIn(0.05f, 1f))
                            }
                        }
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .pointerInput(volumeLevel) {
                            detectVerticalDragGestures { _, dragAmount -&gt;
                                val delta = -dragAmount / size.height.toFloat()
                                onVolumeChange((volumeLevel + delta).coerceIn(0f, 1f))
                            }
                        }
                )
            }
        }

        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            if (isLocked) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f))
                            .clickable { isLocked = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Unlock",
                            tint = AltronColors.PrimaryText,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.5f))
                                        .clickable(onClick = onBackClick),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowBackIosNew,
                                        contentDescription = "Back",
                                        tint = AltronColors.PrimaryText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = playbackState.videoTitle ?: "",
                                    color = AltronColors.PrimaryText,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, false)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TopActionIcon(
                                    icon = Icons.Rounded.PictureInPictureAlt,
                                    label = "PiP",
                                    onClick = onPipClick
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                TopActionIcon(
                                    icon = Icons.Rounded.ClosedCaption,
                                    label = "Subtitles",
                                    onClick = onSubtitleClick
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                TopActionIcon(
                                    icon = Icons.Rounded.GraphicEq,
                                    label = "Audio Track",
                                    onClick = onAudioTrackClick
                                )
                            }
                        }

                        // Center Controls (Play/Pause, Seek)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CenterActionIcon(
                                icon = Icons.Rounded.Replay10,
                                label = "Rewind 10s",
                                onClick = { onSeekBy(-10_000L) }
                            )
                            Spacer(modifier = Modifier.width(48.dp))
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.5f))
                                    .clickable(onClick = onPlayPauseClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                    tint = AltronColors.PrimaryText,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(48.dp))
                            CenterActionIcon(
                                icon = Icons.Rounded.Forward10,
                                label = "Forward 10s",
                                onClick = { onSeekBy(10_000L) }
                            )
                        }

                        // Bottom Bar
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            // Time Slider &amp; Timestamps
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatDuration(playbackState.currentPosition),
                                    color = AltronColors.PrimaryText,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Slider(
                                    value = playbackState.currentPosition.toFloat(),
                                    onValueChange = { onSeekTo(it.toLong()) },
                                    valueRange = 0f..(playbackState.duration.coerceAtLeast(1L).toFloat()),
                                    colors = SliderDefaults.colors(
                                        thumbColor = AltronColors.PrimaryText,
                                        activeTrackColor = AltronColors.PrimaryText,
                                        inactiveTrackColor = AltronColors.PrimaryText.copy(alpha = 0.3f)
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = formatDuration(playbackState.duration),
                                    color = AltronColors.PrimaryText,
                                    fontSize = 12.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Bottom Actions Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DockActionItem(
                                    icon = Icons.Rounded.LockOpen,
                                    label = "Lock",
                                    onClick = { isLocked = true }
                                )
                                DockTextActionItem(
                                    topText = String.format(Locale.US, "%.1fx", playbackState.playbackSpeed),
                                    label = "Speed",
                                    onClick = onCycleSpeed
                                )
                                DockActionItem(
                                    icon = Icons.Rounded.AspectRatio,
                                    label = "Resize",
                                    onClick = onCycleResize
                                )
                                DockActionItem(
                                    icon = Icons.Rounded.ScreenRotation,
                                    label = "Rotate",
                                    onClick = onRotateClick
                                )
                                DockActionItem(
                                    icon = Icons.Rounded.SkipNext,
                                    label = "Next",
                                    onClick = onNextClick
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopActionIcon(
    icon: ImageVector,
    label: String,
    onClick: () -&gt; Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = AltronColors.PrimaryText,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun CenterActionIcon(
    icon: ImageVector,
    label: String,
    onClick: () -&gt; Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = AltronColors.PrimaryText,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun DockActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -&gt; Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = AltronColors.PrimaryText,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = AltronColors.PrimaryText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun DockTextActionItem(
    topText: String,
    label: String,
    onClick: () -&gt; Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = topText,
            color = AltronColors.PrimaryText,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = AltronColors.PrimaryText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours &gt; 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}

