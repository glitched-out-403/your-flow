package com.error.your_flow.flowui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun approot() {
    var showPlayer by remember { mutableStateOf(false) }
    Scaffold(
        bottomBar = {Miniplayer(onOpen = {showPlayer=true} )}
    ) { pad ->
        Box(Modifier.padding(pad)) {
            SongListScreen()
        }
    }
    if(showPlayer) {
        ModalBottomSheet(
            onDismissRequest = {showPlayer=false},
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            FullPlayer()
        }
    }

}