package com.altron.player.core.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import com.altron.player.core.model.MediaTrackInfo
import com.altron.player.core.model.PlaybackState
import com.altron.player.core.model.PlayerResizeMode
import com.altron.player.core.model.VideoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale

@OptIn(UnstableApi::class)
class AltronPlayerEngine(context: Context) {

    private val appContext = context.applicationContext
    private val trackSelector = DefaultTrackSelector(appContext)

    val player: ExoPlayer = buildExoPlayer(appContext, trackSelector)

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _playbackState.update { it.copy(isPlaying = isPlaying, errorMessage = null) }
        }

        override fun onPlaybackStateChanged(state: Int) {
            _playbackState.update { current ->
                current.copy(
                    isBuffering = state == Player.STATE_BUFFERING,
                    isEnded = state == Player.STATE_ENDED,
                    durationMs = player.duration.coerceAtLeast(0L),
                    currentPositionMs = player.currentPosition.coerceAtLeast(0L),
                    bufferedPositionMs = player.bufferedPosition.coerceAtLeast(0L)
                )
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            _playbackState.update { current ->
                current.copy(
                    currentMediaId = mediaItem?.mediaId,
                    currentTitle = mediaItem?.mediaMetadata?.title?.toString().orEmpty(),
                    durationMs = player.duration.coerceAtLeast(0L),
                    currentPositionMs = player.currentPosition.coerceAtLeast(0L),
                    errorMessage = null
                )
            }
        }

        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
            _playbackState.update { it.copy(playbackSpeed = playbackParameters.speed) }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {
            _playbackState.update { it.copy(repeatMode = repeatMode) }
        }

        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
            _playbackState.update { it.copy(isShuffleEnabled = shuffleModeEnabled) }
        }

        override fun onTracksChanged(tracks: Tracks) {
            _playbackState.update { current ->
                current.copy(
                    audioTracks = extractTracks(tracks, C.TRACK_TYPE_AUDIO),
                    subtitleTracks = extractTracks(tracks, C.TRACK_TYPE_TEXT)
                )
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _playbackState.update { current ->
                current.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = error.localizedMessage ?: "Playback error (${error.errorCodeName})"
                )
            }
        }
    }

    init {
        player.addListener(playerListener)
    }

    fun setPlaylist(
        videos: List<VideoItem>,
        startIndex: Int = 0,
        startPositionMs: Long = 0L,
        autoPlay: Boolean = true
    ) {
        if (videos.isEmpty()) return

        val safeIndex = startIndex.coerceIn(0, videos.lastIndex)
        val mediaItems = videos.map { video ->
            MediaItem.Builder()
                .setMediaId(video.id.toString())
                .setUri(video.uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(video.title)
                        .setAlbumTitle(video.folderName)
                        .build()
                )
                .build()
        }

        player.setMediaItems(mediaItems, safeIndex, startPositionMs.coerceAtLeast(0L))
        player.prepare()
        player.playWhenReady = autoPlay
    }

    fun play() = player.play()

    fun pause() = player.pause()

    fun togglePlayPause() {
        if (player.isPlaying) player.pause() else player.play()
    }

    fun seekTo(positionMs: Long) {
        val duration = player.duration.coerceAtLeast(0L)
        val target = if (duration > 0L) positionMs.coerceIn(0L, duration) else positionMs.coerceAtLeast(0L)
        player.seekTo(target)
        refreshPosition()
    }

    fun seekBy(deltaMs: Long) = seekTo(player.currentPosition + deltaMs)

    fun skipToNext() {
        if (player.hasNextMediaItem()) player.seekToNextMediaItem()
    }

    fun skipToPrevious() {
        if (player.hasPreviousMediaItem()) player.seekToPreviousMediaItem() else seekTo(0L)
    }

    fun setPlaybackSpeed(speed: Float) {
        player.setPlaybackSpeed(speed.coerceIn(0.25f, 4.0f))
    }

    fun cyclePlaybackSpeed() {
        val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
        val current = _playbackState.value.playbackSpeed
        val next = speeds.firstOrNull { it > current + 0.01f } ?: speeds.first()
        setPlaybackSpeed(next)
    }

    fun cycleResizeMode() {
        val modes = PlayerResizeMode.entries
        val nextIndex = (modes.indexOf(_playbackState.value.resizeMode) + 1) % modes.size
        _playbackState.update { it.copy(resizeMode = modes[nextIndex]) }
    }

    fun selectAudioTrack(groupIndex: Int, trackIndex: Int) {
        selectTrack(C.TRACK_TYPE_AUDIO, groupIndex, trackIndex)
    }

    fun selectSubtitleTrack(groupIndex: Int, trackIndex: Int) {
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
            .build()
        selectTrack(C.TRACK_TYPE_TEXT, groupIndex, trackIndex)
    }

    fun disableSubtitles() {
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .build()
    }

    fun refreshPosition() {
        _playbackState.update { current ->
            current.copy(
                currentPositionMs = player.currentPosition.coerceAtLeast(0L),
                durationMs = player.duration.coerceAtLeast(0L),
                bufferedPositionMs = player.bufferedPosition.coerceAtLeast(0L)
            )
        }
    }

    fun release() {
        player.removeListener(playerListener)
        player.release()
    }

    private fun selectTrack(trackType: Int, groupIndex: Int, trackIndex: Int) {
        val groups = player.currentTracks.groups
        if (groupIndex !in groups.indices) return

        val group = groups[groupIndex]
        if (group.type != trackType || trackIndex !in 0 until group.length) return

        val override = TrackSelectionOverride(group.mediaTrackGroup, listOf(trackIndex))
        player.trackSelectionParameters = player.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(trackType)
            .addOverride(override)
            .build()
    }

    private fun extractTracks(tracks: Tracks, trackType: Int): List<MediaTrackInfo> {
        val result = mutableListOf<MediaTrackInfo>()
        tracks.groups.forEachIndexed { groupIndex, group ->
            if (group.type != trackType) return@forEachIndexed
            for (trackIndex in 0 until group.length) {
                if (!group.isTrackSupported(trackIndex)) continue
                val format = group.getTrackFormat(trackIndex)
                val language = format.language?.takeIf { it != C.LANGUAGE_UNDETERMINED }
                val languageDisplay = language?.let { Locale.forLanguageTag(it).displayLanguage }
                val label = format.label?.takeIf { it.isNotBlank() }
                    ?: languageDisplay?.takeIf { it.isNotBlank() }
                    ?: "Track ${result.size + 1}"

                result += MediaTrackInfo(
                    groupIndex = groupIndex,
                    trackIndex = trackIndex,
                    label = label,
                    language = language,
                    isSelected = group.isTrackSelected(trackIndex)
                )
            }
        }
        return result
    }

    companion object {
        fun buildExoPlayer(
            context: Context,
            trackSelector: DefaultTrackSelector = DefaultTrackSelector(context)
        ): ExoPlayer {
            val renderersFactory = DefaultRenderersFactory(context)
                .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)
                .setEnableDecoderFallback(true)

            val audioAttributes = AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .build()

            return ExoPlayer.Builder(context, renderersFactory)
                .setTrackSelector(trackSelector)
                .setAudioAttributes(audioAttributes, true)
                .setHandleAudioBecomingNoisy(true)
                .setWakeMode(C.WAKE_MODE_LOCAL)
                .build()
        }
    }
}
