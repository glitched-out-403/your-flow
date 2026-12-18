package com.error.your_flow.flowui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.error.your_flow.playback.AppGraph
import com.error.your_flow.data.PlaylistEntity
import com.error.your_flow.data.Song
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel: ViewModel() {
    private val repo = AppGraph.library
    val liked: StateFlow<List<Song>> =
        repo.liked.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val recent: StateFlow<List<Song>> =
        repo.recent.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val playlists: StateFlow<List<PlaylistEntity>> =
        repo.playlists.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun isLiked(id: String): Flow<Boolean> = repo.isLiked(id)
    fun playlistSongs(pid: Long): Flow<List<Song>> = repo.playlistSongs(pid)
    fun toggleLike(song: Song) {
        viewModelScope.launch { repo.toggleLike(song) }
    }
    fun create(name: String) {
        viewModelScope.launch { if (name.isNotBlank()) repo.createPlaylist(name) }
    }
    fun addToPlaylist(pid: Long, song: Song) {
        viewModelScope.launch { repo.addToPlaylist(pid,song) }
    }
    fun deletePlaylist(pid: Long) {
        viewModelScope.launch { repo.deletePlaylist(pid) }
    }
}