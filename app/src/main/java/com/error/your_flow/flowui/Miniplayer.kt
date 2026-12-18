package com.error.your_flow.flowui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.error.your_flow.data.Song
import com.error.your_flow.playback.Playerviewmodel

@Composable
fun Miniplayer(
    onOpen: () -> Unit,
    vm: Playerviewmodel = viewModel(),
    libraryvm: LibraryViewModel = viewModel(),
    settingsVm: SettingsViewModel = viewModel()
) {
    val s by vm.state.collectAsStateWithLifecycle()
    if (!s.hasMedia) return

    val settingsState by settingsVm.settings.collectAsStateWithLifecycle()
    val mpStyle = settingsState.miniplayerstyle

    val scale = remember { Animatable(1f) }
    val currentMediaId = s.mediaId
    val likedFlow = remember(currentMediaId) {
        if (currentMediaId != null) libraryvm.isLiked(currentMediaId) else null
    }
    val likedState = likedFlow?.collectAsStateWithLifecycle(initialValue = false)
    val isLiked = likedState?.value ?: false

    LaunchedEffect(isLiked) {
        if (isLiked) {
            scale.snapTo(1f)
            scale.animateTo(1.35f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        } else {
            scale.snapTo(1f)
            scale.animateTo(0.7f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            scale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    Surface(
        tonalElevation = 3.dp,
        color = Color.Transparent,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clickable(onClick = onOpen)
    ) {
        Box {
            when (mpStyle) {
                "Opaque" -> {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    )
                }

                "Glow" -> {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 1f),
                                        MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 1f)
                                    )
                                )
                            )
                    )
                    AsyncImage(
                        model = s.artworkUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .blur(48.dp)
                            .graphicsLayer { alpha = 0.65f }
                    )
                }

                else -> {
                    AsyncImage(
                        model = s.artworkUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize()
                            .blur(24.dp)
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.25f))
                    )
                }
            }

            Column {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SpinningCover(
                        model = s.artworkUrl,
                        isPlaying = s.isPlaying,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            s.title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            s.artist,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    OutlinedIconButton(
                        onClick = { vm.togglePlay() },
                        border = BorderStroke(width = 1.dp, color = Color.White.copy(alpha = 0.25f))
                    ) {
                        AnimatedContent(
                            targetState = s.isPlaying,
                            transitionSpec = {
                                (scaleIn() + fadeIn()).togetherWith(
                                    scaleOut() + fadeOut()
                                )
                            },
                            label = "play/pause"
                        ) { playing ->
                            Icon(
                                imageVector = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (playing) "Pause" else "Play"
                            )
                        }
                    }
                    OutlinedIconButton(
                        border = BorderStroke(width = 1.dp, color = Color.White.copy(0.25f)),
                        onClick = {
                            if (currentMediaId != null) {
                                libraryvm.toggleLike(
                                    Song(
                                        id = currentMediaId,
                                        title = s.title,
                                        artist = s.artist,
                                        artworkUrl = s.artworkUrl,
                                        durationMs = s.durationMs
                                    )
                                )
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isLiked) "Unlike" else "Like",
                            modifier = Modifier.graphicsLayer {
                                scaleX = scale.value
                                scaleY = scale.value
                            },
                            tint = if (isLiked) Color(0xFFE53935) else LocalContentColor.current
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { s.progress },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun SpinningCover(
    model: Any?,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    val angle = remember { Animatable(0f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                val start = angle.value % 360f
                angle.snapTo(start)
                angle.animateTo(
                    targetValue = start + 360f,
                    animationSpec = tween(durationMillis = 12_000, easing = LinearEasing)
                )
            }
        }
    }

    Box(
        modifier = modifier.clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = model,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .graphicsLayer { rotationZ = angle.value }
                .clip(CircleShape)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        0.65f to Color.Transparent,
                        1.0f to Color.Black.copy(0.45f)
                    )
                )
        )
    }
}
