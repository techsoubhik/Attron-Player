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
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onBackClick: () -> Unit,
    onPipClick: () -> Unit,
    onSubtitleClick: () -> Unit,
    onAudioTrackClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSeekBy: (Long) -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleResize: () -> Unit,
    onRotateClick: () -> Unit,
    onNextClick: () -> Unit,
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
                    onDoubleTap = { offset ->
                        if (!isLocked) {
                            if (offset.x < size.width / 2f) onSeekBy(-10_000L) else onSeekBy(10_000L)
                        }
                    }
                )
            }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    this.player = player
                    useController = false
                    keepScreenOn = true
                }
            },
            update = { view ->
                view.player = player
                view.resizeMode = when (playbackState.resizeMode) {
                    PlayerResizeMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                    PlayerResizeMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                    PlayerResizeMode.ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                    PlayerResizeMode.FIXED_WIDTH -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                    PlayerResizeMode.FIXED_HEIGHT -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_HEIGHT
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
                            detectVerticalDragGestures { _, dragAmount ->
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
                            detectVerticalDragGestures { _, dragAmount ->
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
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(AltronColors.PlayerDockSurface)
                            .clickable { isLocked = false }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = "Unlock screen",
                            tint = AltronColors.PrimaryText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Unlock",
                            color = AltronColors.PrimaryText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 18.dp)
                ) {
                    PlayerTopGlassBar(
                        title = playbackState.currentTitle.ifBlank { "Now Playing" },
                        meta = subtitleMeta,
                        onBackClick = onBackClick,
                        onPipClick = onPipClick,
                        onSubtitleClick = onSubtitleClick,
                        onAudioTrackClick = onAudioTrackClick,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )

                    VerticalGlassMeter(
                        icon = Icons.Rounded.WbSunny,
                        value = brightnessLevel,
                        accentColor = AltronColors.AccentCyan,
                        contentDescription = "Brightness",
                        modifier = Modifier.align(Alignment.CenterStart)
                    )

                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(22.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SeekCircleGlassButton(
                            icon = Icons.Rounded.Replay10,
                            label = "-10s",
                            onClick = { onSeekBy(-10_000L) }
                        )

                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color(0xEBEEF2FF))
                                .border(2.dp, Color.White, CircleShape)
                                .clickable(onClick = onPlayPauseClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (playbackState.isPlaying) {
                                    Icons.Rounded.Pause
                                } else {
                                    Icons.Rounded.PlayArrow
                                },
                                contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                                tint = AltronColors.PrimaryText,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        SeekCircleGlassButton(
                            icon = Icons.Rounded.Forward10,
                            label = "+10s",
                            onClick = { onSeekBy(10_000L) }
                        )
                    }

                    VerticalGlassMeter(
                        icon = Icons.Rounded.VolumeUp,
                        value = volumeLevel,
                        accentColor = Color.White,
                        contentDescription = "Volume",
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )

                    PlayerBottomGlassDock(
                        playbackState = playbackState,
                        onSeekTo = onSeekTo,
                        onLockClick = { isLocked = true },
                        onCycleSpeed = onCycleSpeed,
                        onCycleResize = onCycleResize,
                        onRotateClick = onRotateClick,
                        onNextClick = onNextClick,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayerTopGlassBar(
    title: String,
    meta: String,
    onBackClick: () -> Unit,
    onPipClick: () -> Unit,
    onSubtitleClick: () -> Unit,
    onAudioTrackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(AltronColors.PlayerGlassDark)
            .border(1.dp, AltronColors.PlayerGlassBorder, RoundedCornerShape(28.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SmallWhiteCircleButton(
            icon = Icons.Rounded.ArrowBackIosNew,
            contentDescription = "Back",
            onClick = onBackClick
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    color = Color(0xCCFFFFFF),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))
        SmallWhiteCircleButton(Icons.Rounded.PictureInPictureAlt, "Picture in Picture", onPipClick)
        Spacer(modifier = Modifier.width(6.dp))
        SmallWhiteCircleButton(Icons.Rounded.ClosedCaption, "Subtitles", onSubtitleClick)
        Spacer(modifier = Modifier.width(6.dp))
        SmallWhiteCircleButton(Icons.Rounded.GraphicEq, "Audio tracks", onAudioTrackClick)
    }
}

@Composable
private fun SmallWhiteCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(Color(0xEBFFFFFF))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = AltronColors.PrimaryText,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SeekCircleGlassButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(AltronColors.PlayerGlassDark)
            .border(1.dp, AltronColors.PlayerGlassBorder, CircleShape)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun VerticalGlassMeter(
    icon: ImageVector,
    value: Float,
    accentColor: Color,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(34.dp)
            .height(210.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(AltronColors.PlayerGlassDark)
            .border(1.dp, AltronColors.PlayerGlassBorder, RoundedCornerShape(17.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .width(6.dp)
                .weight(1f)
                .clip(CircleShape)
                .background(Color(0x44FFFFFF)),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(value.coerceIn(0.05f, 1f))
                    .clip(CircleShape)
                    .background(accentColor)
            )
        }
    }
}

@Composable
private fun PlayerBottomGlassDock(
    playbackState: PlaybackState,
    onSeekTo: (Long) -> Unit,
    onLockClick: () -> Unit,
    onCycleSpeed: () -> Unit,
    onCycleResize: () -> Unit,
    onRotateClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val duration = playbackState.durationMs.coerceAtLeast(1L)
    var sliderDragPos by remember { mutableFloatStateOf(-1f) }
    val currentRatio = if (sliderDragPos >= 0f) {
        sliderDragPos
    } else {
        (playbackState.currentPositionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    }
    val remainingMs = (playbackState.durationMs - playbackState.currentPositionMs).coerceAtLeast(0L)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AltronColors.PlayerDockSurface)
            .border(1.dp, Color.White, RoundedCornerShape(24.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Slider(
            value = currentRatio,
            onValueChange = { sliderDragPos = it },
            onValueChangeFinished = {
                if (sliderDragPos >= 0f) {
                    onSeekTo((sliderDragPos * duration).toLong())
                    sliderDragPos = -1f
                }
            },
            colors = SliderDefaults.colors(
                thumbColor = AltronColors.AccentIndigo,
                activeTrackColor = AltronColors.AccentIndigo,
                inactiveTrackColor = Color(0xFFD2D6E8)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatDuration(playbackState.currentPositionMs),
                color = AltronColors.PrimaryText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${formatDuration(playbackState.durationMs)}   -${formatDuration(remainingMs)}",
                color = AltronColors.SecondaryText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockActionItem(Icons.Rounded.Lock, "Lock", onLockClick)
            DockTextActionItem(
                topText = String.format(Locale.US, "%.1fx", playbackState.playbackSpeed),
                label = "Speed",
                onClick = onCycleSpeed
            )
            DockActionItem(Icons.Rounded.AspectRatio, "Resize", onCycleResize)
            DockActionItem(Icons.Rounded.ScreenRotation, "Rotate", onRotateClick)
            DockActionItem(Icons.Rounded.SkipNext, "Next", onNextClick)
        }
    }
}

@Composable
private fun DockActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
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
    onClick: () -> Unit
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
