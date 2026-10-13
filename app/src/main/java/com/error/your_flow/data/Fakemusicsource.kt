package com.error.your_flow.data

class Fakemusicsource : musicsource {
    private val base = "https://audio.ngfiles.com/1619000/1619519_Sobrepulse---Close-to-me.mp3?f1789016498"

    private fun song(n: Int) = `song-data`(
        id = "demo/$n",
        title = "Close to me $n",
        artist = "Sabrepulse",
        album = "Demo Album",
        artworkUrl = "https://preview.redd.it/for-a-playlist-what-are-you-guys-favorite-jsab-songs-mines-v0-l11kn7v2n1hd1.jpeg?auto=webp&s=23544c7fb37bc1bdaaa51b3e58aebd6b69ba4857",
        streamUrl = "$base$n.mp3"

    )

    override suspend fun search(query: String): List<Album> = listOf(
        Album("demo", "Demo Album", "Sabrepulse", "https://preview.redd.it/for-a-playlist-what-are-you-guys-favorite-jsab-songs-mines-v0-l11kn7v2n1hd1.jpeg?auto=webp&s=23544c7fb37bc1bdaaa51b3e58aebd6b69ba4857")
    )

    override suspend fun tracks(albumId: String): List<`song-data`> = (1..5).map { song(it) }
}