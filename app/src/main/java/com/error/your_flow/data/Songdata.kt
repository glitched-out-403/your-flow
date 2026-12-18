 package com.error.your_flow.data

data class `song-data`(
    val id: String,
    val title: String,
    val artist: String,
    val album: String? = null,
    val artworkUrl: String? = null,
    val durationMs: Long = 0L,
    val streamUrl: String? = null
)

typealias Song = `song-data`

data class Album(
    val id: String,
    val title: String,
    val artist: String,
    val artworkUrl: String?
)

fun formatTime(ms: Long): String{
    val total = ms / 1000
    return "%d:%02d".format(total / 60, total % 60)
}