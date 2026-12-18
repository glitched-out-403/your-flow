package com.error.your_flow.flowui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.error.your_flow.data.Song
import com.error.your_flow.playback.Playerviewmodel
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeEffect

@Composable
fun SongActions(
    song: Song,
    library: LibraryViewModel = viewModel(),
    player: Playerviewmodel = viewModel(),
    hazeState: HazeState? = null,
    onMenuToggle: ((Boolean) -> Unit)? = null
) {
    val likedFlow = remember(song.id) { library.isLiked(song.id) }
    val liked by likedFlow.collectAsStateWithLifecycle(initialValue = false)
    val playlists by library.playlists.collectAsStateWithLifecycle()
    var menu by remember { mutableStateOf(false) }
    val scale = remember { Animatable(1f) }

    LaunchedEffect(menu) {
        onMenuToggle?.invoke(menu)
    }

    LaunchedEffect(liked) {
        if (liked) {
            scale.snapTo(1f)
            scale.animateTo(1.35f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        } else {
            scale.snapTo(1f)
            scale.animateTo(0.7f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { library.toggleLike(song) }) {
            Icon(
                imageVector = if (liked) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = if (liked) "Unlike" else "Like",
                modifier = Modifier.graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                },
                tint = if (liked) Color(0xFFE53935) else LocalContentColor.current
            )
        }
        Box {
            IconButton(onClick = { menu = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "More")
            }
            DropdownMenu(
                modifier = if (hazeState != null) {
                    Modifier.hazeEffect(
                        state = hazeState,
                        style = HazeDefaults.style(
                            backgroundColor = Color.Black.copy(alpha = 0.35f),
                            blurRadius = 24.dp
                        )
                    )
                } else Modifier,
                containerColor = if (hazeState != null) Color.Transparent else MaterialTheme.colorScheme.surface,
                expanded = menu,
                onDismissRequest = { menu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Play next") },
                    onClick = { player.playNext(song); menu = false }
                )
                DropdownMenuItem(
                    text = { Text("Add to queue") },
                    onClick = { player.addToQueue(song); menu = false }
                )
                HorizontalDivider()
                if (playlists.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No Playlists were found, why not make one in the Library? :p") },
                        onClick = { menu = false },
                        enabled = false
                    )
                }
                playlists.forEach { p ->
                    DropdownMenuItem(
                        text = { Text("Add to: ${p.name}") },
                        onClick = { library.addToPlaylist(p.id, song); menu = false }
                    )
                }
            }
        }
    }
}
