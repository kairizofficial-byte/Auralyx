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
    
    /**
     * Real InnerTube search via POST /youtubei/v1/search (WEB client).
     * Response structure (public InnerTube docs): contents.
     * twoColumnSearchResultsRenderer.primaryContents.sectionListRenderer.
     * contents[].itemSectionRenderer.contents[].videoRenderer
     */
    suspend fun searchVideos(query: String): List<com.lumina.auralyx.domain.model.Video> {
        val body = org.json.JSONObject()
            .put(
                "context",
                org.json.JSONObject()
                    .put(
                        "client",
                        org.json.JSONObject()
                            .put("clientName", "WEB")
                            .put("clientVersion", "2.20241126.01.00")
                            .put("hl", "en")
                            .put("gl", "US")
                    )
            )
            .put("query", query)
            .toString()

        val response = client.post("https://www.youtube.com/youtubei/v1/search?prettyPrint=false") {
            header("Content-Type", "application/json")
            setBody(body)
        }.body<String>()

        return parseSearchResponse(response)
    }

    private fun parseSearchResponse(response: String): List<com.lumina.auralyx.domain.model.Video> {
        val root = org.json.JSONObject(response)
        val sections = root.optJSONObject("contents")
            ?.optJSONObject("twoColumnSearchResultsRenderer")
            ?.optJSONObject("primaryContents")
            ?.optJSONObject("sectionListRenderer")
            ?.optJSONArray("contents") ?: return emptyList()

        val videos = mutableListOf<com.lumina.auralyx.domain.model.Video>()
        for (i in 0 until sections.length()) {
            val items = sections.optJSONObject(i)
                ?.optJSONObject("itemSectionRenderer")
                ?.optJSONArray("contents") ?: continue
            for (j in 0 until items.length()) {
                val vr = items.optJSONObject(j)?.optJSONObject("videoRenderer") ?: continue
                val videoId = vr.optString("videoId", "")
                if (videoId.isEmpty()) continue
                val title = vr.optJSONObject("title")?.optJSONArray("runs")
                    ?.optJSONObject(0)?.optString("text", "") ?: ""
                val author = vr.optJSONObject("ownerText")?.optJSONArray("runs")
                    ?.optJSONObject(0)?.optString("text", "") ?: ""
                val lengthText = vr.optJSONObject("lengthText")?.optString("simpleText", "") ?: ""
                val durationSeconds = parseDurationToSeconds(lengthText)
                val thumbUrl = vr.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                    ?.let { arr ->
                        if (arr.length() > 0) arr.optJSONObject(arr.length() - 1)
                            ?.optString("url", "") else ""
                    } ?: ""
                val viewCountText = vr.optJSONObject("viewCountText")?.optString("simpleText", "") ?: ""
                videos.add(
                    com.lumina.auralyx.domain.model.Video(
                        videoId = videoId,
                        title = title,
                        author = author,
                        thumbnailUrl = thumbUrl,
                        durationSeconds = durationSeconds,
                        viewCount = parseViewCount(viewCountText)
                    )
                )
            }
        }
        return videos
    }

    private fun parseDurationToSeconds(text: String): Long {
        // Formats: "3:25", "1:02:30"
        val parts = text.split(":").mapNotNull { it.trim().toIntOrNull() }
        return when (parts.size) {
            2 -> parts[0] * 60L + parts[1]
            3 -> parts[0] * 3600L + parts[1] * 60L + parts[2]
            else -> 0L
        }
    }

    private fun parseViewCount(text: String): Long {
        // Formats: "1,234,567 views" or "1.234.567x ditonton" - digits only
        val digits = text.filter { it.isDigit() }
        return digits.toLongOrNull() ?: 0L
    }

    data class ClientConfig(
        val userAgent: String = "Auralyx/4.3.6 (Linux; Android 14)",
        val connectTimeout: Int = 30,
        val readTimeout: Int = 30,
        val debug: Boolean = false,
        val visitorId: String? = null
    )
}