package com.error.your_flow.flowui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import com.error.your_flow.data.Fakemusicsource
import com.error.your_flow.data.`song-data`
import androidx.lifecycle.viewmodel.compose.viewModel
import com.error.your_flow.playback.Playerviewmodel

@Composable
fun SongListScreen(player: Playerviewmodel = viewModel()) {
    var songs by remember { mutableStateOf<List<`song-data`>>(emptyList()) }
    LaunchedEffect(Unit) {
        songs= Fakemusicsource().tracks("demo")
    }

    LazyColumn(contentPadding = PaddingValues(bottom=88.dp)) {
        itemsIndexed(songs, key={_, song -> song.id}) {index, song ->
            SongRow(song = song, onClick = {player.play(songs, index)})
        }
    }
}
