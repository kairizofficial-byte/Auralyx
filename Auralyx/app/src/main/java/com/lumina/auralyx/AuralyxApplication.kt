package com.lumina.auralyx

import android.app.Application
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import com.lumina.auralyx.data.YouTubeApiClient
import com.lumina.auralyx.data.YouTubeWebClient
import com.lumina.auralyx.data.RepositoryImpl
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
        name = DATASTORE_NAME,
        productionMode = { true }
    )

    // Client Configuration
    private val apiClientConfig = YouTubeApiClient.ClientConfig(
        userAgent = "Auralyx/${BuildConfig.VERSION_NAME} (Linux; Android 14)",
        debug = debugMode,
        visitorId = null // Will be fetched from initial page load
    )
    
    // Core services (lazy initialization)
    val httpClient by lazy { YouTubeApiClient.getInstance(apiClientConfig) }
    val repository by lazy { RepositoryImpl(httpClient) /*, localRepo*/ }
    
    override fun onCreate() {
        super.onCreate()
        // Initialize core components
        // Note: YouTube API requires valid API key from Google Cloud Console
        // Add your key to local.properties: youtube.api.key=YOUR_API_KEY
    }
}