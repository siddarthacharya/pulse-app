package com.pulse.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val PulseLightColors = lightColorScheme(
    primary = PulseNavy,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    secondary = PulseBlue,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    background = PulseCanvas,
    onBackground = PulseInk,
    surface = androidx.compose.ui.graphics.Color.White,
    onSurface = PulseInk,
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFEEF1F5),
    onSurfaceVariant = PulseMuted,
    outline = PulseBorder,
    error = PulseRed,
    onError = androidx.compose.ui.graphics.Color.White
)

@Composable
fun PulseTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PulseLightColors,
        typography = Typography,
        content = content
    )
}
