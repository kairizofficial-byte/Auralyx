package com.lumina.auralyx

import android.app.Application
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.lumina.auralyx.data.YouTubeApiClient
import com.lumina.auralyx.data.YouTubeWebClient
import com.lumina.auralyx.data.YouTubeRepositoryImpl
import com.lumina.auralyx.data.LocalRepositoryImpl
import com.lumina.auralyx.domain.Repository

/**
 * Main Application class for Auralyx
 * Provides dependency injection setup and global state management
 */
class AuralyxApplication : Application() {

    companion object {
        const val DATASTORE_NAME = "auralyx_prefs"
        
        // BuildConfig values (read from gradle.properties or environment)
        val youtubeApiKey: String? = null // Set from local.properties
        val debugMode: Boolean = BuildConfig.DEBUG
    }

    // DataStore instance (lazy initialization)
    val dataStore by preferencesDataStore(
        name = DATASTORE_NAME
    )

    // Client Configuration
    private val apiClientConfig = YouTubeApiClient.Config(
        userAgent = "Auralyx/${BuildConfig.VERSION_NAME} (Linux; Android 14)",
        clientVersion = "2.0",
        deviceId = null,
        oaid = null
    )
    
    // Core services (lazy initialization)
    val httpClient by lazy { YouTubeWebClient(apiClientConfig) }
    val repository by lazy { YouTubeRepositoryImpl(httpClient, LocalRepositoryImpl()) }
    
    override fun onCreate() {
        super.onCreate()
        // Initialize core components
        // Note: YouTube API requires valid API key from Google Cloud Console
        // Add your key to local.properties: youtube.api.key=YOUR_API_KEY
    }
}