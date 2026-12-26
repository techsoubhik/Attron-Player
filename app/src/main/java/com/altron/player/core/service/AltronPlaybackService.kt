package com.altron.player.core.service

import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.altron.player.core.player.AltronPlayerEngine

@OptIn(UnstableApi::class)
class AltronPlaybackService : MediaSessionService() {

    private var playerEngine: AltronPlayerEngine? = null
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val engine = AltronPlayerEngine(this)
        playerEngine = engine

        mediaSession = MediaSession.Builder(this, engine.player)
            .setCallback(AltronMediaSessionCallback())
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0 || player.playbackState == Player.STATE_ENDED) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        playerEngine = null
        super.onDestroy()
    }

    private class AltronMediaSessionCallback : MediaSession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo
        ): MediaSession.ConnectionResult {
            return MediaSession.ConnectionResult.AcceptedResultBuilder(session).build()
        }
    }
}
