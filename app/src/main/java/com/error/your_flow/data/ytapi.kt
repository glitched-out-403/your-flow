package com.error.your_flow.data

import android.util.Log
import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import java.net.CookieManager
import java.net.CookiePolicy
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.HostnameVerifier
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

val sharedCookieManager = CookieManager().apply {
    setCookiePolicy(CookiePolicy.ACCEPT_ALL)
}

val sharedCookieJar = object : CookieJar {
    override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
        val cookieHeaders = mapOf("Set-Cookie" to cookies.map { it.toString() })
        try {
            sharedCookieManager.put(url.toUri(), cookieHeaders)
        } catch (_: Exception) {}
    }

    override fun loadForRequest(url: HttpUrl): List<Cookie> {
        val cookieMap = try {
            sharedCookieManager.get(url.toUri(), emptyMap())
        } catch (_: Exception) {
            emptyMap()
        }
        val cookies = mutableListOf<Cookie>()
        val cookieStrings = cookieMap["Cookie"] ?: cookieMap["cookie"] ?: emptyList()
        for (header in cookieStrings) {
            for (cookieStr in header.split(";")) {
                val trimmed = cookieStr.trim()
                if (trimmed.isNotEmpty()) {
                    Cookie.parse(url, trimmed)?.let { cookies.add(it) }
                }
            }
        }
        return cookies
    }
}

fun getUnsafeOkHttpClientBuilder(): OkHttpClient.Builder {
    val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
        override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
        override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
        override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
    })

    val sslContext = SSLContext.getInstance("SSL")
    sslContext.init(null, trustAllCerts, SecureRandom())

    return OkHttpClient.Builder()
        .cookieJar(sharedCookieJar)
        .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
        .hostnameVerifier(HostnameVerifier { _, _ -> true })
}

// --- Official Metrolist YouTube Music Engine Models ---

data class MetrolistPlayerRequest(
    val context: MetrolistPlayerContext,
    val videoId: String,
    val playbackContext: MetrolistPlaybackContext? = null
)

data class MetrolistPlaybackContext(
    val contentPlaybackContext: MetrolistContentPlaybackContext = MetrolistContentPlaybackContext()
)

data class MetrolistContentPlaybackContext(
    val html5Preference: String = "HTML5_PREF_WANTS",
    val signatureTimestamp: Long = 19800L
)

data class MetrolistPlayerContext(
    val client: MetrolistClient,
    val user: MetrolistUser? = null,
    val thirdParty: MetrolistThirdParty? = null
)

data class MetrolistThirdParty(
    val embedUrl: String
)

data class MetrolistSearchRequest(
    val context: MetrolistSearchContext = MetrolistSearchContext(),
    val query: String,
    val params: String? = null
)

data class MetrolistSearchContext(
    val client: MetrolistClient = MetrolistClient(clientName = "WEB_REMIX", clientVersion = "1.20240101.01.00"),
    val user: MetrolistUser = MetrolistUser(enableSafetyMode = false, lockedSafetyMode = false)
)

data class MetrolistUser(
    val enableSafetyMode: Boolean = false,
    val lockedSafetyMode: Boolean = false
)

data class MetrolistClient(
    val clientName: String,
    val clientVersion: String,
    val deviceModel: String? = null,
    val osName: String? = null,
    val osVersion: String? = null,
    val hl: String = "en",
    val gl: String = "US"
)

data class InnertubePlayerResponse(
    val playabilityStatus: InnertubePlayabilityStatus? = null,
    val videoDetails: InnertubeVideoDetails? = null,
    val streamingData: InnertubeStreamingData? = null
)

