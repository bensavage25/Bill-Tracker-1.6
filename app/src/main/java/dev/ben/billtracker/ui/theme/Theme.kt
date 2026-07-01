package dev.ben.billtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = RedPrimary,
    onPrimary = Paper,
    primaryContainer = RedLight,
    onPrimaryContainer = RedDark,
    background = Paper,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink
)

private val DarkColors = darkColorScheme(
    primary = RedPrimary,
    onPrimary = Paper,
    primaryContainer = RedDark,
    onPrimaryContainer = RedLight
)

@Composable
fun BillTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
