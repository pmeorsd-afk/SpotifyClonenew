package com.example.spotifyclone.presentation.search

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.spotifyclone.data.model.MediaRef
import com.example.spotifyclone.data.model.SearchResults
import com.example.spotifyclone.presentation.main.routeFor
import com.example.spotifyclone.presentation.player.PlayerViewModel
import com.example.spotifyclone.ui.components.Artwork
import com.example.spotifyclone.ui.components.SongRow
import com.example.spotifyclone.ui.components.SheetOption
import com.example.spotifyclone.ui.components.OptionSheet
import com.example.spotifyclone.ui.theme.SpotifyGreen
import com.example.spotifyclone.ui.theme.SpotifySurface
import com.example.spotifyclone.ui.theme.TextSecondary
import com.example.spotifyclone.ui.theme.artworkColor
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.QueueMusic
import com.example.spotifyclone.data.model.Song

@Composable
fun SearchScreen(
    navController: NavHostController,
    playerViewModel: PlayerViewModel,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val query by viewModel.query.collectAsState()
    val results by viewModel.results.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    var searchActive by remember { mutableStateOf(false) }
    var sheetSong by remember { mutableStateOf<Song?>(null) }

    val active = searchActive || query.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        if (!active) {
            Text(
                "Search",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }

        // Search bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(SpotifySurface)
                    .clickable { searchActive = true }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                BasicTextField(
                    value = query,
                    onValueChange = {
                        searchActive = true
                        viewModel.onQueryChange(it)
                    },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                    cursorBrush = SolidColor(SpotifyGreen),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Text("What do you want to listen to?", color = TextSecondary, fontSize = 15.sp)
                        }
                        inner()
                    }
                )
                if (query.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onQueryChange("") }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.White)
                    }
                }
            }
            if (active) {
                Text(
                    "Cancel",
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .clickable {
                            searchActive = false
                            viewModel.clear()
                        }
                )
            }
        }

        if (!active) {
            CategoriesGrid(viewModel)
        } else {
            // Filter pills
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 6.dp)
            ) {
                items(viewModel.tabs.size) { i ->
                    val tab = viewModel.tabs[i]
                    val selected = tab == selectedTab
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) SpotifyGreen else SpotifySurface,
                        modifier = Modifier.clickable { viewModel.selectedTab.value = tab }
                    ) {
                        Text(
                            tab,
                            color = if (selected) Color.Black else Color.White,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            ResultsList(
                results = results,
                tab = selectedTab,
                query = query,
                navController = navController,
                playerViewModel = playerViewModel,
                onSongMore = { sheetSong = it }
            )
        }
    }

    sheetSong?.let { song ->
        val liked = song.id in playerViewModel.likedIds.collectAsState().value
        OptionSheet(
            title = song.title,
            subtitle = song.artistName,
            options = listOf(
                SheetOption(Icons.Outlined.FavoriteBorder, if (liked) "Remove from Liked Songs" else "Like") {
                    playerViewModel.toggleFavorite(song.id)
                },
                SheetOption(Icons.Default.QueueMusic, "Add to queue") { playerViewModel.addToQueue(song) },
                SheetOption(Icons.Default.PlaylistAdd, "Add to playlist") { }
            ),
            onDismiss = { sheetSong = null }
        )
    }
}