data class InnertubePlayabilityStatus(
    val status: String? = null,
    val reason: String? = null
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
        val rawUrl = cipherText.split("&")
            .firstOrNull { it.startsWith("url=") }
            ?.substringAfter("url=")
            ?.let { java.net.URLDecoder.decode(it, "UTF-8") } ?: return null

        val sig = cipherText.split("&")
            .firstOrNull { it.startsWith("s=") || it.startsWith("sig=") || it.startsWith("signature=") }
            ?.substringAfter("=")
            ?.let { java.net.URLDecoder.decode(it, "UTF-8") }

        val paramName = cipherText.split("&")
            .firstOrNull { it.startsWith("sp=") }
            ?.substringAfter("=") ?: "sig"

        return if (!sig.isNullOrEmpty() && !rawUrl.contains("&$paramName=") && !rawUrl.contains("?$paramName=")) {
            if (rawUrl.contains("?")) "$rawUrl&$paramName=$sig" else "$rawUrl?$paramName=$sig"
        } else {
            rawUrl
        }
    }
}

interface YtMusicApi {
    @POST("youtubei/v1/search")
    suspend fun search(
        @Body request: MetrolistSearchRequest,
        @Header("X-YouTube-Client-Name") clientNameHeader: String = "67",
        @Header("X-YouTube-Client-Version") clientVersionHeader: String = "1.20240101.01.00"
    ): JsonObject

    @POST("youtubei/v1/player")
    suspend fun getPlayer(
        @Body request: MetrolistPlayerRequest,
        @Header("X-YouTube-Client-Name") clientNameHeader: String = "67",
        @Header("X-YouTube-Client-Version") clientVersionHeader: String = "1.20240101.01.00"
    ): InnertubePlayerResponse
}

interface YtMainApi {
    @POST("youtubei/v1/player")
    suspend fun getPlayer(
        @Body request: MetrolistPlayerRequest,
        @Header("X-YouTube-Client-Name") clientNameHeader: String,
        @Header("X-YouTube-Client-Version") clientVersionHeader: String
    ): InnertubePlayerResponse
}

fun buildYtMusicApi(): YtMusicApi {
    val gson = GsonBuilder().setLenient().create()
    val client = getUnsafeOkHttpClientBuilder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val req = chain.request()
            val headerClientName = req.header("X-YouTube-Client-Name") ?: "67"
            val headerClientVersion = req.header("X-YouTube-Client-Version") ?: "1.20240101.01.00"

            val userAgent = when (headerClientName) {
                "21" -> "com.google.android.apps.youtube.music/6.02.53 (Linux; U; Android 13; en_US)"
                "61" -> "google-play-services/24.16.16 (Linux; U; Android 14; en_US)"
                "3" -> "com.google.android.youtube/19.05.36 (Linux; U; Android 11; en_US)"
                "5" -> "com.google.ios.youtube/19.09.3 (iPhone; CPU iPhone OS 17_3 like Mac OS X; en_US)"
                else -> "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36"
            }

            val newReq = req.newBuilder()
                .header("User-Agent", userAgent)
                .header("Content-Type", "application/json")
                .header("Accept", "*/*")
                .header("Origin", "https://music.youtube.com")
                .header("Referer", "https://music.youtube.com/")
                .header("X-YouTube-Client-Name", headerClientName)
                .header("X-YouTube-Client-Version", headerClientVersion)
                .build()

            val response = chain.proceed(newReq)
            if (!response.isSuccessful) {
                val errBody = response.peekBody(1024).string()
                Log.e("YtMusicApi", "HTTP ${response.code} error for ${newReq.url}: $errBody")
            }
            response
        }
        .build()

    return Retrofit.Builder()
        .baseUrl("https://music.youtube.com/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(YtMusicApi::class.java)
}

