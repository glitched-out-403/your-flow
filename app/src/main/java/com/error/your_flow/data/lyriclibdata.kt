package com.error.your_flow.data

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.annotations.ApiStatus
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import kotlinx.coroutines.delay

data class Lrclibresult(
    val plainLyrics: String? = null,
    val syncedLyrics: String? = null
)

interface LrcLibApi {
    @GET("api/get")
    suspend fun get(
        @Query("artist_name") artist: String,
        @Query("track_name") title: String,
        @Query("album_name") album: String? = null,
        @Query("duration") seconds: Int? = null
    ): Lrclibresult
    @GET("api/search")
    suspend fun search(
        @Query("q") query: String
    ): List<Lrclibresult>
}

object LrcLibClient {
    val api: LrcLibApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://lrclib.net/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LrcLibApi::class.java)
    }

    suspend fun fetchLyrics(artist: String, title: String, durationMs: Long = 0, onStatus: (String)-> Unit ={}): Lrclibresult? {
        val cleanTitle=title.replace(Regex("""\(.*?\)|\[.*?\]"""), "").trim()
        onStatus("Trying for the Exact match...")
        delay(500L)
        try {
            val seconds = if (durationMs > 0) (durationMs / 1000).toInt() else null
            api.get(artist = artist.trim(), title = title.trim(), seconds = seconds)
        } catch (e: Exception) {
        }
        onStatus("Trying for Lyrics without a duration...")
        delay(500L)
        try {
            val res=api.get(artist=artist.trim(), title=title.trim())
            if (!res.syncedLyrics.isNullOrBlank() || !res.plainLyrics.isNullOrBlank()) return res
        } catch (_: Exception) {}
        onStatus("Trying with a Clean Title and Artist...")
        delay(500L)
        try{
            val searchResults=api.search(query = "$cleanTitle $artist".trim())
            val match = searchResults.firstOrNull{!it.syncedLyrics.isNullOrBlank() || !it.plainLyrics.isNullOrBlank()}
            if (match != null) return match
        } catch (_: Exception) {}
        onStatus("Trying with only the title! Last Chance!!")
        delay(500L)
        try{
            val targetQuery=if (cleanTitle.isNotBlank()) cleanTitle else title.trim()
            val searchResults = api.search(query = targetQuery)
            val match = searchResults.firstOrNull { !it.syncedLyrics.isNullOrBlank() || !it.plainLyrics.isNullOrBlank() }
        } catch (_: Exception) {}
        return null
    }
}

data class LrcLine(val timeMs: Long, val text: String)

private val LRC = Regex("""\[(\d+):(\d+)(?:[.:](\d+))?](.*)""")

fun parseLrc(lrc: String): List<LrcLine> = lrc.lines().mapNotNull { raw ->
    val m = LRC.matchEntire(raw.trim()) ?: return@mapNotNull null
    val (min, sec, frac, text) = m.destructured
    val fracMs = when (frac.length) {
        0 -> 0L
        1 -> frac.toLong() * 100
        2 -> frac.toLong() * 10
        else -> frac.take(3).toLong()
    }
    val totalMs = (min.toLong() * 60 + sec.toLong()) * 1000 + fracMs
    LrcLine(timeMs = totalMs, text = text.trim())
}.sortedBy { it.timeMs }

@Composable
fun LyricsView(
    lines: List<LrcLine>,
    positionMs: Long,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val current = lines.indexOfLast { it.timeMs <= positionMs }.coerceAtLeast(0)
    val listState = rememberLazyListState()

    LaunchedEffect(current) {
        if (lines.isNotEmpty()) {
            listState.animateScrollToItem((current - 2).coerceAtLeast(0))
        }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(vertical = 120.dp),
        modifier = modifier
    ) {
        itemsIndexed(lines) { i, line ->
            Text(
                text = line.text.ifBlank { ". . ." },
                style = MaterialTheme.typography.titleLarge,
                color = if (i == current) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSeek(line.timeMs) }
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            )
        }
    }
}
