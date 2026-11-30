package com.lumina.auralyx.data.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.contentdecode.ContentDecoder
import io.ktor.client.plugins.contentdecode.ContentDecoderEngine
import io.ktor.client.plugins.contentdecode.ContentDecoderEngineProvider
import io.ktor.client.plugins.contentdecode.GzipDecoder
import io.ktor.client.plugins.contentdecode.contentDecoding
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpPath
import io.ktor.http.HttpStatusCode
import io.ktor.http.path
import io.ktor.http.userAgent
import okhttp3.Interceptor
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
            okHttp.connectTimeout(config.connectTimeout, TimeUnit.SECONDS)
            okHttp.readTimeout(config.readTimeout, TimeUnit.SECONDS)
            
            // Add logging interceptor for debugging
            okHttp.addInterceptor { chain ->
                val request = chain.request()
                val response = chain.proceed(request)
                response
            }
            
            return HttpClient(OkHttp) {
                engine {
                    // Configure OkHttp engine if needed
                }
                
                install(UserAgent) {
                    agent = config.userAgent
                }
                
                install(Logging) {
                    level = if (config.debug) LogLevel.ALL else LogLevel.INFO
                }
                
                install(contentDecoding) {
                    decoders {
                        register(ContentDecoder("gzip", GzipDecoder))
                    }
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
            url {
                path(path)
                parameters.appendAll(params)
            }
        }.body()
    }
    
    suspend fun post(path: String, body: String): String {
        return client.post(path) {
            setBody(body)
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