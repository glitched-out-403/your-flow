package com.error.your_flow.data

import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.IOException
import java.util.concurrent.TimeUnit

// --- Cobalt API ---

data class CobaltRequest(
    val url: String,
    val downloadMode: String = "audio",
    val audioFormat: String = "best"
)

data class CobaltResponse(
    val status: String? = null,
    val url: String? = null,
    val text: String? = null
)

interface CobaltApi {
    @POST(".")
    suspend fun getStream(@Body request: CobaltRequest): CobaltResponse
}

fun buildCobaltApi(): CobaltApi {
    val client = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val req = chain.request().newBuilder()
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36")
                .build()
            chain.proceed(req)
        }
        .build()

    return Retrofit.Builder()
        .baseUrl("https://api.cobalt.tools/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(CobaltApi::class.java)
}

// --- YouTube Official InnerTube API ---

data class InnertubePlayerRequest(
    val context: InnertubeContext,
    val videoId: String,
    val playbackContext: InnertubePlaybackContext = InnertubePlaybackContext(),
    val contentCheckOk: Boolean = true,
    val racyCheckOk: Boolean = true
)

data class InnertubePlaybackContext(
    val contentPlaybackContext: InnertubeContentPlaybackContext = InnertubeContentPlaybackContext()
)

data class InnertubeContentPlaybackContext(
    val html5Preference: String = "HTML5_PREFER_FORMAT_22"
)

data class InnertubeSearchRequest(
    val context: InnertubeContext = InnertubeContext(
        client = InnertubeClient(clientName = "WEB_REMIX", clientVersion = "1.20240101.01.00")
    ),
    val query: String,
    val params: String? = "EgWKAQIIAWoKEAkQBRAKEAMQBA=="
)

data class InnertubeSearchResponse(
    val contents: InnertubeSearchContents? = null
)

data class InnertubeSearchContents(
    val tabbedSearchResultsRenderer: InnertubeTabbedSearchResults? = null
)

data class InnertubeTabbedSearchResults(
    val tabs: List<InnertubeTab>? = null
)

data class InnertubeTab(
    val tabRenderer: InnertubeTabRenderer? = null
)

data class InnertubeTabRenderer(
    val content: InnertubeTabContent? = null
)

data class InnertubeTabContent(
    val sectionListRenderer: InnertubeSectionListRenderer? = null
)

data class InnertubeSectionListRenderer(
    val contents: List<InnertubeSectionContent>? = null
)

data class InnertubeSectionContent(
    val musicShelfRenderer: InnertubeMusicShelfRenderer? = null
)

data class InnertubeMusicShelfRenderer(
    val contents: List<InnertubeShelfItem>? = null
)

data class InnertubeShelfItem(
    val musicTwoRowItemRenderer: InnertubeTwoRowItem? = null,
    val musicResponsiveListItemRenderer: InnertubeResponsiveListItem? = null
)

data class InnertubeTwoRowItem(
    val title: InnertubeRuns? = null,
    val subtitle: InnertubeRuns? = null,
    val navigationEndpoint: InnertubeNavigationEndpoint? = null,
    val thumbnailRenderer: InnertubeThumbnailRenderer? = null
)

data class InnertubeResponsiveListItem(
    val flexColumns: List<InnertubeFlexColumn>? = null,
    val navigationEndpoint: InnertubeNavigationEndpoint? = null,
    val thumbnail: InnertubeThumbnailRenderer? = null
)

data class InnertubeFlexColumn(
    val musicResponsiveListItemFlexColumnRenderer: InnertubeFlexColumnRenderer? = null
)

data class InnertubeFlexColumnRenderer(
    val text: InnertubeRuns? = null
)

data class InnertubeRuns(
    val runs: List<InnertubeRun>? = null
) {
    fun getText(): String = runs?.joinToString("") { it.text ?: "" } ?: ""
}

data class InnertubeRun(
    val text: String? = null,
    val navigationEndpoint: InnertubeNavigationEndpoint? = null
)

data class InnertubeNavigationEndpoint(
    val watchEndpoint: InnertubeWatchEndpoint? = null
)

