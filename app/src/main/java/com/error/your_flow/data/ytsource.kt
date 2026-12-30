package com.error.your_flow.data

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import org.schabi.newpipe.extractor.NewPipe
import org.schabi.newpipe.extractor.Page
import org.schabi.newpipe.extractor.ServiceList
import org.schabi.newpipe.extractor.stream.DeliveryMethod
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem

class YoutubeSource : musicsource {

    init {
        NewPipe.init(NewPipeDownloader.getInstance())
    }

    override suspend fun search(query: String): List<Album> = withContext(Dispatchers.IO) {
        // Run both searches at the same time. Raise maxPages for more results (slower).
        val songs = async { searchCategory(query, "music_songs", maxPages = 3) }
        val videos = async { searchCategory(query, "music_videos", maxPages = 1) }

        val songResult = songs.await()
        val videoResult = videos.await()

        val all = (songResult.getOrDefault(emptyList()) + videoResult.getOrDefault(emptyList()))
            .distinctBy { it.id }

        if (all.isEmpty()) {
            // Report a real failure; otherwise there were simply no matches
            (songResult.exceptionOrNull() ?: videoResult.exceptionOrNull())?.let { throw it }
        }
        all
    }

    private fun searchCategory(query: String, filter: String, maxPages: Int): Result<List<Album>> {
        val results = mutableListOf<Album>()
        return try {
            val extractor = ServiceList.YouTube.getSearchExtractor(query, listOf(filter), "")
            extractor.fetchPage()

            var page = extractor.initialPage
            var loaded = 1
            while (true) {
                results += page.items.filterIsInstance<StreamInfoItem>().map { toAlbum(it) }
                val next = page.nextPage
                if (loaded >= maxPages || !Page.isValid(next)) break
                page = extractor.getPage(next)
                loaded++
            }
            Result.success(results)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            Log.w("YoutubeSource", "Search failed for $filter", e)
            // Keep any pages that did load
            if (results.isEmpty()) Result.failure(e) else Result.success(results)
        }
    }

    private fun toAlbum(item: StreamInfoItem): Album {
        val videoId = ServiceList.YouTube.streamLHFactory.getId(item.url)
        val artwork = item.thumbnails.maxByOrNull { it.height }?.url
            ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"

        return Album(
            id = videoId,
            title = item.name,
            artist = item.uploaderName ?: "YouTube Music",
            artworkUrl = artwork.replace(Regex("=w\\d+-h\\d+"), "=w512-h512")
        )
    }

    override suspend fun tracks(albumId: String): List<`song-data`> = withContext(Dispatchers.IO) {
        val videoId = albumId.substringAfter("v=").substringBefore("&")

        val info = StreamInfo.getInfo(
            ServiceList.YouTube, "https://www.youtube.com/watch?v=$videoId"
        )
        val streamUrl = info.audioStreams
            .filter { it.isUrl && it.deliveryMethod == DeliveryMethod.PROGRESSIVE_HTTP }
            .maxByOrNull { it.averageBitrate }
            ?.content
            ?: throw Exception("No playable audio stream for this track.")

        listOf(
            `song-data`(
                id = videoId,
                title = info.name,
                artist = info.uploaderName ?: "YouTube Music",
                album = "YouTube Music",
                artworkUrl = info.thumbnails.maxByOrNull { it.height }?.url
                    ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
                durationMs = info.duration * 1000L,
                streamUrl = streamUrl
            )
        )
    }
}