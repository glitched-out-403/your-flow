package com.error.your_flow.flowui

import android.icu.text.CaseMap
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.error.your_flow.data.Song
import com.error.your_flow.playback.Playerviewmodel

@Preview
@Composable
fun HomeScreen(
    vm: LibraryViewModel = viewModel(),
    player: Playerviewmodel = viewModel()
) {
    val recent by vm.recent.collectAsStateWithLifecycle()
    val liked by vm.liked.collectAsStateWithLifecycle()

    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
        if (recent.isNotEmpty()) {
            item { Section("Recently played", recent) { songs, i -> player.play(songs, i) } }
        }
        if (recent.isEmpty()) {
            item {
                Text(
                    "No music was played recently. Don't be shy! listen to your Hearts Desire!!",
                    modifier = Modifier.padding(24.dp)
                )
            }
        }
        if (liked.isNotEmpty()) {
            item { Section("Liked songs", liked) { songs, i -> player.play(songs, i) } }
        }
        if (liked.isEmpty()) {
            item {
                Text(
                    "No Liked music was found. Sure you don't have some Favourites?~",
                    modifier = Modifier.padding(24.dp)
                )
            }
        }
    }
}

@Composable
private fun Section(title: String, songs: List<Song>, onPlay: (List<Song>, Int) -> Unit) {
    Text(
        title,
        style= MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(16.dp)
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        itemsIndexed(songs, key = {_, s -> s.id}) {i, s->
            Column(Modifier.width(140.dp).clickable {onPlay(songs, i)}) {
                AsyncImage(
                    model= s.artworkUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(140.dp).clip(RoundedCornerShape(12.dp))
                )
                Text(s.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    s.artist, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
