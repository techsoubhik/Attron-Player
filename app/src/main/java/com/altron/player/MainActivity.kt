package com.altron.player

import android.Manifest
import android.app.PictureInPictureParams
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.altron.player.core.data.MediaRepository
import com.altron.player.core.model.VideoFolder
import com.altron.player.core.model.VideoItem
import com.altron.player.core.player.AltronPlayerEngine
import com.altron.player.ui.components.AltronBottomBar
import com.altron.player.ui.components.AltronTab
import com.altron.player.ui.screens.FoldersScreen
import com.altron.player.ui.screens.HomeScreen
import com.altron.player.ui.screens.VideoPlayerScreen
import com.altron.player.ui.screens.formatResolutionTag
import com.altron.player.ui.theme.AltronColors
import com.altron.player.ui.theme.AltronTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var playerEngine: AltronPlayerEngine
    private lateinit var mediaRepository: MediaRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        playerEngine = AltronPlayerEngine(this)
        mediaRepository = MediaRepository(this)

        setContent {
            AltronTheme {
                AltronAppRoot(
                    activity = this,
                    playerEngine = playerEngine,
                    mediaRepository = mediaRepository
                )
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isInPictureInPictureMode) {
            playerEngine.pause()
        }
    }

    override fun onDestroy() {
        playerEngine.release()
        super.onDestroy()
    }
}

