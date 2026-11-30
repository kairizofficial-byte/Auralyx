package com.lumina.auralyx.data.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.path
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * YouTube API Client using Ktor HTTP
 * 
 * Based on MetaList's InnerTube implementation
 * Uses Kotlin Coroutines for async operations
 */
class YouTubeHttpClient private constructor(
    private val client: HttpClient
) {
    
    companion object {
        @Volatile
        private var INSTANCE: YouTubeHttpClient? = null
        
        fun getInstance(config: ClientConfig = ClientConfig()): YouTubeHttpClient {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: YouTubeHttpClient(createClient(config)).also { INSTANCE = it }
            }
        }
        
        private fun createClient(config: ClientConfig): HttpClient {
            val okHttp = OkHttpClient.Builder()
            okHttp.connectTimeout(config.connectTimeout.toLong(), TimeUnit.SECONDS)
            okHttp.readTimeout(config.readTimeout.toLong(), TimeUnit.SECONDS)
            
            // Add logging interceptor for debugging
            okHttp.addInterceptor { chain ->
                val request = chain.request()
                val response = chain.proceed(request)
                response
            }
            
            return HttpClient(OkHttp) {
                install(UserAgent) {
                    agent = config.userAgent
                }
                
                install(Logging) {
                    level = if (config.debug) LogLevel.ALL else LogLevel.INFO
                }
                
                defaultRequest {
                    header("User-Agent", config.userAgent)
                    header("Accept", ContentType.Application.Json)
                    header("X-YouTube-Client-Name", "1")
                    header("X-YouTube-Client-Version", "2.0")
                    header("x-goog-visitor-id", config.visitorId ?: "")
                }
            }
        }
    }
    
    suspend fun get(path: String, params: Map<String, String>): String {
        val paramStr = params.entries.joinToString("&") { "${it.key}=${it.value}" }
        return client.get("$path?$paramStr").body()
    }
    
    suspend fun post(path: String, body: String): String {
        return client.post(path) {
            setBody(body)
        }.body()
    }
    
    /**
     * Get player response for a video
     */
    suspend fun getPlayerResponse(videoId: String): String {
        val url = "https://www.youtube.com/watch?v=$videoId"
        return client.get(url).body()
    }
    
    data class ClientConfig(
        val userAgent: String = "Auralyx/4.3.6 (Linux; Android 14)",
        val connectTimeout: Int = 30,
        val readTimeout: Int = 30,
        val debug: Boolean = false,
        val visitorId: String? = null
    )
}