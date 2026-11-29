package com.lumina.auralyx.domain.model

/**
 * Represents a YouTube video or music track
 */
data class Video(
    val videoId: String,
    val title: String,
    val author: String,
    val thumbnailUrl: String,
    val durationSeconds: Long = 0,
    val viewCount: Long = 0,
    val likeCount: Long = 0,
    val description: String = "",
    val uploadDate: Long = 0,
    val isMusic: Boolean = false,
    val album: Album? = null,
    val artist: Artist? = null,
    val genre: String? = null,
    val lyricsAvailable: Boolean = false
)

/**
 * Represents an artist
 */
data class Artist(
    val artistId: String,
    val name: String,
    val thumbnailUrl: String? = null,
    val subscriberCount: Long = 0,
    val videoCount: Long = 0
)

/**
 * Represents an album
 */
data class Album(
    val albumId: String,
    val title: String,
    val thumbnailUrl: String? = null,
    val artistId: String,
    val releaseDate: Long = 0,
    val trackCount: Int = 0
)

/**
 * Represents a playlist
 */
data class Playlist(
    val playlistId: String,
    val title: String,
    val description: String = "",
    val author: String,
    val thumbnailUrl: String? = null,
    val videoCount: Int = 0,
    val videoIds: List<String> = emptyList(),
    val isPublic: Boolean = true,
    val isEditable: Boolean = false,
    val lastModifiedTime: Long = 0
)

/**
 * User account information
 */
data class Account(
    val accountId: String,
    val name: String,
    val email: String,
    val avatarUrl: String? = null,
    val subscriptionCount: Int = 0,
    val channelId: String? = null,
    val language: String = "en"
)

/**
 * Search result
 */
data class SearchResult(
    val videos: List<Video> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val artists: List<Artist> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Playback state
 */
data class PlaybackState(
    val isPlaying: Boolean = false,
    val currentVideoId: String? = null,
    val currentPositionMs: Long = 0,
    val durationMs: Long = 0,
    val speed: Float = 1.0f,
    val queue: List<Video> = emptyList(),
    val currentIndex: Int = 0
)

/**
 * App settings
 */
data class Settings(
    val darkTheme: Boolean = false,
    val language: String = "en",
    val autoPlay: Boolean = true,
    val playbackSpeed: Float = 1.0f,
    val showLyrics: Boolean = true,
    val scrobbleToLastFM: Boolean = false,
    val lastFMApiKey: String = ""
)