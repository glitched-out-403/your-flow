package com.error.your_flow.flowui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.error.your_flow.playback.AppGraph
import com.error.your_flow.data.Localsource
import com.error.your_flow.data.`song-data`
import com.error.your_flow.playback.Playerviewmodel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.hazeEffect

private val audioPermission =
    if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
    else Manifest.permission.READ_EXTERNAL_STORAGE

class LocalViewModel : ViewModel() {
    private val _songs = MutableStateFlow<List<`song-data`>>(emptyList())
    val songs: StateFlow<List<`song-data`>> = _songs.asStateFlow()
    fun load() {
        viewModelScope.launch { _songs.value = Localsource(AppGraph.app).allsongs() }
    }
}

@Composable
fun LocalSongsScreen(
    vm: LocalViewModel = viewModel(),
    player: Playerviewmodel = viewModel()
) {
    var isMenuOpen by remember { mutableStateOf(false) }
    val screenBlur by animateDpAsState(if (isMenuOpen) 16.dp else 0.dp, label = "screenBlur")
    val hazeState = remember { HazeState() }
    val ctx = LocalContext.current
    var granted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(ctx, audioPermission) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { ok -> granted = ok }
    if (!granted) {
        Column(
            Modifier.fillMaxSize().padding(24.dp).hazeSource(state = hazeState),
            Arrangement.Center,
            Alignment.CenterHorizontally
        ) {
            Text("Allow access to your music stored locally to play them!!")
            Spacer(Modifier.height(12.dp))
            Button(onClick = { launcher.launch(audioPermission) }) { Text("Allow") }
        }
    } else {
        LaunchedEffect(Unit) { vm.load() }
        val songs by vm.songs.collectAsStateWithLifecycle()
        if (songs.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No music seems to be stored locally ~ - ~", Modifier.padding(24.dp))
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .blur(screenBlur)
            ) {
                LazyColumn(
                    modifier = Modifier.hazeSource(state = hazeState),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    itemsIndexed(songs, key = { _, s -> s.id }) { i, song ->
                        SongRow(
                            song = song,
                            onClick = { player.play(songs, i) },
                            onMenuToggle = {open -> isMenuOpen = open}
                        )
                    }
                }
            }
        }
    }
}