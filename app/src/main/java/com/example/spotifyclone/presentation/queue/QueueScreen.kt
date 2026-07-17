package com.example.spotifyclone.presentation.queue

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spotifyclone.data.model.Song
import com.example.spotifyclone.presentation.player.PlayerViewModel
import com.example.spotifyclone.ui.components.Artwork
import com.example.spotifyclone.ui.components.PlayingBars
import com.example.spotifyclone.ui.components.SwipeLeftToRemove
import com.example.spotifyclone.ui.components.dragHandle
import com.example.spotifyclone.ui.components.draggedItem
import com.example.spotifyclone.ui.components.rememberDragDropState
import com.example.spotifyclone.ui.theme.SpotifyBlack
import com.example.spotifyclone.ui.theme.SpotifyGreen
import com.example.spotifyclone.ui.theme.TextSecondary

/**
 * Screen 7: Queue. "Now playing" / drag-to-reorder "Next in queue" /
 * "Next from [source]" + clear-queue.
 *
 * Absolute list indices:
 *   0 = "Now playing" label, 1 = current row, 2 = "Next in queue" label,
 *   3..3+n-1 = user queue rows (the only draggable segment).
 */
@Composable
fun QueueOverlay(playerViewModel: PlayerViewModel, onClose: () -> Unit) {
    val current by playerViewModel.currentSong.collectAsState()
    val isPlaying by playerViewModel.isPlaying.collectAsState()
    val userQueue by playerViewModel.userQueue.collectAsState()
    val sourceQueue by playerViewModel.sourceQueue.collectAsState()
    val sourceName by playerViewModel.sourceName.collectAsState()

    val listState = rememberLazyListState()
    val dragState = rememberDragDropState(
        listState = listState,
        validRange = {
            val n = playerViewModel.userQueue.value.size
            if (n == 0) IntRange.EMPTY else 3 until 3 + n
        },
        onMove = { from, to -> playerViewModel.moveInUserQueue(from - 3, to - 3) }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpotifyBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close queue", tint = Color.White)
            }
            Text(
                "Queue",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(onClick = { playerViewModel.clearUserQueue() }) {
                Icon(Icons.Default.Delete, contentDescription = "Clear queue", tint = TextSecondary)
            }
        }

        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
            // 0: Now playing label
            item {
                Text(
                    "Now playing",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
            // 1: current row
            item {
                val song = current
                if (song != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Artwork(title = song.albumName, colorIndex = song.colorIndex, size = 44.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {
                            Text(song.title, color = SpotifyGreen, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(song.artistName, color = TextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        PlayingBars(animate = isPlaying)
                    }
                } else {
                    Spacer(modifier = Modifier.height(1.dp))
                }
            }
            // 2: Next-in-queue label
            item {
                if (userQueue.isNotEmpty()) {
                    Text(
                        "Next in queue",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.height(1.dp))
                }
            }
            // 3..3+n-1: user queue rows (draggable + swipe-to-remove)
            items(userQueue.size) { i ->
                val absoluteIndex = 3 + i
                val song = userQueue[i]
                SwipeLeftToRemove(onRemove = { playerViewModel.removeFromUserQueue(i) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .draggedItem(dragState, absoluteIndex)
                            .background(SpotifyBlack)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Artwork(title = song.albumName, colorIndex = song.colorIndex, size = 44.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {
                            Text(song.title, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(song.artistName, color = TextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(
                            Icons.Default.DragHandle,
                            contentDescription = "Reorder",
                            tint = TextSecondary,
                            modifier = Modifier
                                .size(28.dp)
                                .dragHandle(dragState, absoluteIndex)
                        )
                    }
                }
            }
            // Next from source
            item {
                Text(
                    "Next from: $sourceName",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
            items(sourceQueue.size) { i ->
                val song = sourceQueue[i]
                QueueSourceRow(song = song, onClick = { playerViewModel.playSong(song) })
            }
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun QueueSourceRow(song: Song, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Artwork(title = song.albumName, colorIndex = song.colorIndex, size = 44.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(song.title, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(song.artistName, color = TextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Box(modifier = Modifier.size(28.dp)) { }
    }
}
