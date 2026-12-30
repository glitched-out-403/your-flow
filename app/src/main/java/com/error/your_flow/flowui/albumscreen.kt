package com.error.your_flow.flowui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.error.your_flow.playback.AppGraph
import com.error.your_flow.data.`song-data`
import com.error.your_flow.playback.Playerviewmodel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AlbumViewModel(handle: SavedStateHandle) : ViewModel() {
    private val albumId: String = checkNotNull(handle["albumId"])

    private val _state = MutableStateFlow<uistate<List<`song-data`>>>(uistate.Loading)
    val state: StateFlow<uistate<List<`song-data`>>> = _state.asStateFlow()

    init {
        loadTracks()
    }

    fun loadTracks() {
        viewModelScope.launch {
            _state.value = uistate.Loading
            _state.value = try {
                uistate.Success(AppGraph.source.tracks(albumId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val detail = e.stackTraceToString().take(300)
                uistate.Error("Unable to load track ($albumId):\n${e.localizedMessage ?: e.message}\n\nTrace:\n$detail")
            }
        }
    }
}

@Composable
fun albumscreen(
    onBack: () -> Unit,
    vm: AlbumViewModel = viewModel(),
    player: Playerviewmodel = viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        when (val s = state) {
            uistate.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                CircularProgressIndicator()
            }

            is uistate.Error -> Column(Modifier.padding(16.dp)) {
                Text(s.message, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(8.dp))
                Button(onClick = { vm.loadTracks() }) {
                    Text("Retry")
                }
            }

            is uistate.Success -> {
                if (s.data.isEmpty()) {
                    Text("No tracks found here!! Add some! ^-^", Modifier.padding(16.dp))
                } else {
                    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                        item {
                            Button(
                                onClick = { player.play(s.data, 0) },
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                Text("play all")
                            }
                        }
                        itemsIndexed(s.data, key = { _, song -> song.id }) { i, song ->
                            SongRow(song, onClick = { player.play(s.data, i) })
                        }
                    }
                }
            }
        }
    }
}
