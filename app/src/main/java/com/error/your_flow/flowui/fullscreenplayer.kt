package com.error.your_flow.flowui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.error.your_flow.data.formatTime
import com.error.your_flow.playback.Playerviewmodel

@Composable
fun FullPlayer(vm: Playerviewmodel= viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    var dragging by remember { mutableStateOf<Float?>(null) }
    val primary = MaterialTheme.colorScheme.primary
    val plain = MaterialTheme.colorScheme.onSurface
    val shown = dragging?: s.progress
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment=Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model=s.artworkUrl,
            contentDescription =  null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(20.dp))
        )
        Spacer(Modifier.height(24.dp))
        Text(
            s.artist, style= MaterialTheme.typography.headlineSmall,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Text(
            s.artist, style= MaterialTheme.typography.bodyLarge,
            color= MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Slider(
            value=shown,
            onValueChange = {dragging=it},
            onValueChangeFinished = {
                dragging?.let {vm.seekToFraction(it)}
                dragging= null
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
            IconButton(onClick = {vm.toggleShuffle()}) {
                Icon(Icons.Default.Shuffle, "Shuffle", tint = if (s.shuffle) primary else plain)
            }
            IconButton(onClick = {vm.previous()}, enabled = s.hasPrevious) {
                Icon(Icons.Default.SkipPrevious,"Previous", Modifier.size(36.dp) )
            }
            FilledIconButton(onClick = {vm.togglePlay()}, modifier = Modifier.size(72.dp)) {
                Icon(
                    if (s.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    "Play or Pause", Modifier.size(40.dp)
                )
            }
            IconButton(onClick = {vm.next()}, enabled = s.hasNext) {
                Icon(Icons.Default.SkipNext, "Next", Modifier.size(36.dp))
            }
            IconButton(onClick =  {vm.cycleRepeat()}) {
                Icon(
                    if (s.repeatMode == Player.REPEAT_MODE_ONE) Icons.Default.RepeatOne
                    else Icons.Default.Repeat,
                    "Repeat",
                    tint = if (s.repeatMode != Player.REPEAT_MODE_OFF) primary else plain
                )
            }
        }
    }
}