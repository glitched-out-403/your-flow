package com.error.your_flow.flowui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
fun LibraryScreen(
    onOpenPlaylist: (Long) -> Unit,
    vm: LibraryViewModel = viewModel(),
    player: Playerviewmodel = viewModel()
) {
    val liked by vm.liked.collectAsStateWithLifecycle()
    val playlists by vm.playlists.collectAsStateWithLifecycle()
    var showNew by remember { mutableStateOf(false) }
    var isMenuOpen by remember { mutableStateOf(false) }
    val screenBlur by animateDpAsState(if (isMenuOpen) 16.dp else 0.dp, label = "screenBlur")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .blur(screenBlur)
    ) {
        LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "playlists",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { showNew = true }) { Text("New playlist") }
                }
            }
            if (playlists.isEmpty()) {
                item { Text("no playlists yet.", Modifier.padding(horizontal = 16.dp)) }
            }
            items(playlists, key = { it.id }) { p ->
                ListItem(
                    headlineContent = { Text(p.name) },
                    modifier = Modifier.clickable { onOpenPlaylist(p.id) }
                )
            }
            item {
                Text(
                    "liked songs",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }
            if (liked.isEmpty()) {
                item { Text("no liked songs, tap the heart next to one to like it, It'll show up here", Modifier.padding(horizontal = 16.dp)) }
            }
            itemsIndexed(liked, key = { _, s -> s.id }) { i, s ->
                SongRow(
                    song = s,
                    onClick = { player.play(liked, i) },
                    onMenuToggle = { open -> isMenuOpen = open }
                )
            }
        }
    }
    if (showNew) {
        NewPlaylistDialog(
            onCreate = { name -> vm.create(name) },
            onDismiss = { showNew = false }
        )
    }
}

@Composable
fun NewPlaylistDialog(onCreate: (String) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New playlist") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text("playlist name") }
            )
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name); onDismiss() }) { Text("create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("cancel") } }
    )
}
