package com.error.your_flow.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.stream.StreamInfoItem

class YoutubeSource(
    private val innertubeApi: InnertubeApi = buildInnertubeApi(),
    private val cobaltApi: CobaltApi = buildCobaltApi(),
    private val pipedApi: PipedApi = buildPipedApi(),
    private val invidiousApi: ytapi = buildytapi()
) : musicsource {

    init {
        try {
            NewPipe.init(NewPipeDownloader.getInstance())
        } catch (_: Exception) {
            // Already initialized
        }
    }

    override suspend fun search(query: String): List<Album> = withContext(Dispatchers.IO) {
        var lastException: Exception? = null

        // 1. Try Official YouTube Music InnerTube Search API (like Metrolist/ViMusic)
        try {
            val res = innertubeApi.search(
                request = InnertubeSearchRequest(
                    context = InnertubeContext(
                        client = InnertubeClient(clientName = "WEB_REMIX", clientVersion = "1.20240101.01.00")
                    ),
                    query = query
                ),
                clientNameHeader = "67",
                clientVersionHeader = "1.20240101.01.00"
            )

            val albums = mutableListOf<Album>()
            val contents = res.contents?.tabbedSearchResultsRenderer?.tabs?.firstOrNull()
                ?.tabRenderer?.content?.sectionListRenderer?.contents

            contents?.forEach { section ->
                section.musicShelfRenderer?.contents?.forEach { item ->
                    val responsive = item.musicResponsiveListItemRenderer
                    val twoRow = item.musicTwoRowItemRenderer

                    if (responsive != null) {
                        val title = responsive.flexColumns?.firstOrNull()
                            ?.musicResponsiveListItemFlexColumnRenderer?.text?.getText()
                        val artist = responsive.flexColumns?.getOrNull(1)
                            ?.musicResponsiveListItemFlexColumnRenderer?.text?.getText()
                        val videoId = responsive.navigationEndpoint?.watchEndpoint?.videoId
                            ?: responsive.flexColumns?.firstOrNull()?.musicResponsiveListItemFlexColumnRenderer?.text?.runs?.firstOrNull()?.navigationEndpoint?.watchEndpoint?.videoId

                        val thumb = responsive.thumbnail?.musicThumbnailRenderer?.thumbnail?.thumbnails?.lastOrNull()?.url
                            ?: responsive.thumbnail?.croppedSquareThumbnailRenderer?.thumbnail?.thumbnails?.lastOrNull()?.url
                            ?: videoId?.let { "https://i.ytimg.com/vi/$it/hqdefault.jpg" }

                        if (!videoId.isNullOrEmpty() && !title.isNullOrEmpty()) {
                            albums.add(
                                Album(
                                    id = videoId,
                                    title = title,
                                    artist = artist ?: "Unknown Artist",
                                    artworkUrl = thumb ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
                                )
                            )
                        }
                    } else if (twoRow != null) {
                        val title = twoRow.title?.getText()
                        val artist = twoRow.subtitle?.getText()
                        val videoId = twoRow.navigationEndpoint?.watchEndpoint?.videoId

                        val thumb = twoRow.thumbnailRenderer?.musicThumbnailRenderer?.thumbnail?.thumbnails?.lastOrNull()?.url
                            ?: twoRow.thumbnailRenderer?.croppedSquareThumbnailRenderer?.thumbnail?.thumbnails?.lastOrNull()?.url
                            ?: videoId?.let { "https://i.ytimg.com/vi/$it/hqdefault.jpg" }

                        if (!videoId.isNullOrEmpty() && !title.isNullOrEmpty()) {
                            albums.add(
                                Album(
                                    id = videoId,
                                    title = title,
                                    artist = artist ?: "Unknown Artist",
                                    artworkUrl = thumb ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
                                )
                            )
                        }
                    }
                }
            }

            if (albums.isNotEmpty()) return@withContext albums
        } catch (e: Exception) {
            Log.w("YoutubeSource", "Official InnerTube YTM search failed, trying Piped...", e)
            lastException = e
        }

        // 2. Try Piped API YouTube Music search
        try {
            val pipedRes = pipedApi.search(query, filter = "music_songs")
            val albums = pipedRes.items?.mapNotNull { item ->
                val videoId = item.url?.substringAfter("v=", "")?.substringBefore("&")?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                Album(
                    id = videoId,
                    title = item.title ?: "Unknown Title",
                    artist = item.uploaderName ?: "Unknown Artist",
                    artworkUrl = item.thumbnail ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
                )
            } ?: emptyList()

            if (albums.isNotEmpty()) return@withContext albums
        } catch (e: Exception) {
            Log.w("YoutubeSource", "Piped YTM search failed, trying Invidious...", e)
            lastException = e
        }

        // 3. Try Invidious search
        try {
            val results = invidiousApi.search(query, type = "video")
            val albums = results.mapNotNull { item ->
                val videoId = item.videoId ?: return@mapNotNull null
                val artwork = item.videoThumbnails?.firstOrNull { it.quality == "medium" || it.quality == "high" }?.url
                    ?: item.videoThumbnails?.firstOrNull()?.url
                    ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"

                Album(
                    id = videoId,
                    title = item.title ?: "Unknown Title",
                    artist = item.author ?: "Unknown Artist",
                    artworkUrl = artwork
                )
            }
            if (albums.isNotEmpty()) return@withContext albums
        } catch (e: Exception) {
            Log.w("YoutubeSource", "Invidious search failed, trying NewPipe...", e)
            lastException = e
        }

        // 4. Try NewPipe Extractor
        try {
            val service = ServiceList.YouTube
            val searchExtractor = service.getSearchExtractor(
                query,
                listOf("music_songs"),
                ""
            )
            searchExtractor.fetchPage()

            val items = searchExtractor.initialPage.items
            val albums = items.filterIsInstance<StreamInfoItem>().mapNotNull { item ->
                val videoId = item.url.substringAfter("v=", "").substringBefore("&").takeIf { it.isNotEmpty() } ?: return@mapNotNull null
                val artwork = item.thumbnails.firstOrNull()?.url ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
                Album(
                    id = videoId,
                    title = item.name ?: "Unknown Title",
                    artist = item.uploaderName ?: "Unknown Artist",
                    artworkUrl = artwork
                )
            }

            if (albums.isNotEmpty()) return@withContext albums
        } catch (e: Exception) {
            Log.w("YoutubeSource", "NewPipe Extractor search failed", e)
            lastException = e
        }

        throw lastException ?: Exception("Could not fetch YouTube Music results")
    }

    override suspend fun tracks(albumId: String): List<`song-data`> = withContext(Dispatchers.IO) {
        var lastException: Exception? = null
        val cleanVideoId = albumId.substringAfter("v=", "").substringBefore("&").ifEmpty { albumId }

        // 1. Try Official YouTube InnerTube API (TVHTML5_SIMPLY_EMBEDDED_PLAYER - Client ID 85)
        val innertubePresets = listOf(
            Triple("TVHTML5_SIMPLY_EMBEDDED_PLAYER", "2.0", "85"),
            Triple("TVHTML5", "7.20230405.08.01", "7")
        )

        for ((name, version, idHeader) in innertubePresets) {
            try {
                val playerRes = innertubeApi.getPlayer(
                    request = InnertubePlayerRequest(
                        context = InnertubeContext(client = InnertubeClient(clientName = name, clientVersion = version)),
                        videoId = cleanVideoId,
                        contentCheckOk = true,
                        racyCheckOk = true
                    ),
                    clientNameHeader = idHeader,
                    clientVersionHeader = version
                )
                val details = playerRes.videoDetails
                val formats = playerRes.streamingData?.adaptiveFormats ?: emptyList()
                val audioFormats = formats.filter { 
                    (it.mimeType?.startsWith("audio") == true || it.getAudioUrl() != null) && 
                    !it.getAudioUrl().isNullOrEmpty() 
                }
                val bestAudio = audioFormats.maxByOrNull { it.bitrate ?: 0L }
                    ?: formats.firstOrNull { !it.getAudioUrl().isNullOrEmpty() }

                val streamUrl = bestAudio?.getAudioUrl()
                if (!streamUrl.isNullOrEmpty()) {
                    return@withContext listOf(
                        `song-data`(
                            id = cleanVideoId,
                            title = details?.title ?: "No Title",
                            artist = details?.author ?: "No Artist",
                            album = "YouTube Music",
                            artworkUrl = "https://i.ytimg.com/vi/$cleanVideoId/hqdefault.jpg",
                            durationMs = (details?.lengthSeconds?.toLongOrNull() ?: 0L) * 1000L,
                            streamUrl = streamUrl
                        )
                    )
                }
            } catch (e: Exception) {
                Log.w("YoutubeSource", "InnerTube client $name failed...", e)
                lastException = e
            }
        }

        // 2. Try Piped API Audio Stream
        try {
            val pipedVideo = pipedApi.getStream(cleanVideoId)
            val audioStream = pipedVideo.audioStreams?.maxByOrNull { it.bitrate ?: 0L }
                ?: pipedVideo.audioStreams?.firstOrNull()

            val streamUrl = audioStream?.url
            if (!streamUrl.isNullOrEmpty()) {
                val artwork = "https://i.ytimg.com/vi/$cleanVideoId/hqdefault.jpg"
                return@withContext listOf(
                    `song-data`(
                        id = cleanVideoId,
                        title = pipedVideo.title ?: "YouTube Track",
                        artist = pipedVideo.uploader ?: "YouTube Music",
                        album = "YouTube Music",
                        artworkUrl = artwork,
                        durationMs = 0L,
                        streamUrl = streamUrl
                    )
                )
            }
        } catch (e: Exception) {
            Log.w("YoutubeSource", "Piped stream fetch failed, trying Invidious...", e)
            lastException = e
        }

        // 3. Try Invidious API Audio Stream
        try {
            val video = invidiousApi.getStream(cleanVideoId)
            val audioFormats = video.adaptiveFormats?.filter { 
                it.type?.contains("audio", ignoreCase = true) == true ||
                it.container == "m4a" || it.container == "webm"
            } ?: emptyList()

            val bestAudio = audioFormats.maxByOrNull { it.bitrate?.toIntOrNull() ?: 0 }
                ?: video.formatStreams?.lastOrNull()
                ?: video.adaptiveFormats?.firstOrNull()

            val streamUrl = bestAudio?.url
            if (!streamUrl.isNullOrEmpty()) {
                val artwork = "https://i.ytimg.com/vi/$cleanVideoId/hqdefault.jpg"
                return@withContext listOf(
                    `song-data`(
                        id = cleanVideoId,
                        title = video.title ?: "YouTube Track",
                        artist = video.author ?: "YouTube Music",
                        album = "YouTube Music",
                        artworkUrl = artwork,
                        durationMs = video.lengthSeconds * 1000L,
                        streamUrl = streamUrl
                    )
                )
            }
        } catch (e: Exception) {
            Log.w("YoutubeSource", "Invidious stream fetch failed...", e)
            lastException = e
        }

        throw lastException ?: Exception("Could not fetch YouTube Music stream")
    }
}
