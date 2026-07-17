package com.example.spotifyclone.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spotifyclone.ui.theme.artworkColor

/**
 * Placeholder artwork: a colored gradient square (or circle for artists)
 * with the item's initials. Stands in for real cover images.
 */
@Composable
fun Artwork(
    title: String,
    colorIndex: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    circular: Boolean = false,
    cornerRadius: Dp = 4.dp,
    fontSize: TextUnit = TextUnit.Unspecified
) {
    val base = artworkColor(colorIndex)
    val shape: Shape = if (circular) CircleShape else RoundedCornerShape(cornerRadius)
    val initials = title
        .split(" ", "-", "'")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "?" }
    val resolvedFontSize = if (fontSize == TextUnit.Unspecified) (size.value * 0.32f).sp else fontSize

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(base, base.copy(alpha = 0.65f), Color(0xFF101010))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = Color.White.copy(alpha = 0.92f),
            fontWeight = FontWeight.Black,
            fontSize = resolvedFontSize
        )
    }
}
