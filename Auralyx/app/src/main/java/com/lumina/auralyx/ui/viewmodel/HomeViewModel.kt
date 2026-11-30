package com.lumina.auralyx.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.auralyx.domain.Repository
import com.lumina.auralyx.domain.model.SearchResult
import com.lumina.auralyx.domain.model.Video
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Main view model for YouTube home feed
 */
class HomeViewModel(
    private val repository: Repository
) : ViewModel() {
    
    private val _recommendations = MutableStateFlow<SearchResult>(SearchResult())
    val recommendations: StateFlow<SearchResult> = _recommendations
    
    private val _searchResults = MutableStateFlow<SearchResult>(SearchResult())
    val searchResults: StateFlow<SearchResult> = _searchResults
    
    private val _currentVideo = MutableStateFlow<Video?>(null)
    val currentVideo: StateFlow<Video?> = _currentVideo
    
    val isLoading = mutableStateOf(false)
    val errorMessage = mutableStateOf<String?>(null)
    
    init {
        loadRecommendations()
    }
    
    fun loadRecommendations() {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val result = repository.getRecommendations()
                _recommendations.value = result
            } catch (e: Exception) {
                errorMessage.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }
    
    fun search(query: String) {
        if (query.isBlank()) return
        
        viewModelScope.launch {
            isLoading.value = true
            try {
                val result = repository.search(query)
                _searchResults.value = result
            } catch (e: Exception) {
                errorMessage.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }
    
    fun loadVideo(videoId: String) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                _currentVideo.value = repository.getVideo(videoId)
            } catch (e: Exception) {
                errorMessage.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }
    
    fun clearError() {
        errorMessage.value = null
    }
}