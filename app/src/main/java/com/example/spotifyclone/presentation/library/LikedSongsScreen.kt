package com.example.spotifyclone.presentation.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowCircleDown
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.example.spotifyclone.data.model.Song
import com.example.spotifyclone.data.repository.MusicRepository
import com.example.spotifyclone.presentation.main.Routes
import com.example.spotifyclone.presentation.player.PlayerViewModel
import com.example.spotifyclone.ui.components.OptionSheet
import com.example.spotifyclone.ui.components.SheetOption
import com.example.spotifyclone.ui.components.SongRow
import com.example.spotifyclone.ui.theme.LikedPurpleBottom
import com.example.spotifyclone.ui.theme.LikedPurpleTop
import com.example.spotifyclone.ui.theme.SpotifyBlack
import com.example.spotifyclone.ui.theme.SpotifyGreen
import com.example.spotifyclone.ui.theme.SpotifySurface
import com.example.spotifyclone.ui.theme.TextSecondary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LikedSongsViewModel @Inject constructor(
    private val repository: MusicRepository
) : ViewModel() {
    val likedSongs: StateFlow<List<Song>> =
        repository.likedSongs.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun toggleLike(songId: String) = viewModelScope.launch { repository.toggleLike(songId) }
}

/** Screen 8: Liked Songs with the signature purple gradient. */
@Composable
fun LikedSongsScreen(
    navController: NavHostController,
    playerViewModel: PlayerViewModel,
    viewModel: LikedSongsViewModel = hiltViewModel()
) {
    val likedSongs by viewModel.likedSongs.collectAsState()
    val currentSong by playerViewModel.currentSong.collectAsState()
    val isPlaying by playerViewModel.isPlaying.collectAsState()
    val shuffleOn by playerViewModel.shuffleEnabled.collectAsState()
    val sourceName by playerViewModel.sourceName.collectAsState()

    var sortMode by remember { mutableStateOf("Recently added") }
    var downloaded by remember { mutableStateOf(false) }
    var sheetSong by remember { mutableStateOf<Song?>(null) }

    val sortedSongs = remember(likedSongs, sortMode) {
        when (sortMode) {
            "Artist" -> likedSongs.sortedBy { it.artistName.lowercase() }
            "Album" -> likedSongs.sortedBy { it.albumName.lowercase() }
            else -> likedSongs
        }
    }
    val playingThis = sourceName == "Liked Songs" && currentSong != null

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(LikedPurpleTop, LikedPurpleBottom, SpotifyBlack)
                        )
                    )
                    .statusBarsPadding()
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.height(60.dp))
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        "Liked Songs",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        "${likedSongs.size} songs",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    // Filter pills
                    LazyRow(
                        contentPadding = PaddingValues(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val pills = listOf("Recently added", "Artist", "Album")
                        items(pills.size) { i ->
                            val pill = pills[i]
                            val selected = sortMode == pill
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) SpotifyGreen else SpotifySurface.copy(alpha = 0.85f),
                                modifier = Modifier.clickable { sortMode = pill }
                            ) {
                                Text(
                                    pill,
                                    color = if (selected) Color.Black else Color.White,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                    // Actions: download toggle ... shuffle + play
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { downloaded = !downloaded }) {
                            Icon(
                                Icons.Default.ArrowCircleDown,
                                contentDescription = "Download",
                                tint = if (downloaded) SpotifyGreen else Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { playerViewModel.toggleShuffle() }) {
                            Icon(
                                Icons.Default.Shuffle,
                                contentDescription = "Shuffle",
                                tint = if (shuffleOn) SpotifyGreen else Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(SpotifyGreen)
                                .clickable {
                                    if (playingThis) playerViewModel.togglePlayPause()
                                    else if (sortedSongs.isNotEmpty()) {
                                        playerViewModel.playFromList(sortedSongs, 0, "Liked Songs", "PLAYLIST")
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (playingThis && isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.Black,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
        }

        if (sortedSongs.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Songs you like will appear here", color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        "Save songs by tapping the heart icon.",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }

        items(sortedSongs.size) { index ->
            val song = sortedSongs[index]
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SongRow(
                        song = song,
                        isCurrent = currentSong?.id == song.id,
                        isPlaying = isPlaying,
                        onClick = { playerViewModel.playFromList(sortedSongs, index, "Liked Songs", "PLAYLIST") },
                        onMoreClick = { sheetSong = song }
                    )
                }
                IconButton(
                    onClick = { viewModel.toggleLike(song.id) },
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Icon(Icons.Filled.Favorite, contentDescription = "Unlike", tint = SpotifyGreen, modifier = Modifier.size(20.dp))
                }
            }
        }
        item { Spacer(modifier = Modifier.height(32.dp)) }
    }

    sheetSong?.let { song ->
        OptionSheet(
            title = song.title,
            subtitle = song.artistName,
            options = listOf(
                SheetOption(Icons.Filled.Favorite, "Remove from Liked Songs", tint = SpotifyGreen) {
                    viewModel.toggleLike(song.id)
                },
                SheetOption(Icons.Default.QueueMusic, "Add to queue") { playerViewModel.addToQueue(song) },
                SheetOption(Icons.Default.Person, "Go to artist") { navController.navigate(Routes.artist(song.artistId)) }
            ),
            onDismiss = { sheetSong = null }
        )
    }
}
