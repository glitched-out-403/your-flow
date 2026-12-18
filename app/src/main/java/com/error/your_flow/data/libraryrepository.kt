package com.error.your_flow.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LibraryRepository(private val dao: LibraryDao) {
    val liked: Flow<List<Song>> = dao.liked().map { list -> list.map { it.toSong() } }
    val recent: Flow<List<Song>> = dao.recent().map { list -> list.map { it.toSong() } }
    val playlists: Flow<List<PlaylistEntity>> = dao.playlists()
    fun isLiked(id: String): Flow<Boolean> = dao.isLiked(id).map { it == true }
    fun playlistSongs(pid: Long): Flow<List<Song>> =
        dao.playlistSongs(pid).map { list -> list.map { it.toSong() } }
    suspend fun toggleLike(song: Song) {
        dao.insertIfMissing(song.toEntity())
        val now = dao.likedNow(song.id) == true
        dao.setLiked(song.id, !now, if (!now) System.currentTimeMillis() else null)
    }
    suspend fun createPlaylist(name: String): Long =
        dao.createPlaylist(PlaylistEntity(name=name.trim()))
    suspend fun addToPlaylist(pid: Long, song: Song) {
        dao.insertIfMissing(song.toEntity())
        dao.addToPlaylist(PlaylistSong(pid, song.id, dao.nextPosition(pid)))
    }
    suspend fun removeFromPlaylist(pid: Long, songId: String) =
        dao.removeFromPlaylist(pid,songId)
    suspend fun deletePlaylist(id: Long) {
        dao.clearPlaylist(id)
        dao.deletePlaylist(id)
    }
    suspend fun logPlay(song: Song) {
        dao.insertIfMissing(song.toEntity())
        dao.addHistory(HistoryEntry(songId = song.id, playedAt = System.currentTimeMillis()))
    }
}