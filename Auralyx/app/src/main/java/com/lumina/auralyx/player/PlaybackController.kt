package com.lumina.auralyx.player

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Connects the UI to AuralyxPlayerService through a Media3 MediaController.
 * The controller must be created on the main thread (Media3 requirement);
 * connect() is therefore called from a composable / main-thread scope.
 */
class PlaybackController(private val context: Context) {

    private var controller: MediaController? = null

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected

    private val _connectError = MutableStateFlow<String?>(null)
    val connectError: StateFlow<String?> = _connectError

    fun connect(onConnected: (MediaController) -> Unit) {
        controller?.let {
            onConnected(it)
            return
        }
        val token = SessionToken(context, ComponentName(context, AuralyxPlayerService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({
            try {
                val c = future.get()
                controller = c
                _isConnected.value = true
                onConnected(c)
            } catch (e: Exception) {
                _connectError.value = e.message ?: "MediaController connection failed"
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun play(mediaItem: MediaItem) {
        val c = controller ?: return
        c.setMediaItem(mediaItem)
        c.prepare()
        c.play()
    }

    fun release() {
        controller?.release()
        controller = null
        _isConnected.value = false
    }
}
