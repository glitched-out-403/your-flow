package com.error.your_flow.flowui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem("home", "Home", Icons.Default.Home),
    TabItem("search", "Search", Icons.Default.Search),
    TabItem("phone", "Local", Icons.Default.PhoneAndroid),
    TabItem("library", "Library", Icons.Default.LibraryMusic),
    TabItem("settings", "Settings", Icons.Default.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun approot() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination?.route
    var showPlayer by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            Column {
                Miniplayer(onOpen = { showPlayer = true })
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = current == tab.route,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { pad ->
        NavHost(
            navController = nav,
            startDestination = "home",
            modifier = Modifier.padding(pad)
        ) {
            composable("settings") {SettingsScreen ()}
            composable("home") {HomeScreen()}
            composable("search") {
                SearchScreen(onOpenAlbum = { id -> nav.navigate("album/$id") })
            }
            composable("library") {
                LibraryScreen(onOpenPlaylist = {id -> nav.navigate("playlist/$id")})
            }
            composable("phone") { LocalSongsScreen() }
            composable("album/{albumId}") {
                albumscreen(onBack = { nav.popBackStack() })
            }
            composable("playlist/{id}") {entry ->
                val id=entry.arguments?.getString("id")?.toLongOrNull()
                if (id != null) {
                    PlaylistScreen(playlistId = id, onBack = {nav.popBackStack()})
                }
            }
        }
    }

    if (showPlayer) {
        ModalBottomSheet(
            onDismissRequest = { showPlayer = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ) {
            FullPlayer()
        }
    }
}