fun buildYtMainApi(): YtMainApi {
    val gson = GsonBuilder().setLenient().create()
    val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
        override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
        override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
        override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
    })
    val sslContext = SSLContext.getInstance("SSL")
    sslContext.init(null, trustAllCerts, SecureRandom())

    val client = OkHttpClient.Builder()
        .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
        .hostnameVerifier(HostnameVerifier { _, _ -> true })
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(8, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val req = chain.request()
            val headerClientName = req.header("X-YouTube-Client-Name") ?: "61"
            val headerClientVersion = req.header("X-YouTube-Client-Version") ?: "1.9"

            val userAgent = when (headerClientName) {
                "61" -> "google-play-services/24.16.16 (Linux; U; Android 14; en_US)"
                "3" -> "com.google.android.youtube/19.05.36 (Linux; U; Android 11; en_US)"
                "28" -> "com.google.android.apps.youtube.vr/1.59.0 (Linux; U; Android 11; en_US)"
                "5" -> "com.google.ios.youtube/19.09.3 (iPhone; CPU iPhone OS 17_3 like Mac OS X; en_US)"
                "56" -> "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36"
                "21" -> "com.google.android.apps.youtube.music/6.02.53 (Linux; U; Android 13; en_US)"
                "85" -> "Mozilla/5.0 (PlayStation 4 9.00) AppleWebKit/605.1.15 (KHTML, like Gecko)"
                else -> "google-play-services/24.16.16 (Linux; U; Android 14; en_US)"
            }

            val isWebClient = headerClientName == "56" || headerClientName == "85" || headerClientName == "67"
            val reqBuilder = req.newBuilder()
                .header("User-Agent", userAgent)
                .header("Content-Type", "application/json")
                .header("Accept", "*/*")
                .header("X-YouTube-Client-Name", headerClientName)
                .header("X-YouTube-Client-Version", headerClientVersion)

            if (isWebClient) {
                reqBuilder.header("Origin", "https://www.youtube.com")
                reqBuilder.header("Referer", "https://www.youtube.com/")
            }

            val newReq = reqBuilder.build()
            val response = chain.proceed(newReq)
            if (!response.isSuccessful) {
                val errBody = response.peekBody(1024).string()
                Log.e("YtMainApi", "HTTP ${response.code} error for ${newReq.url}: $errBody")
            }
            response
        }
        .build()

    return Retrofit.Builder()
        .baseUrl("https://www.youtube.com/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(YtMainApi::class.java)
}

// --- Invidious API ---

interface InvidiousApi {
    @GET("api/v1/videos/{id}")
    suspend fun getVideo(@Path("id") id: String): InvidiousVideoResponse
}

fun buildInvidiousApi(baseUrl: String): InvidiousApi {
    val gson = GsonBuilder().setLenient().create()
    val client = getUnsafeOkHttpClientBuilder()
        .connectTimeout(2, TimeUnit.SECONDS)
        .readTimeout(3, TimeUnit.SECONDS)
        .build()

    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(InvidiousApi::class.java)
}

// --- Piped API ---

data class PipedStreamResponse(
    val title: String? = null,
    val uploader: String? = null,
    val audioStreams: List<PipedAudioStream>? = emptyList()
)

data class PipedAudioStream(
    val url: String? = null,
    val bitrate: Long? = null,
    val mimeType: String? = null,
    val format: String? = null
)

interface PipedApi {
    @GET("streams/{id}")
    suspend fun getStreams(@Path("id") id: String): PipedStreamResponse
}

fun buildPipedApi(baseUrl: String): PipedApi {
    val gson = GsonBuilder().setLenient().create()
    val client = getUnsafeOkHttpClientBuilder()
        .connectTimeout(2, TimeUnit.SECONDS)
        .readTimeout(3, TimeUnit.SECONDS)
        .build()

    return Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(PipedApi::class.java)
}

// --- Cobalt API ---

data class CobaltRequest(
    val url: String,
    val downloadMode: String = "audio",
    val audioFormat: String = "mp3"
)

data class CobaltResponse(
    val url: String? = null,
    val status: String? = null
)

interface CobaltApi {
    @POST("https://api.cobalt.tools/")
    suspend fun getStream(@Body request: CobaltRequest): CobaltResponse
}

fun buildCobaltApi(): CobaltApi {
    val gson = GsonBuilder().setLenient().create()
    val client = getUnsafeOkHttpClientBuilder()
        .connectTimeout(3, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val req = chain.request().newBuilder()
                .header("Accept", "application/json")
                .header("Content-Type", "application/json")
                .build()
            chain.proceed(req)
        }
        .build()

    return Retrofit.Builder()
        .baseUrl("https://api.cobalt.tools/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(CobaltApi::class.java)
}
