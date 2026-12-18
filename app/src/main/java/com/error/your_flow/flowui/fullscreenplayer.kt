package com.error.your_flow.flowui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.error.your_flow.data.formatTime
import com.error.your_flow.playback.Playerviewmodel

@Composable
fun FullPlayer(vm: Playerviewmodel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    var dragging by remember { mutableStateOf<Float?>(null) }
    val primary = MaterialTheme.colorScheme.primary
    val plain = MaterialTheme.colorScheme.onSurface
    val shown = dragging ?: s.progress
    var showLyrics by remember { mutableStateOf(false) }
    var showartistinfo by remember { mutableStateOf(false) }

    if (showartistinfo) {
        artistinfo(onback = { showartistinfo = false })
    } else {
        if (showLyrics) {
            lyricsscreen(onBack = { showLyrics = false })
        } else {
            Box(Modifier.fillMaxSize()) {
                AnimatedContent(
                    s.artworkUrl,
                    transitionSpec = { fadeIn(tween(600)) togetherWith fadeOut(tween(600)) },
                    label = "bg"
                ) { url ->
                    AsyncImage(
                        url,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .blur(48.dp, BlurredEdgeTreatment.Unbounded),
                        contentScale = ContentScale.Crop
                    )
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(0f),
                                    Color.Black.copy(0f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SpinningCover(
                        model = s.artworkUrl,
                        isPlaying = s.isPlaying,
                        modifier = Modifier.aspectRatio(1f)
                    )
                    Spacer(Modifier.height(120.dp))
                    Text(
                        text = s.title,
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        s.artist,
                        modifier = Modifier.clickable { showartistinfo = true },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    Slider(
                        value = shown,
                        onValueChange = { dragging = it },
                        onValueChangeFinished = {
                            dragging?.let { vm.seekToFraction(it) }
                            dragging = null
                        }
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatTime((shown * s.durationMs).toLong()))
                        Text(formatTime(s.durationMs))
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(onClick = { vm.toggleShuffle() }) {
                            Icon(
                                Icons.Default.Shuffle,
                                contentDescription = "Shuffle",
                                tint = if (s.shuffle) primary else plain
                            )
                        }
                        IconButton(onClick = { vm.previous() }, enabled = s.hasPrevious) {
                            Icon(
                                Icons.Default.SkipPrevious,
                                contentDescription = "Previous",
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        FilledIconButton(
                            onClick = { vm.togglePlay() },
                            modifier = Modifier.size(72.dp)
                        ) {
                            Icon(
                                if (s.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play or Pause",
                                modifier = Modifier.size(40.dp)
                            )
                        }
                        IconButton(onClick = { vm.next() }, enabled = s.hasNext) {
                            Icon(
                                Icons.Default.SkipNext,
                                contentDescription = "Next",
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        IconButton(onClick = { vm.cycleRepeat() }) {
                            Icon(
                                if (s.repeatMode == Player.REPEAT_MODE_ONE) Icons.Default.RepeatOne
                                else Icons.Default.Repeat,
                                contentDescription = "Repeat",
                                tint = if (s.repeatMode != Player.REPEAT_MODE_OFF) primary else plain
                            )
                        }
                        IconButton(onClick = { showLyrics = true }) {
                            Icon(
                                imageVector = Icons.Default.Lyrics,
                                contentDescription = "Lyrics",
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