@Composable
private fun AltronAppRoot(
    activity: ComponentActivity,
    playerEngine: AltronPlayerEngine,
    mediaRepository: MediaRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    val requiredPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_VIDEO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, requiredPermission) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    var allVideos by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var folders by remember { mutableStateOf<List<VideoFolder>>(emptyList()) }
    var activeFolder by remember { mutableStateOf<VideoFolder?>(null) }
    var selectedTab by remember { mutableStateOf(AltronTab.VIDEOS) }
    var activeVideo by remember { mutableStateOf<VideoItem?>(null) }

    var showSearchDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showAudioDialog by remember { mutableStateOf(false) }
    var showSubtitleDialog by remember { mutableStateOf(false) }

    var brightnessLevel by remember { mutableFloatStateOf(0.6f) }
    var volumeLevel by remember {
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        mutableFloatStateOf(curVol.toFloat() / maxVol.toFloat())
    }

    val playbackState by playerEngine.playbackState.collectAsState()

    // Load videos and folders once permission is granted
    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            allVideos = mediaRepository.getAllVideos()
            folders = mediaRepository.getVideoFolders()
        } else {
            permissionLauncher.launch(requiredPermission)
        }
    }

    // Periodically update seekbar position while player screen is open
    LaunchedEffect(activeVideo, playbackState.isPlaying) {
        while (activeVideo != null) {
            playerEngine.refreshPosition()
            delay(500L)
        }
    }

    // Restore portrait orientation when leaving player
    DisposableEffect(activeVideo) {
        onDispose {
            if (activeVideo == null) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    val displayedVideos = remember(allVideos, activeFolder, searchQuery) {
        allVideos.filter { video ->
            val matchesFolder = activeFolder == null || video.folderId == activeFolder?.id
            val matchesQuery = searchQuery.isBlank() ||
                video.title.contains(searchQuery, ignoreCase = true) ||
                video.displayName.contains(searchQuery, ignoreCase = true)
            matchesFolder && matchesQuery
        }
    }

    val openVideo: (VideoItem) -> Unit = { clicked ->
        val playlist = displayedVideos.ifEmpty { allVideos }
        val index = playlist.indexOfFirst { it.id == clicked.id }.coerceAtLeast(0)
        activeVideo = clicked
        playerEngine.setPlaylist(playlist, startIndex = index, startPositionMs = clicked.lastPositionMs)
    }

    if (!hasPermission) {
        PermissionGateScreen(
            onGrantClick = { permissionLauncher.launch(requiredPermission) }
        )
        return
    }

    if (activeVideo != null) {
        BackHandler {
            playerEngine.pause()
            activeVideo = null
            activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }

        val currentVideo = activeVideo!!
        val meta = "${formatResolutionTag(currentVideo.width, currentVideo.height)}  •  ${currentVideo.folderName}"

        VideoPlayerScreen(
            player = playerEngine.player,
            playbackState = playbackState,
            subtitleMeta = meta,
            brightnessLevel = brightnessLevel,
            volumeLevel = volumeLevel,
            onBrightnessChange = { level ->
                brightnessLevel = level
                val params = activity.window.attributes
                params.screenBrightness = level
                activity.window.attributes = params
            },
            onVolumeChange = { level ->
                volumeLevel = level
                val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (level * maxVol).toInt(), 0)
            },
            onBackClick = {
                playerEngine.pause()
                activeVideo = null
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            },
            onPipClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val params = PictureInPictureParams.Builder()
                        .setAspectRatio(Rational(16, 9))
                        .build()
                    activity.enterPictureInPictureMode(params)
                }
            },
            onSubtitleClick = { showSubtitleDialog = true },
            onAudioTrackClick = { showAudioDialog = true },
            onPlayPauseClick = { playerEngine.togglePlayPause() },
            onSeekTo = { playerEngine.seekTo(it) },
            onSeekBy = { playerEngine.seekBy(it) },
            onCycleSpeed = { playerEngine.cyclePlaybackSpeed() },
            onCycleResize = { playerEngine.cycleResizeMode() },
            onRotateClick = {
                val isLandscape = activity.requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                activity.requestedOrientation = if (isLandscape) {
                    ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                }
            },
            onNextClick = { playerEngine.skipToNext() }
        )

        if (showAudioDialog) {
            AlertDialog(
                onDismissRequest = { showAudioDialog = false },
                title = { Text("Audio Tracks") },
                text = {
                    if (playbackState.audioTracks.isEmpty()) {
                        Text("No alternate audio tracks found.")
                    } else {
                        Column {
                            playbackState.audioTracks.forEach { track ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            playerEngine.selectAudioTrack(track.groupIndex, track.trackIndex)
                                            showAudioDialog = false
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = track.isSelected, onClick = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(track.label)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAudioDialog = false }) { Text("Close") }
                }
            )
        }

        if (showSubtitleDialog) {
            AlertDialog(
                onDismissRequest = { showSubtitleDialog = false },
                title = { Text("Subtitles") },
                text = {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playerEngine.disableSubtitles()
                                    showSubtitleDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = playbackState.subtitleTracks.none { it.isSelected },
                                onClick = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Off")
                        }
                        playbackState.subtitleTracks.forEach { track ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        playerEngine.selectSubtitleTrack(track.groupIndex, track.trackIndex)
                                        showSubtitleDialog = false
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = track.isSelected, onClick = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(track.label)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSubtitleDialog = false }) { Text("Close") }
                }
            )
        }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (selectedTab) {
            AltronTab.VIDEOS -> {
                HomeScreen(
                    continueWatching = allVideos.take(5),
                    allVideos = displayedVideos,
                    onVideoClick = openVideo,
                    onVideoMoreClick = { openVideo(it) },
                    onSearchClick = { showSearchDialog = true },
                    onSettingsClick = { selectedTab = AltronTab.SETTINGS },
                    onSeeAllVideosClick = {
                        activeFolder = null
                        searchQuery = ""
                    }
                )
            }

            AltronTab.FOLDERS, AltronTab.PLAYLISTS -> {
                FoldersScreen(
                    folders = folders,
                    onFolderClick = { folder ->
                        activeFolder = folder
                        selectedTab = AltronTab.VIDEOS
                    },
                    onSearchClick = { showSearchDialog = true },
                    onCreatePlaylistClick = {
                        scope.launch {
                            allVideos = mediaRepository.getAllVideos()
                            folders = mediaRepository.getVideoFolders()
                        }
                    }
                )
            }

            AltronTab.SETTINGS -> {
                SettingsPlaceholderScreen(
                    videoCount = allVideos.size,
                    folderCount = folders.size,
                    onRefreshClick = {
                        scope.launch {
                            allVideos = mediaRepository.getAllVideos()
                            folders = mediaRepository.getVideoFolders()
                        }
                    }
                )
            }
        }

        AltronBottomBar(
            selectedTab = selectedTab,
            onTabSelected = { tab ->
                if (tab == AltronTab.VIDEOS) activeFolder = null
                selectedTab = tab
            },
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showSearchDialog) {
        AlertDialog(
            onDismissRequest = { showSearchDialog = false },
            title = { Text("Search Videos") },
            text = {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Type video title...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = { showSearchDialog = false }) { Text("Done") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        searchQuery = ""
                        showSearchDialog = false
                    }
                ) { Text("Clear") }
            }
        )
    }
}

@Composable
private fun PermissionGateScreen(onGrantClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AltronColors.ScreenBackgroundBrush)
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Altron Player",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "Allow video access so Altron Player can scan and play your local movies and folders.",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = onGrantClick,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AltronColors.AccentIndigo)
            ) {
                Text("Grant Video Permission", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun SettingsPlaceholderScreen(
    videoCount: Int,
    folderCount: Int,
    onRefreshClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AltronColors.ScreenBackgroundBrush)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Settings", style = MaterialTheme.typography.headlineMedium)
        Text(
            text = "Library: $videoCount videos across $folderCount folders",
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = "Engine: AndroidX Media3 ExoPlayer (Hardware + Decoder Fallback)",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onRefreshClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AltronColors.AccentIndigo)
        ) {
            Text("Rescan Local Videos")
        }
    }
}
