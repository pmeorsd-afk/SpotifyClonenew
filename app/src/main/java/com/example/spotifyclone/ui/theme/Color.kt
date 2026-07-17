package com.example.spotifyclone.ui.theme

import androidx.compose.ui.graphics.Color

val SpotifyBlack = Color(0xFF191414)
val SpotifyDark = Color(0xFF121212)
val SpotifySurface = Color(0xFF282828)
val SpotifyElevated = Color(0xFF333333)
val SpotifyGreen = Color(0xFF1DB954)
val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFB3B3B3)
val LikedPurpleTop = Color(0xFF5038A0)
val LikedPurpleBottom = Color(0xFF221533)

/** Palette used to fake album/playlist artwork with colored gradients. */
val ArtworkPalette = listOf(
    Color(0xFFE13300), Color(0xFF7358FF), Color(0xFF1E3264), Color(0xFF608108),
    Color(0xFF8D67AB), Color(0xFFE8115B), Color(0xFF148A08), Color(0xFFBC5900),
    Color(0xFF503750), Color(0xFF477D95), Color(0xFFAF2896), Color(0xFF0D72EA),
    Color(0xFF8C1932), Color(0xFFB49BC8), Color(0xFFF037A5), Color(0xFFEB1E32),
    Color(0xFF509BF5), Color(0xFFBA5D07), Color(0xFF777777), Color(0xFF2D46B9),
    Color(0xFFCF1B36), Color(0xFF006450), Color(0xFF5F8109), Color(0xFFA56752)
)

fun artworkColor(index: Int): Color = ArtworkPalette[((index % ArtworkPalette.size) + ArtworkPalette.size) % ArtworkPalette.size]
