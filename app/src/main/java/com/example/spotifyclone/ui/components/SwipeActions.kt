package com.example.spotifyclone.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Swipe RIGHT to trigger [onAction] (used for "pin" in Your Library).
 * A colored strip with [icon] is revealed behind the row while dragging.
 */
@Composable
fun SwipeRightAction(
    icon: ImageVector,
    background: Color,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    val animatedOffset by animateFloatAsState(targetValue = offsetX, label = "swipe")

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(background),
            contentAlignment = Alignment.CenterStart
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(start = 24.dp)
            )
        }
        Box(
            modifier = Modifier
                .graphicsLayer { translationX = animatedOffset }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            offsetX = (offsetX + dragAmount).coerceIn(0f, 260f)
                        },
                        onDragEnd = {
                            if (offsetX > 140f) onAction()
                            offsetX = 0f
                        },
                        onDragCancel = { offsetX = 0f }
                    )
                }
        ) {
            content()
        }
    }
}

/**
 * Swipe LEFT to remove (used in the Queue). The row slides away and
 * [onRemove] fires when it crosses the threshold.
 */
@Composable
fun SwipeLeftToRemove(
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    val animatedOffset by animateFloatAsState(targetValue = offsetX, label = "swipeRemove")

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Color(0xFFE91429)),
            contentAlignment = Alignment.CenterEnd
        ) {}
        Box(
            modifier = Modifier
                .graphicsLayer { translationX = animatedOffset.roundToInt().toFloat() }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            offsetX = (offsetX + dragAmount).coerceIn(-600f, 0f)
                        },
                        onDragEnd = {
                            if (offsetX < -220f) onRemove()
                            offsetX = 0f
                        },
                        onDragCancel = { offsetX = 0f }
                    )
                }
        ) {
            content()
        }
    }
}
