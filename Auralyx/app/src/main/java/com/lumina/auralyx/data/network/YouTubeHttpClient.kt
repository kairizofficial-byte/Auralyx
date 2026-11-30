package com.lumina.auralyx.data.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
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
        return client.get(path) {
            header("Accept", ContentType.Application.Json)
            params.forEach { (key, value) ->
                header(key, value)
            }
        }.body()
    }
    
    suspend fun post(path: String, body: String): String {
        return client.post(path) {
            setBody(body)
        }.body()
    }
    
    /**
     * Fetch a real InnerTube player response via POST /youtubei/v1/player.
     * Uses the ANDROID client context, which returns direct stream URLs in
     * streamingData.formats / adaptiveFormats (see NewPipe / yt-dlp references).
     * Format documented from public InnerTube clients (ytget/ytdlp innertube.go,
     * HelpFreedom/youthub pr_fetch.py): context.client fields + videoId body.
     */
    suspend fun getPlayerResponse(videoId: String): String {
        val context = """
            {"context":{"client":{
                "clientName":"ANDROID",
                "clientVersion":"19.26.35",
                "androidSdkVersion":30,
                "osName":"Android",
                "osVersion":"11",
                "hl":"en","gl":"US"
            }},"videoId":"$videoId","contentCheckOk":true,"racyCheckOk":true}
        """.trimIndent().replace("\n", "")

        return client.post("https://www.youtube.com/youtubei/v1/player?prettyPrint=false") {
            header("Content-Type", "application/json")
            header("X-YouTube-Client-Name", "3") // ANDROID client name int
            header("X-YouTube-Client-Version", "19.26.35")
            header("User-Agent", "com.google.android.youtube/19.26.35 (Linux; U; Android 11) gzip")
            setBody(context)
        }.body()
    }
    
    data class ClientConfig(
        val userAgent: String = "Auralyx/4.3.6 (Linux; Android 14)",
        val connectTimeout: Int = 30,
        val readTimeout: Int = 30,
        val debug: Boolean = false,
        val visitorId: String? = null
    )
}