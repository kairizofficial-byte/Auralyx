package com.lumina.auralyx.domain

import com.lumina.auralyx.domain.model.Account
import com.lumina.auralyx.domain.model.PlaybackState
import com.lumina.auralyx.domain.model.Playlist
import com.lumina.auralyx.domain.model.SearchResult
import com.lumina.auralyx.domain.model.Settings
import com.lumina.auralyx.domain.model.Video

/**
 * Type alias for backward compatibility
 * Repository is now YouTubeRepository
 */
typealias Repository = YouTubeRepository

/**
 * Repository interface for YouTube data operations
 * Uses clean architecture with dependency inversion
 */
interface YouTubeRepository {
    
    /**
     * Search for videos, playlists, or artists
     */
    suspend fun search(query: String, limit: Int = 25): SearchResult
    
    /**
     * Get recommended videos for home screen
     */
    suspend fun getRecommendations(pageToken: String? = null): SearchResult
    
    /**
     * Get trending videos
     */
    suspend fun getTrending(regionCode: String = "US"): SearchResult
     /**
     * Get a specific video by ID
     */
    suspend fun getVideo(videoId: String): Video?
    
    /**
     * Get video details with metadata
     */
    suspend fun getVideoDetails(videoId: String): Video?
    
    /**
     * Get channel's upload playlist
     */
    suspend fun getChannelVideos(channelId: String, limit: Int = 50): List<Video>
    
    /**
     * Get user's playlists
     */
    suspend fun getUserPlaylists(token: String? = null): List<Playlist>
    
    /**
     * Get playlist items
     */
    suspend fun getPlaylistItems(playlistId: String, limit: Int = 50): List<Video>
    
    /**
     * Create a new playlist
     */
    suspend fun createPlaylist(title: String, description: String = "", isPublic: Boolean = true): Playlist?
    
    /**
     * Add video to playlist
     */
    suspend fun addVideoToPlaylist(playlistId: String, videoId: String): Boolean
    
    /**
     * Remove video from playlist
     */
    suspend fun removeVideoFromPlaylist(playlistId: String, videoId: String): Boolean
    
    /**
     * Delete playlist
     */
    suspend fun deletePlaylist(playlistId: String): Boolean
    
    /**
     * Get account information
     */
    suspend fun getAccount(): Account?
    
    /**
     * Get account menu options (sign in, sign out, settings)
     */
    suspend fun getAccountMenu(): List<String>
    
    /**
     * Get subscriptions
     */
    suspend fun getSubscriptions(token: String? = null): List<Playlist>
    
    /**
     * Generate download URL for video
     */
    suspend fun getDownloadUrl(videoId: String): String?
}

/**
 * Repository interface for local data storage
 */
interface LocalRepository {
    
    suspend fun saveVideo(video: Video)
    suspend fun getSavedVideos(): List<Video>
    suspend fun deleteSavedVideo(videoId: String)
    
    suspend fun saveSettings(settings: Settings)
    suspend fun getSettings(): Settings
    
    suspend fun getPlaybackHistory(): List<Pair<String, Long>>
    suspend fun savePlaybackHistory(videoId: String, positionMs: Long)
}