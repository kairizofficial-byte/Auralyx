package com.lumina.auralyx.player

import android.content.Intent
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

/**
 * Media playback service for Auralyx.
 *
 * Media3 pattern: MediaSessionService + MediaSession.Builder (NOT the legacy
 * MediaSessionConnector). The session lives for the service lifetime; the
 * default MediaNotificationProvider from media3-session renders the
 * foreground notification with play/pause/next controls automatically.
 */
class AuralyxPlayerService : MediaSessionService() {

    companion object {
        const val EXTRAS_VIDEO_ID = "extras_video_id"
        const val EXTRAS_TITLE = "extras_title"
        const val EXTRAS_STREAM_URL = "extras_stream_url"
        const val EXTRAS_START_POSITION_MS = "extras_start_position_ms"
    }

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                /* handleAudioFocus = */ true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
        mediaSession = MediaSession.Builder(this, player).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        // Keep running only if something is actually playing or about to play
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}
