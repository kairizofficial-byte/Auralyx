package com.lumina.auralyx.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.session.MediaController
import com.lumina.auralyx.data.network.YouTubeHttpClient
import com.lumina.auralyx.data.streaming.YouTubeStreamGenerator
import com.lumina.auralyx.domain.model.Video
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Minimal playback view model: search InnerTube, resolve a stream URL,
 * and hand a MediaItem to the MediaController backed by AuralyxPlayerService.
 */
class PlayerViewModel : ViewModel() {

    private val httpClient = YouTubeHttpClient.getInstance()
    private val streamGenerator = YouTubeStreamGenerator(httpClient)

    private val _results = MutableStateFlow<List<Video>>(emptyList())
    val results: StateFlow<List<Video>> = _results

    private val _nowPlaying = MutableStateFlow<String?>(null)
    val nowPlaying: StateFlow<String?> = _nowPlaying

    val isLoading = mutableStateOf(false)
    val errorMessage = mutableStateOf<String?>(null)

    private var controller: MediaController? = null

    fun attachController(c: MediaController) {
        controller = c
    }

    fun search(query: String) {
        if (query.isBlank()) return
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                _results.value = httpClient.searchVideos(query)
                if (_results.value.isEmpty()) {
                    errorMessage.value = "No results for \"$query\""
                }
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Search failed"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun play(video: Video) {
        viewModelScope.launch {
            try {
                val urls = streamGenerator.getStreamUrls(video.videoId)
                // Prefer a dedicated audio stream (music app), fall back to any
                val chosen = urls.firstOrNull { it.mimeType?.startsWith("audio") == true }
                    ?: urls.firstOrNull()
                if (chosen == null) {
                    errorMessage.value = "No playable stream (format may need poToken)"
                    return@launch
                }
                val item = MediaItem.Builder()
                    .setUri(chosen.url)
                    .setMediaId(video.videoId)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(video.title)
                            .setArtist(video.author)
                            .build()
                    )
                    .build()
                _nowPlaying.value = video.title
                controller?.setMediaItem(item)
                controller?.prepare()
                controller?.play()
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Playback failed"
            }
        }
    }

    fun clearError() {
        errorMessage.value = null
    }
}
