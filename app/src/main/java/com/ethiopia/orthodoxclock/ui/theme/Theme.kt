package com.ethiopia.orthodoxclock.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val EthEmeraldLight = Color(0xFF0F6B4B)
val EthEmeraldDark = Color(0xFF34B383)
val FeastGoldLight = Color(0xFFB4690E)
val FeastGoldDark = Color(0xFFE9A94B)
val FastGreenLight = Color(0xFF157347)
val FastGreenDark = Color(0xFF4EC788)

private val LightColors = lightColorScheme(
    primary = EthEmeraldLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3F2EC),
    onPrimaryContainer = Color(0xFF0B3F2D),
    secondary = FeastGoldLight,
    onSecondary = Color.White,
    background = Color(0xFFF6F6F3),
    onBackground = Color(0xFF161816),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF161816),
    surfaceVariant = Color(0xFFEFEFEA),
    onSurfaceVariant = Color(0xFF5D645E),
    outline = Color(0xFFE2E2DA),
    outlineVariant = Color(0xFFEAEAE3)
)

private val DarkColors = darkColorScheme(
    primary = EthEmeraldDark,
    onPrimary = Color(0xFF071912),
    primaryContainer = Color(0xFF173026),
    onPrimaryContainer = Color(0xFFBDE8D6),
    secondary = FeastGoldDark,
    onSecondary = Color(0xFF2B1C00),
    background = Color(0xFF101211),
    onBackground = Color(0xFFF1F3F1),
    surface = Color(0xFF181B19),
    onSurface = Color(0xFFF1F3F1),
    surfaceVariant = Color(0xFF212623),
    onSurfaceVariant = Color(0xFF9AA59D),
    outline = Color(0xFF2C332F),
    outlineVariant = Color(0xFF232925)
)

@Composable
fun EthiopianClockTheme(
    themeMode: String = "auto",
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (isDark) DarkColors else LightColors,
        content = content
    )
}
