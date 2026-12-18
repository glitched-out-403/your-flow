@file:Suppress("PreviewAnnotationInFunctionWithParameters")

package com.error.your_flow.flowui

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.error.your_flow.playback.AppGraph
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

val Context.settingsStore by preferencesDataStore("settings")

data class Settings(
    val thememode: String = "System",
    val blurplayer: Boolean = true,
    val crossfadesec: Int = 0,
    val miniplayerstyle: String = "Blur",
    val specialtheme: String = "None"
)

class SettingsRepo(private val ctx: Context) {
    private object K {
        val THEME = stringPreferencesKey("theme")
        val BLUR = booleanPreferencesKey("blur_player")
        val FADE = intPreferencesKey("crossfade")
        val MP_STYLE = stringPreferencesKey("miniplayer_style")
        val SPECIAL_STYLE = stringPreferencesKey("specialtheme")
    }

    val settings: Flow<Settings> = ctx.settingsStore.data.map {
        Settings(
            it[K.THEME] ?: "System",
            it[K.BLUR] ?: true,
            it[K.FADE] ?: 0,
            it[K.MP_STYLE] ?: "Blur",
            it[K.SPECIAL_STYLE] ?: "None"
        )
    }

    suspend fun setTheme(v: String) = ctx.settingsStore.edit { it[K.THEME] = v }
    suspend fun setBlur(v: Boolean) = ctx.settingsStore.edit { it[K.BLUR] = v }
    suspend fun setFade(v: Int) = ctx.settingsStore.edit { it[K.FADE] = v }
    suspend fun setMiniplayerStyle(v: String) = ctx.settingsStore.edit { it[K.MP_STYLE] = v }
    suspend fun setSpecialStyle(v: String) = ctx.settingsStore.edit { it[K.SPECIAL_STYLE] = v }
}

class SettingsViewModel : ViewModel() {
    private val repo = SettingsRepo(AppGraph.app)
    val settings: StateFlow<Settings> = repo.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = Settings()
    )

    fun setTheme(theme: String) = viewModelScope.launch { repo.setTheme(theme) }
    fun setBlur(enabled: Boolean) = viewModelScope.launch { repo.setBlur(enabled) }
    fun setFade(seconds: Int) = viewModelScope.launch { repo.setFade(seconds) }
    fun setMiniplayerStyle(style: String) = viewModelScope.launch { repo.setMiniplayerStyle(style) }
    fun setSpecialStyle(specialtheme: String) = viewModelScope.launch { repo.setSpecialStyle(specialtheme) }
}

@Composable
fun SettingsScreen(
    vm: SettingsViewModel = viewModel()
) {
    var showThemeDialog by remember { mutableStateOf(false) }
    var showStyleDialog by remember { mutableStateOf(false) }
    var showSpecialDialog by remember { mutableStateOf(false) }
    var aboutapp by remember { mutableStateOf(false) }
    val settingsState by vm.settings.collectAsStateWithLifecycle()

    val currentTheme = settingsState.thememode
    val currentMPStyle = settingsState.miniplayerstyle
    val currentSpecialTheme = settingsState.specialtheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                "Appearance",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 10.dp, top = 24.dp, bottom = 8.dp)
            )

            // 1. Theme Setting Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showThemeDialog = true }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Brush,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Theme",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = currentTheme,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 2. Special Themes Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showSpecialDialog = true }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CardGiftcard,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Special Themes",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = currentSpecialTheme,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 3. Mini-player Style Setting Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showStyleDialog = true }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mini-player Style",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = currentMPStyle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 4. About App Setting Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { aboutapp = true }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "About",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "App version & info",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Theme Selection Dialog
            if (showThemeDialog) {
                AlertDialog(
                    onDismissRequest = { showThemeDialog = false },
                    title = { Text("Select Theme") },
                    text = {
                        Column {
                            listOf("System", "Dark", "Light", "AMOLED").forEach { theme ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            vm.setTheme(theme)
                                            showThemeDialog = false
                                        }
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = (theme == currentTheme),
                                        onClick = {
                                            vm.setTheme(theme)
                                            showThemeDialog = false
                                        }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(text = theme, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showThemeDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // Special Themes Dialog
            if (showSpecialDialog) {
                AlertDialog(
                    onDismissRequest = { showSpecialDialog = false },
                    icon = {
                        Icon(Icons.Default.Brush, contentDescription = null)
                    },
                    title = { Text("Special Themes! Choose one!") },
                    text = {
                        Column {
                            listOf("None", "Jolly!!", "Cat :3").forEach { option ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            vm.setSpecialStyle(option)
                                            showSpecialDialog = false
                                        }
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = (option == currentSpecialTheme),
                                        onClick = {
                                            vm.setSpecialStyle(option)
                                            showSpecialDialog = false
                                        }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(text = option, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showSpecialDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // Mini-player Style Selection Dialog
            if (showStyleDialog) {
                AlertDialog(
                    onDismissRequest = { showStyleDialog = false },
                    title = { Text("Select Mini-player Style") },
                    text = {
                        Column {
                            listOf("Opaque", "Glow", "Blur").forEach { style ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            vm.setMiniplayerStyle(style)
                                            showStyleDialog = false
                                        }
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = (style == currentMPStyle),
                                        onClick = {
                                            vm.setMiniplayerStyle(style)
                                            showStyleDialog = false
                                        }
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(text = style, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showStyleDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }

            // About App Dialog
            if (aboutapp) {
                AlertDialog(
                    onDismissRequest = { aboutapp = false },
                    icon = {
                        Icon(Icons.Default.AutoStories, contentDescription = null)
                    },
                    title = { Text("your-flow") },
                    text = {
                        Text(
                            "your-flow (version-unreleased)\n\n" +
                                    "A pre-build before the whole app works wow!!!!\n\n" +
                                    "Made by 3RR0R on disc.\n" +
                                    "https://github.com/glitched-out-403/your-flow\n\n" +
                                    "More is to come trust me.\n\n" +
                                    "-meow meow-",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { aboutapp = false }) {
                            Text("got it!")
                        }
                    }
                )
            }
        }
    }
}