@Composable
private fun CategoriesGrid(viewModel: SearchViewModel) {
    Column {
        Text(
            "Browse all",
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(viewModel.categories.size) { i ->
                val category = viewModel.categories[i]
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(artworkColor(category.colorIndex))
                        .clickable { }
                ) {
                    Text(
                        category.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                    // rotated pseudo-artwork in the corner, like Spotify's browse tiles
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 16.dp, y = 8.dp)
                            .rotate(25f)
                    ) {
                        Artwork(title = category.name, colorIndex = category.colorIndex + 7, size = 56.dp, cornerRadius = 4.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultsList(
    results: SearchResults?,
    tab: String,
    query: String,
    navController: NavHostController,
    playerViewModel: PlayerViewModel,
    onSongMore: (Song) -> Unit
) {
    val currentSong by playerViewModel.currentSong.collectAsState()
    val isPlaying by playerViewModel.isPlaying.collectAsState()

    if (results == null || results.isEmpty) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                if (query.isBlank()) "Play what you love"
                else "Couldn't find \"$query\"",
                color = TextSecondary
            )
        }
        return
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        val topRef = results.top
        if (tab == "All" && topRef != null) {
            item {
                Text("Top result", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp))
                TopResultCard(ref = topRef) {
                    val song = results.songs.firstOrNull { it.id == topRef.id }
                    if (song != null) playerViewModel.playSong(song) else navController.navigate(routeFor(topRef))
                }
            }
        }
        if ((tab == "All" || tab == "Songs") && results.songs.isNotEmpty()) {
            item { Text("Songs", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp)) }
            items(results.songs.size) { i ->
                val song = results.songs[i]
                SongRow(
                    song = song,
                    isCurrent = currentSong?.id == song.id,
                    isPlaying = isPlaying,
                    onClick = { playerViewModel.playSong(song) },
                    onMoreClick = { onSongMore(song) }
                )
            }
        }
        if ((tab == "All" || tab == "Artists") && results.artists.isNotEmpty()) {
            item { Text("Artists", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp)) }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(results.artists.size) { i ->
                        val artist = results.artists[i]
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.clickable { navController.navigate(routeFor(artist.toRef())) }
                        ) {
                            Artwork(title = artist.name, colorIndex = artist.colorIndex, size = 110.dp, circular = true)
                            Text(artist.name, color = Color.White, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
        if ((tab == "All" || tab == "Albums") && results.albums.isNotEmpty()) {
            item { Text("Albums", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp)) }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(results.albums.size) { i ->
                        val album = results.albums[i]
                        com.example.spotifyclone.ui.components.MediaCard(ref = album.toRef(), onClick = { navController.navigate(routeFor(album.toRef())) })
                    }
                }
            }
        }
        if ((tab == "All" || tab == "Playlists") && results.playlists.isNotEmpty()) {
            item { Text("Playlists", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp)) }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(results.playlists.size) { i ->
                        val playlist = results.playlists[i]
                        com.example.spotifyclone.ui.components.MediaCard(ref = playlist.toRef(), onClick = { navController.navigate(routeFor(playlist.toRef())) })
                    }
                }
            }
        }
        if ((tab == "All" || tab == "Podcasts") && results.podcasts.isNotEmpty()) {
            item { Text("Podcasts", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp)) }
            item {
                LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(results.podcasts.size) { i ->
                        val show = results.podcasts[i]
                        com.example.spotifyclone.ui.components.MediaCard(ref = show.toRef(), onClick = { navController.navigate(routeFor(show.toRef())) })
                    }
                }
            }
        }
        if ((tab == "All" || tab == "Profiles") && results.profiles.isNotEmpty()) {
            item { Text("Profiles", color = Color.White, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(16.dp)) }
            items(results.profiles.size) { i ->
                val profile = results.profiles[i]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Artwork(title = profile.name, colorIndex = profile.colorIndex, size = 44.dp, circular = true)
                    Column(modifier = Modifier.padding(start = 12.dp)) {
                        Text(profile.name, color = Color.White)
                        Text("Profile", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun TopResultCard(ref: MediaRef, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SpotifySurface)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Artwork(title = ref.title, colorIndex = ref.colorIndex, size = 92.dp, circular = ref.circular)
        Text(
            ref.title,
            color = Color.White,
            style = MaterialTheme.typography.headlineMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 12.dp)
        )
        Surface(shape = RoundedCornerShape(50), color = Color(0xFF121212)) {
            Text(
                ref.subtitle,
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
