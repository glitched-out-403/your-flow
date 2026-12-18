package com.error.your_flow.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.error.your_flow.data.`song-data`
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlayerState(
    val mediaId: String? = null,
    val title: String="",
    val artist: String="",
    val artworkUrl: String? = null,
    val isPlaying: Boolean = false,
    val durationMs: Long=0,
    val positionMs: Long=0,
    val shuffle: Boolean=false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val hasNext: Boolean=false,
    val hasPrevious: Boolean=false,
    val queue: List<MediaItem> = emptyList(),
    val currentIndex: Int=0
) {
    val progress: Float
        get() = if (durationMs > 0) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val hasMedia: Boolean
        get() = mediaId != null
}

fun `song-data`.toMediaItem(): MediaItem = MediaItem.Builder()
    .setMediaId(id)
    .setUri(streamUrl)
    .setMediaMetadata(
        MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artist)
            .setAlbumTitle(album)
            .setArtworkUri(artworkUrl?.let { Uri.parse(it) })
            .build()
    )
    .build()

class PlayerConnection(private val ctx: Context) {
    private var controller: MediaController? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()
    var onSongStarted: ((`song-data`) -> Unit)? = null
    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) {
            push()
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val item = mediaItem ?: return
            val md = item.mediaMetadata
            onSongStarted?.invoke(
                `song-data`(
                    id = item.mediaId,
                    title = md.title?.toString().orEmpty(),
                    artist = md.artist?.toString().orEmpty(),
                    album = md.albumTitle?.toString(),
                    artworkUrl = md.artworkUri?.toString(),
                    durationMs = 0L,
                    streamUrl = item.localConfiguration?.uri?.toString()
                )
            )
        }
    }

    init {
        val token = SessionToken(ctx, ComponentName(ctx, PBService::class.java))
        val future = MediaController.Builder(ctx, token).buildAsync()
        future.addListener({
            controller = future.get().also { it.addListener(listener) }
            push()
        }, ContextCompat.getMainExecutor(ctx))
        scope.launch {
            while (true) {
                delay(500)
                if (_state.value.isPlaying) push()
            }
        }
    }


    fun push() {
        val c = controller ?: return
        val md = c.mediaMetadata
        _state.value = PlayerState(
            mediaId = c.currentMediaItem?.mediaId,
            title = md.title?.toString().orEmpty(),
            artist = md.artist?.toString().orEmpty(),
            artworkUrl = md.artworkUri?.toString(),
            isPlaying = c.isPlaying,
            durationMs = c.duration.coerceAtLeast(0L),
            positionMs = c.currentPosition.coerceAtLeast(0L),
            shuffle = c.shuffleModeEnabled,
            repeatMode = c.repeatMode,
            hasNext = c.hasNextMediaItem(),
            hasPrevious = c.hasPreviousMediaItem(),
            queue = List(c.mediaItemCount) { c.getMediaItemAt(it) },
            currentIndex = c.currentMediaItemIndex
        )
    }

    fun play(songs: List<`song-data`>, startIndex: Int) {
        val c = controller ?: run { android.util.Log.e("MyMusic", "controller is NULL"); return }
        c.setMediaItems(songs.map { it.toMediaItem() }, startIndex, 0L)
        c.prepare()
        c.play()
    }

    fun togglePlay() {
        val c = controller ?: return
        if (c.isPlaying) c.pause() else c.play()
    }

    fun next() {
        controller?.seekToNextMediaItem()
    }

    fun previous() {
        controller?.seekToPreviousMediaItem()
    }

    fun seekTo(ms: Long) {
        controller?.seekTo(ms)
    }

    fun toggleShuffle() {
        val c=controller?: return
        c.shuffleModeEnabled= !c.shuffleModeEnabled
    }
    
    fun cycleRepeat() {
        val c=controller ?: return
        c.repeatMode=when (c.repeatMode) {
            Player.REPEAT_MODE_OFF-> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL-> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
    }
    
    fun playQueueIndex(i: Int) {
        val c= controller ?: return
        c.seekToDefaultPosition(i)
        c.play()
    }
    
    fun addToQueue(song:`song-data`) {controller?.addMediaItem(song.toMediaItem())}
    
    fun playNext(song: `song-data`) {
        val c= controller ?: return
        c.addMediaItem(c.currentMediaItemIndex + 1, song.toMediaItem())
    }


}