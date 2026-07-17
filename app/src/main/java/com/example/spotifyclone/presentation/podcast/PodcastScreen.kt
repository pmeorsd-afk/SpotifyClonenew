package com.example.spotifyclone.presentation.podcast

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowCircleDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.spotifyclone.data.model.Episode
import com.example.spotifyclone.data.repository.MusicRepository
import com.example.spotifyclone.ui.components.Artwork
import com.example.spotifyclone.ui.theme.SpotifyGreen
import com.example.spotifyclone.ui.theme.TextSecondary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class PodcastViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: MusicRepository
) : ViewModel() {
    val id: String = savedStateHandle.get<String>("id") ?: ""
    val show = MockDataSource.podcastById(id)
    val episodes: List<Episode> = MockDataSource.episodesFor(id)

    val following: StateFlow<Boolean> =
        repository.followedShowIds.map { id in it }
            .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun toggleFollow() = repository.toggleFollowShow(id)
}

/** Screen 12: Podcast show page with follow, rating and an episode list. */
@Composable
fun PodcastScreen(
    navController: NavHostController,
    viewModel: PodcastViewModel = hiltViewModel()
) {
    val show = viewModel.show ?: return
    val following by viewModel.following.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        IconButton(onClick = { navController.popBackStack() }) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            // Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Artwork(title = show.name, colorIndex = show.colorIndex, size = 140.dp, cornerRadius = 12.dp)
                    Column(modifier = Modifier.padding(start = 16.dp)) {
                        Text(
                            show.name,
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Black
                        )
                        Text(show.publisher, color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
            // Follow + rating + more
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .border(
                                1.dp,
                                if (following) SpotifyGreen else TextSecondary,
                                RoundedCornerShape(4.dp)
                            )
                            .clickable { viewModel.toggleFollow() }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            if (following) "FOLLOWING" else "FOLLOW",
                            color = if (following) SpotifyGreen else Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 16.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = SpotifyGreen, modifier = Modifier.size(16.dp))
                        Text(" ${show.rating}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(" (2.4k)", color = TextSecondary, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = TextSecondary)
                    }
                }
            }
            // Description
            item {
                Text(
                    show.description,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp)
                )
                Text(
                    "All Episodes",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            // Episodes
            items(viewModel.episodes.size) { index ->
                EpisodeRow(episode = viewModel.episodes[index])
                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun EpisodeRow(episode: Episode) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(16.dp)
    ) {
        Text(
            episode.dateLabel.uppercase(),
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
        Text(
            episode.title,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
        Text(
            episode.description,
            color = TextSecondary,
            fontSize = 13.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Play episode", tint = Color.Black, modifier = Modifier.size(18.dp))
            }
            when {
                episode.progress >= 1f -> {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = SpotifyGreen,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .size(16.dp)
                    )
                    Text(" Played", color = SpotifyGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                episode.progress > 0f -> {
                    LinearProgressIndicator(
                        progress = { episode.progress },
                        color = SpotifyGreen,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .width(60.dp)
                            .height(3.dp)
                    )
                    val minutesLeft = ((1f - episode.progress) * episode.durationMin).toInt().coerceAtLeast(1)
                    Text(" $minutesLeft min left", color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(start = 6.dp))
                }
                else -> {
                    Text(
                        " ${episode.durationMin} min",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.ArrowCircleDown, contentDescription = "Download", tint = TextSecondary, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = { }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.MoreVert, contentDescription = "More", tint = TextSecondary, modifier = Modifier.size(20.dp))
            }
        }
    }
}
