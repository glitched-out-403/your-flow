package com.error.your_flow.flowui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.error.your_flow.playback.Playerviewmodel

@Composable
fun Miniplayer(onOpen: () -> Unit, vm: Playerviewmodel=viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    if (!s.hasMedia) return

    Surface(
        tonalElevation = 3.dp,
        modifier=Modifier.fillMaxWidth().clickable(onClick = onOpen)
    ) {
        Column {
            Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model=s.artworkUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(6.dp))
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        s.title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style= MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        s.artist, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style= MaterialTheme.typography.bodySmall
                    )
                }
                IconButton(onClick = {vm.previous()}, enabled = s.hasPrevious) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous")
                }

                IconButton(onClick = {vm.togglePlay()}) {
                    Icon(
                        if (s.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (s.isPlaying) "Pause" else "Play"
                    )
                }
                IconButton(onClick = {vm.next()}, enabled=s.hasNext) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next")
                }

            }
            LinearProgressIndicator(
                progress = {s.progress},
                modifier=Modifier.fillMaxWidth()
            )
        }
    }
}