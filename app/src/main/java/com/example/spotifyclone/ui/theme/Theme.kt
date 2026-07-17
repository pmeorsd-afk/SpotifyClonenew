package com.example.spotifyclone.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SpotifyColorScheme = darkColorScheme(
    primary = SpotifyGreen,
    onPrimary = SpotifyBlack,
    secondary = TextSecondary,
    onSecondary = SpotifyBlack,
    background = SpotifyBlack,
    onBackground = TextPrimary,
    surface = SpotifySurface,
    onSurface = TextPrimary,
    surfaceVariant = SpotifyElevated,
    onSurfaceVariant = TextSecondary,
    error = Color(0xFFE91429),
    outline = TextSecondary
)

/** Spotify dark theme only, regardless of the system setting. */
@Composable
fun SpotifyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SpotifyColorScheme,
        typography = SpotifyTypography,
        content = content
    )
}
