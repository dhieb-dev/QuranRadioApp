package com.quranradio.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EmeraldPrimary = Color(0xFF0F5132)
val EmeraldLight = Color(0xFF198754)
val EmeraldContainer = Color(0xFFD7EFE2)
val GoldAccent = Color(0xFFC99A2E)
val ParchmentBg = Color(0xFFFAF7F0)
val SurfaceWhite = Color(0xFFFFFFFF)
val InkDark = Color(0xFF1A221D)
val InkMuted = Color(0xFF5A685F)

val DarkBg = Color(0xFF0E1713)
val DarkSurface = Color(0xFF16231D)
val DarkContainer = Color(0xFF1E3228)
val DarkInk = Color(0xFFEAF2EC)
val DarkMuted = Color(0xFFA0B3A7)

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = Color(0xFF08321E),
    secondary = GoldAccent,
    onSecondary = Color.White,
    background = ParchmentBg,
    onBackground = InkDark,
    surface = SurfaceWhite,
    onSurface = InkDark,
    surfaceVariant = Color(0xFFF0ECE1),
    onSurfaceVariant = InkMuted
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF66C596),
    onPrimary = Color(0xFF062617),
    primaryContainer = DarkContainer,
    onPrimaryContainer = Color(0xFFC5EED8),
    secondary = Color(0xFFE4BC5C),
    onSecondary = Color(0xFF2B1F00),
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = Color(0xFF1F2E27),
    onSurfaceVariant = DarkMuted
)

@Composable
fun QuranRadioTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
