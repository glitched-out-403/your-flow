package com.error.your_flow.flowui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.error.your_flow.data.LrcLibClient
import com.error.your_flow.data.LrcLine
import com.error.your_flow.data.LyricsView
import com.error.your_flow.data.parseLrc
import com.error.your_flow.playback.Playerviewmodel

@Composable
fun lyricsscreen(onBack: () -> Unit, vm: Playerviewmodel = viewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    var lines by remember { mutableStateOf<List<LrcLine>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var statusText by remember { mutableStateOf("Loading...") }
    var retrycount by remember{mutableStateOf(0)}

    LaunchedEffect(s.title, s.artist, retrycount) {
        isLoading = true
        statusText="Loading..."
        if (s.title.isNotBlank() && s.artist.isNotBlank()) {
            val res = LrcLibClient.fetchLyrics(
                artist = s.artist,
                title = s.title,
                durationMs = s.durationMs,
                onStatus = {currentMessage -> statusText=currentMessage}
            )
            val raw = res?.syncedLyrics ?: res?.plainLyrics ?: ""
            lines = parseLrc(raw)
        }
        isLoading = false
    }

    Column(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .fillMaxSize()
    ) {
        Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("Lyrics", style = MaterialTheme.typography.titleLarge)
            }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(16.dp))
                        Text(text = statusText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else if (lines.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center) {
                        Text("No lyrics found for this song - ~ -")
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = {retrycount++}) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh")
                            Spacer(Modifier.width(8.dp))
                            Text("Retry Search")
                        }
                    }

                }
            } else {
                LyricsView(
                    lines = lines,
                    positionMs = s.positionMs,
                    onSeek = { vm.seekTo(it) }
                )
            }
        }

        Row(Modifier.fillMaxWidth()) {
            Miniplayer(onOpen = onBack)
        }
    }
}
