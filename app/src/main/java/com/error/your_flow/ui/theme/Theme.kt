package com.error.your_flow.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = Color(0xFF181818),
    surface = Color(0xFF1E1E1E),
    surfaceContainerHigh = Color(0xFF282828)
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40,
    background = Color(0xFFFBFBFB),
    surface = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEEEEEE)
)

private val AmoledColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80,
    background = Color.Black,
    surface = Color.Black,
    surfaceContainer = Color.Black,
    surfaceContainerHigh = Color(0xFF121212)
)

private val JollyChristmastheme = darkColorScheme(
    primary = Color(0xFFE53935),
    secondary = Color(0xFF43A047),
    tertiary = Color(0xFFFFD54F),
    background = Color(0xFF0F1A12),
    surface = Color(0xFF1B2B1E),
    surfaceContainerHigh = Color(0xFF233827)
)

private val meowcatTheme = darkColorScheme(
    primary = Pink40,
    secondary = Purple80,
    tertiary = Color(0xFF650D69),
    background = Color(0xFF1A1016),
    surface = Color(0xFF261822),
    surfaceContainerHigh = Color(0xFF33202E),
    surfaceContainer = Color(0xFF3B2535)
)

@Composable
fun YourflowTheme(
    themeMode: String = "System",
    specialTheme: String = "None",
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when (specialTheme) {
        "Jolly!!" -> JollyChristmastheme
        "Cat :3" -> meowcatTheme
        else -> {
            when (themeMode) {
                "AMOLED" -> AmoledColorScheme
                "Dark" -> DarkColorScheme
                "Light" -> LightColorScheme
                else -> {
                    if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                    } else {
                        if (darkTheme) DarkColorScheme else LightColorScheme
                    }
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
