package com.example.spotifyclone.presentation.artist

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.example.spotifyclone.data.MockDataSource
import com.example.spotifyclone.data.model.formatListeners
import com.example.spotifyclone.data.model.formatPlays
import com.example.spotifyclone.data.repository.MusicRepository
import com.example.spotifyclone.presentation.main.Routes
import com.example.spotifyclone.presentation.player.PlayerViewModel
import com.example.spotifyclone.ui.components.Artwork
import com.example.spotifyclone.ui.components.MediaCard
import com.example.spotifyclone.ui.components.PlayingBars
import com.example.spotifyclone.ui.components.SectionHeader
import com.example.spotifyclone.ui.theme.SpotifyBlack
import com.example.spotifyclone.ui.theme.SpotifyGreen
import com.example.spotifyclone.ui.theme.SpotifySurface
import com.example.spotifyclone.ui.theme.TextSecondary
import com.example.spotifyclone.ui.theme.artworkColor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ArtistViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: MusicRepository
) : ViewModel() {
    val id: String = savedStateHandle.get<String>("id") ?: ""
    val artist = MockDataSource.artistById(id)
    val topSongs = MockDataSource.topSongsForArtist(id)
    val discography = MockDataSource.albumsByArtist(id)
    val related = MockDataSource.relatedArtists(id)
    val appearsOn = MockDataSource.playlists.take(4)

    val following: StateFlow<Boolean> =
        repository.followedArtistIds.map { id in it }
            .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun toggleFollow() = viewModelScope.launch { repository.toggleFollowArtist(id) }
}

/** Screen 5: Artist page with parallax header, follow, popular tracks, about card. */
@Composable
fun ArtistScreen(
    navController: NavHostController,
    playerViewModel: PlayerViewModel,
    viewModel: ArtistViewModel = hiltViewModel()
) {
    val artist = viewModel.artist ?: return
    val following by viewModel.following.collectAsState()
    val currentSong by playerViewModel.currentSong.collectAsState()
    val isPlaying by playerViewModel.isPlaying.collectAsState()
    var bioExpanded by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val scrollOffset by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1000f
            else listState.firstVisibleItemScrollOffset.toFloat()
        }
    }
    val playingThis = currentSong != null && (currentSong?.artistId == artist.id)

    Box(modifier = Modifier.fillMaxSize()) {
        // Parallax full-bleed "image"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .graphicsLayer { translationY = -scrollOffset * 0.5f }
                .background(
                    Brush.verticalGradient(
                        listOf(artworkColor(artist.colorIndex), artworkColor(artist.colorIndex).copy(alpha = 0.6f), SpotifyBlack)
                    )
                )
        )

        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                ) {
                    Text(
                        artist.name,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black,
                        fontSize = 42.sp,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    )
                }
            }
            item {
                Column(modifier = Modifier
                    .fillMaxWidth()
                    .background(SpotifyBlack)) {
                    Text(
                        formatListeners(artist.monthlyListeners),
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .border(1.dp, TextSecondary, RoundedCornerShape(4.dp))
                                .clickable { viewModel.toggleFollow() }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                if (following) "FOLLOWING" else "FOLLOW",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(onClick = { }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More", tint = TextSecondary)
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { playerViewModel.toggleShuffle() }) {
                            Icon(
                                Icons.Default.Shuffle,
                                contentDescription = "Shuffle",
                                tint = if (playerViewModel.shuffleEnabled.collectAsState().value) SpotifyGreen else TextSecondary
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(SpotifyGreen)
                                .clickable {
                                    if (playingThis) playerViewModel.togglePlayPause()
                                    else playerViewModel.playFromList(viewModel.topSongs, 0, artist.name, "ARTIST")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (playingThis && isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Shuffle play",
                                tint = Color.Black,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }

            // Popular
            item {
                Text(
                    "Popular",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .background(SpotifyBlack)
                        .fillMaxWidth()
                        .padding(16.dp)
                )
            }
            items(viewModel.topSongs.size) { index ->
                val song = viewModel.topSongs[index]
                val isCurrent = currentSong?.id == song.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SpotifyBlack)
                        .clickable { playerViewModel.playFromList(viewModel.topSongs, index, artist.name, "ARTIST") }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.width(24.dp), contentAlignment = Alignment.Center) {
                        if (isCurrent) PlayingBars(animate = isPlaying)
                        else Text("${index + 1}", color = TextSecondary, fontSize = 14.sp)
                    }
                    Artwork(title = song.albumName, colorIndex = song.colorIndex, size = 44.dp, modifier = Modifier.padding(start = 4.dp))
                    Column(modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)) {
                        Text(
                            song.title,
                            color = if (isCurrent) SpotifyGreen else Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(formatPlays(song.plays), color = TextSecondary, fontSize = 12.sp)
                    }
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = TextSecondary)
                    }
                }
            }
            item {
                Box(
                    modifier = Modifier
                        .background(SpotifyBlack)
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .border(1.dp, TextSecondary, RoundedCornerShape(50))
                            .clickable { navController.navigate(Routes.seeAll("recent")) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("See discography", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Discography
            item {
                Column(modifier = Modifier.background(SpotifyBlack)) {
                    SectionHeader(title = "Discography")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(viewModel.discography.size) { i ->
                            val album = viewModel.discography[i]
                            MediaCard(
                                ref = album.toRef().copy(subtitle = "${album.year} • Album"),
                                onClick = { navController.navigate(Routes.album(album.id)) }
                            )
                        }
                    }
                }
            }

            // Fans also like
            item {
                Column(modifier = Modifier.background(SpotifyBlack)) {
                    SectionHeader(title = "Fans also like")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(viewModel.related.size) { i ->
                            val related = viewModel.related[i]
                            MediaCard(ref = related.toRef(), onClick = { navController.navigate(Routes.artist(related.id)) })
                        }
                    }
                }
            }

            // Appears on
            item {
                Column(modifier = Modifier.background(SpotifyBlack)) {
                    SectionHeader(title = "Appears On")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(viewModel.appearsOn.size) { i ->
                            val playlist = viewModel.appearsOn[i]
                            MediaCard(ref = playlist.toRef(), onClick = { navController.navigate(Routes.playlist(playlist.id)) })
                        }
                    }
                }
            }

            // About
            item {
                Column(modifier = Modifier
                    .background(SpotifyBlack)
                    .padding(16.dp)) {
                    Text("About", color = Color.White, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SpotifySurface)
                    ) {
                        Artwork(
                            title = artist.name,
                            colorIndex = artist.colorIndex,
                            size = 340.dp,
                            cornerRadius = 0.dp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = Color(0xFF3D91F4), modifier = Modifier.size(18.dp))
                                Text("Verified Artist", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp))
                            }
                            Text(
                                formatListeners(artist.monthlyListeners),
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                            Text(
                                artist.bio,
                                color = TextSecondary,
                                fontSize = 13.sp,
                                maxLines = if (bioExpanded) Int.MAX_VALUE else 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .animateContentSize()
                                    .clickable { bioExpanded = !bioExpanded }
                            )
                            Text(
                                if (bioExpanded) "see less" else "see more",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .clickable { bioExpanded = !bioExpanded }
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier
                .background(SpotifyBlack)
                .fillMaxWidth()
                .height(40.dp)) }
        }

        // Back button (always visible, transparent status bar)
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .statusBarsPadding()
                .padding(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}
