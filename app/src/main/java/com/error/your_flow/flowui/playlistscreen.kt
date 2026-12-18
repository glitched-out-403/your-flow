package com.error.your_flow.flowui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.error.your_flow.playback.Playerviewmodel

@Composable
fun PlaylistScreen(
    playlistId: Long,
    onBack: () -> Unit,
    vm: LibraryViewModel = viewModel(),
    player: Playerviewmodel = viewModel()
) {
    val flow = remember(playlistId) { vm.playlistSongs(playlistId) }
    val songs by flow.collectAsStateWithLifecycle(initialValue = emptyList())
    var isMenuOpen by remember { mutableStateOf(false) }
    val screenBlur by animateDpAsState(if (isMenuOpen) 16.dp else 0.dp, label = "screenBlur")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .blur(screenBlur)
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { vm.deletePlaylist(playlistId); onBack() }) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete playlist")
                }
            }
            if (songs.isEmpty()) {
                Text(
                    "Playlist is empty. Why not add some songs to it?",
                    Modifier.padding(16.dp)
                )
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                    item {
                        Button(
                            onClick = { player.play(songs, 0) },
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Text("play all")
                        }
                    }
                    itemsIndexed(songs, key = { _, s -> s.id }) { i, s ->
                        SongRow(
                            s,
                            onClick = { player.play(songs, i) },
                            onMenuToggle = { open -> isMenuOpen = open }
                        )
                    }
                }
            }
        }
    }
}
