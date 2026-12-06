package com.pulse.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PulseLightColors = lightColorScheme(
    primary = PulseBlue, onPrimary = Color.White,
    secondary = PulseViolet, onSecondary = Color.White,
    background = PulseCanvas, onBackground = PulseInk,
    surface = Color.White, onSurface = PulseInk,
    surfaceVariant = Color(0xFFF0EFFF), onSurfaceVariant = PulseMuted,
    outline = PulseBorder, error = PulseRed, onError = Color.White,
    primaryContainer = Color(0xFFEAE7FF), onPrimaryContainer = PulseNavy
)

@Composable
fun PulseTheme(darkTheme: Boolean = false, dynamicColor: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = PulseLightColors, typography = Typography, content = content)
}
