package com.example.spotifyclone.ui.components

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex

/**
 * Minimal drag-to-reorder helper for LazyColumn.
 * Only items whose absolute list index falls inside [validRange] can be
 * dragged / swapped (lets us reorder just the "Next in queue" segment).
 */
class DragDropState(
    private val listState: LazyListState,
    private val validRange: () -> IntRange,
    private val onMove: (from: Int, to: Int) -> Unit
) {
    var draggingIndex by mutableStateOf<Int?>(null)
        private set
    var dragOffset by mutableFloatStateOf(0f)
        private set

    fun onDragStart(index: Int) {
        if (index !in validRange()) return
        draggingIndex = index
        dragOffset = 0f
    }

    fun onDrag(deltaY: Float) {
        val from = draggingIndex ?: return
        dragOffset += deltaY
        val visible = listState.layoutInfo.visibleItemsInfo
        val current = visible.firstOrNull { it.index == from } ?: return
        val centerY = current.offset + dragOffset + current.size / 2f
        val target = visible.firstOrNull { item ->
            item.index != from &&
                item.index in validRange() &&
                centerY >= item.offset && centerY <= item.offset + item.size
        } ?: return
        onMove(from, target.index)
        dragOffset += current.offset - target.offset
        draggingIndex = target.index
    }

    fun onDragEnd() {
        draggingIndex = null
        dragOffset = 0f
    }
}

@Composable
fun rememberDragDropState(
    listState: LazyListState,
    validRange: () -> IntRange,
    onMove: (Int, Int) -> Unit
): DragDropState = remember(listState) { DragDropState(listState, validRange, onMove) }

/** Attach to the drag handle of the row at [index]. */
fun Modifier.dragHandle(state: DragDropState, index: Int): Modifier =
    pointerInput(index) {
        detectDragGestures(
            onDragStart = { state.onDragStart(index) },
            onDrag = { change, dragAmount ->
                change.consume()
                state.onDrag(dragAmount.y)
            },
            onDragEnd = { state.onDragEnd() },
            onDragCancel = { state.onDragEnd() }
        )
    }

/** Attach to the row content itself so the dragged row follows the finger. */
fun Modifier.draggedItem(state: DragDropState, index: Int): Modifier {
    val isDragging = state.draggingIndex == index
    return this
        .zIndex(if (isDragging) 1f else 0f)
        .graphicsLayer {
            translationY = if (isDragging) state.dragOffset else 0f
        }
}