data class InnertubeWatchEndpoint(
    val videoId: String? = null
)

data class InnertubeThumbnailRenderer(
    val musicThumbnailRenderer: InnertubeMusicThumbnailRenderer? = null,
    val croppedSquareThumbnailRenderer: InnertubeMusicThumbnailRenderer? = null
)

data class InnertubeMusicThumbnailRenderer(
    val thumbnail: InnertubeThumbnails? = null
)

data class InnertubeThumbnails(
    val thumbnails: List<InnertubeThumbnail>? = null
)

data class InnertubeThumbnail(
    val url: String? = null,
    val width: Int? = null,
    val height: Int? = null
)

data class InnertubeContext(
    val client: InnertubeClient
)

data class InnertubeClient(
    val clientName: String = "TVHTML5_SIMPLY_EMBEDDED_PLAYER",
    val clientVersion: String = "2.0",
    val hl: String = "en",
    val gl: String = "US"
)

data class InnertubePlayerResponse(
    val videoDetails: InnertubeVideoDetails? = null,
    val streamingData: InnertubeStreamingData? = null
)

data class InnertubeVideoDetails(
    val videoId: String? = null,
    val title: String? = null,
    val author: String? = null,
    val lengthSeconds: String? = null
)

data class InnertubeStreamingData(
    val adaptiveFormats: List<InnertubeFormat>? = emptyList(),
    val formats: List<InnertubeFormat>? = emptyList()
)

data class InnertubeFormat(
    val itag: Int? = null,
    val url: String? = null,
    val mimeType: String? = null,
    val bitrate: Long? = null,
    val contentLength: String? = null,
    val signatureCipher: String? = null,
    val cipher: String? = null
) {
    fun getAudioUrl(): String? {
        if (!url.isNullOrEmpty()) return url
        val cipherText = signatureCipher ?: cipher ?: return null
        return cipherText.split("&")
            .firstOrNull { it.startsWith("url=") }
            ?.substringAfter("url=")
            ?.let { java.net.URLDecoder.decode(it, "UTF-8") }
    }
}

interface InnertubeApi {
    @POST("youtubei/v1/player")
    suspend fun getPlayer(
        @Body request: InnertubePlayerRequest,
        @Header("X-YouTube-Client-Name") clientNameHeader: String = "85",
        @Header("X-YouTube-Client-Version") clientVersionHeader: String = "2.0"
    ): InnertubePlayerResponse

    @POST("youtubei/v1/search")
    suspend fun search(
        @Body request: InnertubeSearchRequest,
        @Header("X-YouTube-Client-Name") clientNameHeader: String = "67",
        @Header("X-YouTube-Client-Version") clientVersionHeader: String = "1.20240101.01.00"
    ): InnertubeSearchResponse
}

fun buildInnertubeApi(): InnertubeApi {
    val gson = GsonBuilder().setLenient().create()
    val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val req = chain.request()
            val headerClientName = req.header("X-YouTube-Client-Name") ?: "85"
            val headerClientVersion = req.header("X-YouTube-Client-Version") ?: "2.0"

            val userAgent = when (headerClientName) {
                "85" -> "Mozilla/5.0 (PlayStation 4 9.00) AppleWebKit/605.1.15 (KHTML, like Gecko)"
                "67" -> "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36"
                "21" -> "com.google.android.apps.youtube.music/6.02.53 (Linux; U; Android 13; en_US)"
                "5" -> "com.google.ios.youtube/19.09.3 (iPhone; CPU iPhone OS 17_3 like Mac OS X; en_US)"
                else -> "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36"
            }

            val newRequest = req.newBuilder()
                .header("User-Agent", userAgent)
                .header("Content-Type", "application/json")
                .header("Accept", "*/*")
                .header("Origin", "https://music.youtube.com")
                .header("X-YouTube-Client-Name", headerClientName)
                .header("X-YouTube-Client-Version", headerClientVersion)
                .build()
            chain.proceed(newRequest)
        }
        .build()

    return Retrofit.Builder()
        .baseUrl("https://music.youtube.com/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(InnertubeApi::class.java)
}

