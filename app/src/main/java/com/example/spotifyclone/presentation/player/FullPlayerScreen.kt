package com.example.spotifyclone.presentation.player

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spotifyclone.data.MockDataSource
import com.example.spotifyclone.data.model.RepeatMode
import com.example.spotifyclone.data.model.formatDuration
import com.example.spotifyclone.presentation.queue.QueueOverlay
import com.example.spotifyclone.ui.components.Artwork
import com.example.spotifyclone.ui.theme.SpotifyBlack
import com.example.spotifyclone.ui.theme.SpotifyGreen
import com.example.spotifyclone.ui.theme.TextSecondary
import com.example.spotifyclone.ui.theme.artworkColor
import kotlin.math.roundToInt

/** Screen 6: full-screen player with lyrics overlay, queue overlay and device sheet. */
@Composable
fun FullPlayerScreen(
    playerViewModel: PlayerViewModel,
    onCollapse: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val song by playerViewModel.currentSong.collectAsState()
    val isPlaying by playerViewModel.isPlaying.collectAsState()
    val progress by playerViewModel.progress.collectAsState()
    val shuffleOn by playerViewModel.shuffleEnabled.collectAsState()
    val repeatMode by playerViewModel.repeatMode.collectAsState()
    val volume by playerViewModel.volume.collectAsState()
    val sourceName by playerViewModel.sourceName.collectAsState()
    val sourceType by playerViewModel.sourceType.collectAsState()
    val likedIds by playerViewModel.likedIds.collectAsState()
    val activeDeviceId by playerViewModel.activeDeviceId.collectAsState()

    var showLyrics by remember { mutableStateOf(false) }
    var showQueue by remember { mutableStateOf(false) }
    var showDevices by remember { mutableStateOf(false) }
    var artDragX by remember { mutableFloatStateOf(0f) }
    val animatedArtX by animateFloatAsState(targetValue = artDragX, label = "artSwipe")

    val current = song ?: return
    val liked = current.id in likedIds
    val baseColor = artworkColor(current.colorIndex)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(baseColor.copy(alpha = 0.75f), baseColor.copy(alpha = 0.3f), SpotifyBlack)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            // Top bar (also handles swipe-down to collapse)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures { change, dragAmount ->
                            change.consume()
                            if (dragAmount > 22f) onCollapse()
                        }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onCollapse) {
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Collapse", tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("PLAYING FROM $sourceType", color = Color.White, fontSize = 10.sp, letterSpacing = 1.5.sp)
                    Text(sourceName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Listening to ${current.title} by ${current.artistName}")
                    }
                    context.startActivity(Intent.createChooser(intent, "Share"))
                }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.weight(0.6f))

            // Artwork with horizontal swipe (next/previous) + vertical swipe down (collapse)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .graphicsLayer { translationX = animatedArtX }
                    .shadow(30.dp)
                    .pointerInput(current.id) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                artDragX = (artDragX + dragAmount).coerceIn(-320f, 320f)
                            },
                            onDragEnd = {
                                when {
                                    artDragX < -120f -> playerViewModel.next()
                                    artDragX > 120f -> playerViewModel.previous()
                                }
                                artDragX = 0f
                            },
                            onDragCancel = { artDragX = 0f }
                        )
                    }
            ) {
                Artwork(
                    title = current.albumName,
                    colorIndex = current.colorIndex,
                    size = 400.dp,
                    cornerRadius = 8.dp,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.weight(0.5f))

            // Title / artist / like
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        current.title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        current.artistName,
                        color = TextSecondary,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clickable { onNavigate("artist/${current.artistId}") }
                    )
                }
                IconButton(onClick = { playerViewModel.toggleFavorite(current.id) }) {
                    Icon(
                        if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (liked) SpotifyGreen else Color.White
                    )
                }
            }

            // Progress
            Slider(
                value = progress,
                onValueChange = { playerViewModel.seekTo(it) },
                colors = SliderDefaults.colors(
                    thumbColor = SpotifyGreen,
                    activeTrackColor = SpotifyGreen,
                    inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(formatDuration((progress * current.durationSec).roundToInt()), color = TextSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.weight(1f))
                Text(formatDuration(current.durationSec), color = TextSecondary, fontSize = 11.sp)
            }

            // Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { playerViewModel.toggleShuffle() }) {
                    Icon(
                        Icons.Default.Shuffle,
                        contentDescription = "Shuffle",
                        tint = if (shuffleOn) SpotifyGreen else Color.White
                    )
                }
                IconButton(onClick = { playerViewModel.previous() }) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(40.dp))
                }
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .background(Color.White, CircleShape)
                        .clickable { playerViewModel.togglePlayPause() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = Color.Black,
                        modifier = Modifier.size(36.dp)
                    )
                }
                IconButton(onClick = { playerViewModel.next() }) {
                    Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(40.dp))
                }
                IconButton(onClick = { playerViewModel.cycleRepeatMode() }) {
                    Icon(
                        if (repeatMode == RepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat,
                        contentDescription = "Repeat",
                        tint = if (repeatMode == RepeatMode.OFF) Color.White else SpotifyGreen
                    )
                }
            }

            // Volume
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.VolumeDown, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                Slider(
                    value = volume,
                    onValueChange = { playerViewModel.setVolume(it) },
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )
                Icon(Icons.Default.VolumeUp, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
            }

            // Active device banner
            val activeDevice = playerViewModel.devices.firstOrNull { it.id == activeDeviceId }
            if (activeDevice != null && activeDevice.id != "d1") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Devices, contentDescription = null, tint = SpotifyGreen, modifier = Modifier.size(14.dp))
                    Text("  Listening on ${activeDevice.name}", color = SpotifyGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Bottom options
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { showDevices = true }) {
                    Icon(Icons.Default.Devices, contentDescription = "Connect to a device", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { showLyrics = true }) {
                    Icon(Icons.Default.Article, contentDescription = "Lyrics", tint = if (showLyrics) SpotifyGreen else Color.White, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { showQueue = true }) {
                    Icon(Icons.Default.QueueMusic, contentDescription = "Queue", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Listening to ${current.title} by ${current.artistName}")
                    }
                    context.startActivity(Intent.createChooser(intent, "Share"))
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Lyrics overlay
        AnimatedVisibility(visible = showLyrics, enter = fadeIn() + slideInVertically { it / 2 }, exit = fadeOut() + slideOutVertically { it / 2 }) {
            LyricsOverlay(
                playerViewModel = playerViewModel,
                baseColor = baseColor,
                onClose = { showLyrics = false }
            )
        }

        // Queue overlay
        AnimatedVisibility(visible = showQueue, enter = slideInVertically { it }, exit = slideOutVertically { it }) {
            QueueOverlay(playerViewModel = playerViewModel, onClose = { showQueue = false })
        }
    }

    if (showDevices) {
        ConnectDeviceSheet(playerViewModel = playerViewModel, onDismiss = { showDevices = false })
    }
}

/** Synced (simulated) lyrics overlay with placeholder lines. */
@Composable
private fun LyricsOverlay(
    playerViewModel: PlayerViewModel,
    baseColor: Color,
    onClose: () -> Unit
) {
    val song by playerViewModel.currentSong.collectAsState()
    val progress by playerViewModel.progress.collectAsState()
    val current = song ?: return
    val lines = remember(current.id) { MockDataSource.lyricsFor(current) }
    val currentLine = (progress * lines.size).toInt().coerceIn(0, lines.lastIndex)
    val listState = rememberLazyListState()

    LaunchedEffect(currentLine) {
        listState.animateScrollToItem((currentLine - 2).coerceAtLeast(0))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(baseColor.copy(alpha = 0.97f))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(current.title, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(current.artistName, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = "Close lyrics", tint = Color.White)
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            items(lines.size) { i ->
                Text(
                    lines[i],
                    color = if (i <= currentLine) Color.White else Color.White.copy(alpha = 0.4f),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = if (i == currentLine) FontWeight.Black else FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            }
            item { Spacer(modifier = Modifier.height(120.dp)) }
        }
    }
}
