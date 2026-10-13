package com.error.your_flow.data

interface musicsource {
    suspend fun search(query: String): List<Album>
    suspend fun tracks(albumId: String): List<`song-data`>
}