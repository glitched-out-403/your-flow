package com.error.your_flow.flowui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.error.your_flow.R
import com.error.your_flow.data.Song
import com.error.your_flow.playback.Playerviewmodel

@Composable
fun artistinfo(
    onback: () -> Unit,
    vm: Playerviewmodel = viewModel(),
    libraryVm: LibraryViewModel = viewModel(),
    onPlay: (List<Song>, Int) -> Unit = { songs, index -> vm.play(songs, index) }
) {
    val s by vm.state.collectAsStateWithLifecycle()
    val likedSongs by libraryVm.liked.collectAsStateWithLifecycle()
    val artistSongs = likedSongs.filter { song -> song.artist.equals(s.artist, ignoreCase = true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onback) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(
                    text = s.artist.ifBlank { "Artist Info" },
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.size(48.dp))
            }
        }

        item {
            Image(
                painter = painterResource(id = R.drawable.fakeartist),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
        }

        item {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = s.artist.ifBlank { "Unknown Artist" },
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "about the artist:",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "FAKE INFO: THIS ISNT REAL. WILL BE CHANGED IN THE FUTURE. " +
                            "${s.artist} is a cute anime girl as shown in the picture. " +
                            "They started making music in the year 2009. " +
                            "They also sold cat meows in a jar. Pretty crazy.\n\n" +
                            "Their hits were:\n" +
                            "• #1 song lmao\n" +
                            "• best song for meowing too\n" +
                            "• yes yes time to cat\n" +
                            "• THE CATS... they are here...\n" +
                            "• OH GOD NO PLEASE I BEG OF THEE.\n" +
                            "• HELP.\n\n" +
                            "They stopped making music around two weeks ago from the time of this info being written.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Top Tracks",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(8.dp))
                if (artistSongs.isNotEmpty()) {
                    Button(
                        onClick = { onPlay(artistSongs, 0) },
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(Modifier.size(4.dp))
                        Text("Play all")
                    }
                }
            }
        }

        if (artistSongs.isEmpty()) {
            item {
                Text(
                    text = "No tracks found for this artist in your library.",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            itemsIndexed(artistSongs, key = { _, song -> song.id }) { index, song ->
                SongRow(
                    song = song,
                    onClick = { onPlay(artistSongs, index) }
                )
            }
        }
    }
}
