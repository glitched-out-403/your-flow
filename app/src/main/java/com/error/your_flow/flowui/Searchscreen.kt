package com.error.your_flow.flowui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

@Composable
fun SearchScreen(onOpenAlbum: (String) -> Unit, vm: SearchViewModel = viewModel()) {
    val query by vm.query.collectAsStateWithLifecycle()
    val state by vm.state.collectAsStateWithLifecycle()
    var showalertdialog by remember { mutableStateOf(true) }

    Column(Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = { vm.onQueryChange(it) },
            singleLine = true,
            placeholder = { Text("Search music:") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { vm.onQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        when (val s = state) {
            SearchState.Idle -> Text(
                "Find some Music to listen to! :p IMPORTANT:SEARCH WITH YOUTUBE API IS BROKEN.",
                Modifier.padding(16.dp)
            )

            SearchState.Loading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            is SearchState.Error -> Text(
                s.msg,
                Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.error
            )

            is SearchState.Results -> {
                if (s.albums.isEmpty()) {
                    Text("Nothing found. Try typing something else ^_^", Modifier.padding(16.dp))
                } else {
                    LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
                        items(s.albums, key = { it.id }) { a ->
                            ListItem(
                                headlineContent = { Text(a.title, maxLines = 2) },
                                supportingContent = { Text(a.artist, maxLines = 1) },
                                leadingContent = {
                                    AsyncImage(
                                        model = a.artworkUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                },
                                modifier = Modifier.clickable { onOpenAlbum(a.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showalertdialog) {
        AlertDialog(
            onDismissRequest = { showalertdialog = false },
            title = {
                Text("cat says notice")
            },
            text = {
                Text("The Youtube search crap is all broken nyaaa. icba to fix it rn so like meow"+
                "Use Local music for now.")
            },
            confirmButton = {
                TextButton(onClick = { showalertdialog = false }) {
                    Text("got it!! ^_^")
                }
            }
        )
    }
}
