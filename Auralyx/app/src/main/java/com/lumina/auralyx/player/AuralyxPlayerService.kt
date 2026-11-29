package com.lumina.auralyx.player

import android.app.Notification
import android.app.Service
import android.content.Intent
import android.os.Bundle
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MetadataItem
import androidx.media3.common.Player
import androidx.media3.common.util.Util
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.notification.NotificationConsumer
import androidx.media3.exoplayer.notification.NotificationHelper
import androidx.media3.exoplayer.ui.PlayerView
import com.lumina.auralyx.R

/**
 * Media playback service for Auralyx
 * Uses ExoPlayer for video/audio playback
 */
class AuralyxPlayerService : Service() {
    
    companion object {
        const val ACTION_PLAY = "com.lumina.auralyx.action.PLAY"
        const val ACTION_PAUSE = "com.lumina.auralyx.action.PAUSE"
        const val ACTION_STOP = "com.lumina.auralyx.action.STOP"
        const val EXTRAS_VIDEO_ID = "extras_video_id"
        const val EXTRAS_START_POSITION_MS = "extras_start_position_ms"
        
        private const val CHANNEL_ID = "auralyx_player_channel"
    }
    
    private var player: ExoPlayer? = null
    
    override fun onCreate() {
        super.onCreate()
        // Initialize ExoPlayer
        player = ExoPlayer.Builder(this).build()
    }
    
    override fun onDestroy() {
        super.onDestroy()
        player?.release()
        player = null
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY -> {
                val videoId = intent.getStringExtra(EXTRAS_VIDEO_ID)
                val startPositionMs = intent.getLongExtra(EXTRAS_START_POSITION_MS, 0L)
                videoId?.let { playVideo(it, startPositionMs) }
            }
            ACTION_PAUSE -> {
                player?.pause()
            }
            ACTION_STOP -> {
                stopSelf()
            }
        }
        return START_STICKY
    }
    
    private fun playVideo(videoId: String, startPositionMs: Long) {
        // TODO: Get stream URL from YouTube API
        val streamUrl = "" // getStreamUrl(videoId)
        
        if (streamUrl.isEmpty()) return
        
        val mediaItem = MediaItem.Builder()
            .setUri(streamUrl.toUri())
            .setMediaId(videoId)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle("YouTube Video")
                    .build()
            )
            .build()
        
        player?.setMediaItem(mediaItem)
        player?.seekTo(startPositionMs)
        player?.play()
        
        startForeground(1, createNotification())
    }
    
    private fun createNotification(): Notification {
        // TODO: Create proper notification with media controls
        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("Auralyx")
            .setContentText("Playing")
            .setSmallIcon(R.drawable.ic_play)
            .build()
    }
    
    override fun onBind(intent: Intent?) = null
}