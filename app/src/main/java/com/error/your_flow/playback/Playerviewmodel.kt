package com.error.your_flow.playback

import androidx.lifecycle.ViewModel
import com.error.your_flow.playback.AppGraph
import com.error.your_flow.data.`song-data`
import com.error.your_flow.playback.PlayerState
import kotlinx.coroutines.flow.StateFlow

class Playerviewmodel : ViewModel() {
    private val conn = AppGraph.player
    val state: StateFlow<PlayerState> = conn.state
    fun play(songs: List<`song-data`>, index: Int) = conn.play(songs, index)
    fun togglePlay() = conn.togglePlay()
    fun next() = conn.next()
    fun previous() = conn.previous()
    fun seekTo(ms: Long) = conn.seekTo(ms)
    fun seekToFraction(f: Float) = conn.seekTo((f * conn.state.value.durationMs).toLong())
    fun toggleShuffle() = conn.toggleShuffle()
    fun cycleRepeat() = conn.cycleRepeat()
    fun playQueueIndex(i: Int)= conn.playQueueIndex(i)
    fun addToQueue(song: `song-data`) = conn.addToQueue(song)
    fun playNext(song: `song-data`) = conn.playNext(song)
}