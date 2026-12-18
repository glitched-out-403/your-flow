package com.error.your_flow.data

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response
import java.util.concurrent.TimeUnit

class NewPipeDownloader private constructor() : Downloader() {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    override fun execute(request: Request): Response {
        val httpMethod = request.httpMethod()
        val url = request.url()
        val dataToSend = request.dataToSend()

        val headersBuilder = okhttp3.Headers.Builder()
        request.headers().forEach { (name, values) ->
            values.forEach { value ->
                headersBuilder.add(name, value)
            }
        }
        if (request.headers()["User-Agent"].isNullOrEmpty()) {
            headersBuilder.add(
                "User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36"
            )
        }

        val requestBody = if (dataToSend != null && dataToSend.isNotEmpty()) {
            val contentType = request.headers()["Content-Type"]?.firstOrNull() ?: "application/json; charset=utf-8"
            dataToSend.toRequestBody(contentType.toMediaTypeOrNull())
        } else if (httpMethod == "POST") {
            "".toRequestBody(null)
        } else null

        val okHttpRequest = okhttp3.Request.Builder()
            .url(url)
            .headers(headersBuilder.build())
            .method(httpMethod, requestBody)
            .build()

        val okHttpResponse = client.newCall(okHttpRequest).execute()
        val responseCode = okHttpResponse.code
        val responseMessage = okHttpResponse.message
        val responseBody = okHttpResponse.body?.string() ?: ""

        val responseHeaders = mutableMapOf<String, List<String>>()
        okHttpResponse.headers.toMultimap().forEach { (k, v) ->
            if (k != null) {
                responseHeaders[k] = v
            }
        }

        return Response(
            responseCode,
            responseMessage,
            responseHeaders,
            responseBody,
            url
        )
    }

    companion object {
        @Volatile
        private var instance: NewPipeDownloader? = null

        fun getInstance(): NewPipeDownloader {
            return instance ?: synchronized(this) {
                instance ?: NewPipeDownloader().also { instance = it }
            }
        }
    }
}