// --- Invidious API ---

interface ytapi {
    @GET("api/v1/search")
    suspend fun search(
        @Query("q") query: String,
        @Query("type") type: String = "video"
    ): List<InvidiousSearchItem>

    @GET("api/v1/videos/{videoId}")
    suspend fun getStream(@Path("videoId") videoId: String): InvidiousVideoResponse
}

class InstanceFallbackIntercept : Interceptor {
    private val hosts = listOf(
        "invidious.private.coffee",
        "invidious.as50640.net",
        "inv.nadeko.net"
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        var lastException: Exception? = null

        for (host in hosts) {
            try {
                val newUrl = originalRequest.url.newBuilder()
                    .scheme("https")
                    .host(host)
                    .build()
                val newRequest = originalRequest.newBuilder()
                    .url(newUrl)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36")
                    .header("Accept", "application/json")
                    .build()

                val response = chain.proceed(newRequest)
                if (response.isSuccessful) {
                    val preview = response.peekBody(512).string().trim()
                    if (preview.startsWith("[") || preview.startsWith("{")) {
                        return response
                    }
                    lastException = IOException("Host $host returned non-JSON response")
                } else {
                    lastException = IOException("Host $host returned HTTP ${response.code}")
                }
                response.close()
            } catch (e: Exception) {
                lastException = e
            }
        }
        throw lastException ?: IOException("All Invidious search servers failed")
    }
}

fun buildytapi(): ytapi {
    val gson = GsonBuilder()
        .setLenient()
        .create()

    val client = OkHttpClient.Builder()
        .connectTimeout(2, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .addInterceptor(InstanceFallbackIntercept())
        .build()

    return Retrofit.Builder()
        .baseUrl("https://invidious.private.coffee/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(ytapi::class.java)
}

// --- Piped API ---

data class PipedSearchResponse(
    val items: List<PipedSearchItem>? = null
)

data class PipedSearchItem(
    val url: String? = null,
    val title: String? = null,
    val uploaderName: String? = null,
    val thumbnail: String? = null
)

data class PipedStreamResponse(
    val title: String? = null,
    val uploader: String? = null,
    val audioStreams: List<PipedAudioStream>? = null
)

data class PipedAudioStream(
    val url: String? = null,
    val bitrate: Long? = null,
    val mimeType: String? = null,
    val format: String? = null
)

interface PipedApi {
    @GET("search")
    suspend fun search(
        @Query("q") query: String,
        @Query("filter") filter: String = "all"
    ): PipedSearchResponse

    @GET("streams/{videoId}")
    suspend fun getStream(@Path("videoId") videoId: String): PipedStreamResponse
}

class PipedFallbackInterceptor : Interceptor {
    private val hosts = listOf(
        "pipedapi.adminforge.de",
        "pipedapi.simplelogin.fr",
        "api.piped.privacydev.net"
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        var lastException: Exception? = null

        for (host in hosts) {
            try {
                val newUrl = originalRequest.url.newBuilder()
                    .scheme("https")
                    .host(host)
                    .build()
                val newRequest = originalRequest.newBuilder()
                    .url(newUrl)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                    .header("Accept", "application/json")
                    .build()

                val response = chain.proceed(newRequest)
                if (response.isSuccessful) {
                    val preview = response.peekBody(512).string().trim()
                    if (preview.startsWith("[") || preview.startsWith("{")) {
                        return response
                    }
                    lastException = IOException("Host $host returned non-JSON")
                } else {
                    lastException = IOException("Host $host returned HTTP ${response.code}")
                }
                response.close()
            } catch (e: Exception) {
                lastException = e
            }
        }
        throw lastException ?: IOException("All Piped servers failed")
    }
}

fun buildPipedApi(): PipedApi {
    val gson = GsonBuilder()
        .setLenient()
        .create()

    val client = OkHttpClient.Builder()
        .connectTimeout(2, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .addInterceptor(PipedFallbackInterceptor())
        .build()

    return Retrofit.Builder()
        .baseUrl("https://pipedapi.adminforge.de/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(PipedApi::class.java)
}
