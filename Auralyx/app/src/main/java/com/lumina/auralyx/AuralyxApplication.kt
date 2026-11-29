package com.lumina.auralyx

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.lumina.auralyx.common.AudioPlayerController
import com.lumina.auralyx.common.YouTubeApiClient
import com.lumina.auralyx.common.datastore.rememberDataStore
import com.lumina.auralyx.common.repository.YouTubeRepository
import com.lumina.auralyx.common.repository.VideoRepository
import com.lumina.auralyx.ui.AuralyxApp

/**
 * Main Application class for Auralyx
 * Provides dependency injection setup and global state management
 */
class AuralyxApplication : Application() {

    companion object {
        const val DATASTORE_NAME = "auralyx_prefs"
    }

    // DataStore instance (lazy initialization)
    val dataStore by preferencesDataStore(
        name = DATASTORE_NAME,
        productionMode = { true } // Enable production mode for security
    )

    // Core services
    val youTubeApiClient by lazy { YouTubeApiClient(this) }
    val videoRepository by lazy { VideoRepository(youTubeApiClient) }
    val youTubeRepository by lazy { YouTubeRepository(youTubeApiClient) }
    val audioPlayer by lazy { AudioPlayerController(this) }

    override fun onCreate() {
        super.onCreate()
        // Initialize core components
        // Note: YouTube API requires valid API key from Google Cloud Console
    }
}