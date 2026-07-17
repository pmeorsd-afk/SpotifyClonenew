package com.example.spotifyclone.presentation.album

import android.content.Intent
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowCircleDown
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.spotifyclone.data.model.Song
import com.example.spotifyclone.presentation.main.Routes
import com.example.spotifyclone.presentation.player.PlayerViewModel
import com.example.spotifyclone.ui.components.Artwork
import com.example.spotifyclone.ui.components.MediaCard
import com.example.spotifyclone.ui.components.OptionSheet
import com.example.spotifyclone.ui.components.SectionHeader
import com.example.spotifyclone.ui.components.SheetOption
import com.example.spotifyclone.ui.components.SongRow
import com.example.spotifyclone.ui.theme.SpotifyBlack
import com.example.spotifyclone.ui.theme.SpotifyGreen
import com.example.spotifyclone.ui.theme.TextSecondary
import com.example.spotifyclone.ui.theme.artworkColor

/**
 * Screen 4: Album / Playlist detail with a collapsing header,
 * dominant-color gradient, play/shuffle, likes, downloads and 3-dot menus.
 */
@Composable
fun CollectionScreen(
    navController: NavHostController,
    playerViewModel: PlayerViewModel,
    isPlaylist: Boolean,
    viewModel: CollectionViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val playlist by viewModel.playlist.collectAsState()
    val likedIds by viewModel.likedIds.collectAsState()
    val currentSong by playerViewModel.currentSong.collectAsState()
    val isPlaying by playerViewModel.isPlaying.collectAsState()
    val shuffleOn by playerViewModel.shuffleEnabled.collectAsState()
    val sourceName by playerViewModel.sourceName.collectAsState()

    var sheetSong by remember { mutableStateOf<Song?>(null) }
    var showHeaderMenu by remember { mutableStateOf(false) }
    var showPlaylistPickerFor by remember { mutableStateOf<Song?>(null) }
    var downloaded by remember { mutableStateOf(false) }

    val album = viewModel.album
    val title: String
    val subtitle: String
    val metaLine: String
    val colorIndex: Int
    val songs: List<Song>

    if (isPlaylist) {
        val p = playlist
        title = p?.title ?: "Playlist"
        subtitle = p?.owner ?: ""
        songs = p?.let { viewModel.songsFor(it) } ?: emptyList()
        metaLine = (p?.description?.takeIf { it.isNotBlank() }?.plus(" • ") ?: "") + "${songs.size} songs"
        colorIndex = p?.colorIndex ?: 0
    } else {
        title = album?.title ?: "Album"
        subtitle = album?.artistName ?: ""
        songs = viewModel.songsForAlbum()
        metaLine = "${album?.year ?: ""} • ${album?.genre ?: ""} • ${songs.size} songs"
        colorIndex = album?.colorIndex ?: 0
    }

    val headerColor = artworkColor(colorIndex)
    val listState = rememberLazyListState()
    val collapsedFraction by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 500f).coerceIn(0f, 1f)
        }
    }
    val playingThis = sourceName == title && currentSong != null

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
            // --- Collapsing header block ---
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(headerColor.copy(alpha = 0.9f), headerColor.copy(alpha = 0.35f), SpotifyBlack)
                            )
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(top = 52.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .alpha(1f - collapsedFraction)
                                .shadow(24.dp)
                        ) {
                            Artwork(title = title, colorIndex = colorIndex, size = 220.dp, cornerRadius = 4.dp)
                        }
                        Column(modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(
                                title,
                                color = Color.White,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .padding(top = 8.dp)
                                    .clickable(enabled = !isPlaylist && album != null) {
                                        album?.let { navController.navigate(Routes.artist(it.artistId)) }
                                    }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(headerColor)
                                )
                                Text(
                                    subtitle,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                            Text(metaLine, color = TextSecondary, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))

                            // Actions row: like / download / more ... shuffle / play
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val saved = if (isPlaylist) viewModel.playlistSaved.collectAsState().value
                                else viewModel.albumSaved.collectAsState().value
                                IconButton(onClick = {
                                    if (isPlaylist) viewModel.toggleSavePlaylist() else viewModel.toggleSaveAlbum()
                                }) {
                                    Icon(
                                        if (saved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Like",
                                        tint = if (saved) SpotifyGreen else TextSecondary
                                    )
                                }
                                IconButton(onClick = { downloaded = !downloaded }) {
                                    Icon(
                                        Icons.Default.ArrowCircleDown,
                                        contentDescription = "Download",
                                        tint = if (downloaded) SpotifyGreen else TextSecondary
                                    )
                                }
                                IconButton(onClick = { showHeaderMenu = true }) {
                                    Icon(Icons.Default.MoreVert, contentDescription = "More", tint = TextSecondary)
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                IconButton(onClick = { playerViewModel.toggleShuffle() }) {
                                    Icon(
                                        Icons.Default.Shuffle,
                                        contentDescription = "Shuffle",
                                        tint = if (shuffleOn) SpotifyGreen else TextSecondary,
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
                                            else playerViewModel.playFromList(songs, 0, title, if (isPlaylist) "PLAYLIST" else "ALBUM")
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
            }

            // --- Songs ---
            items(songs.size) { index ->
                val song = songs[index]
                SongRow(
                    song = song,
                    isCurrent = currentSong?.id == song.id,
                    isPlaying = isPlaying,
                    trackNumber = if (isPlaylist) null else index + 1,
                    onClick = { playerViewModel.playFromList(songs, index, title, if (isPlaylist) "PLAYLIST" else "ALBUM") },
                    onMoreClick = { sheetSong = song }
                )
            }

            // --- Album footers ---
            if (!isPlaylist && album != null) {
                item {
                    SectionHeader(title = "More by ${album.artistName}")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val more = viewModel.moreByArtist(album.artistId)
                        items(more.size) { i ->
                            MediaCard(ref = more[i].toRef(), onClick = { navController.navigate(Routes.album(more[i].id)) })
                        }
                    }
                }
                item {
                    SectionHeader(title = "Fans also like")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        val fans = viewModel.fansAlsoLike(album.artistId)
                        items(fans.size) { i ->
                            MediaCard(ref = fans[i].toRef(), onClick = { navController.navigate(Routes.artist(fans[i].id)) })
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(40.dp)) }
        }

        // --- Pinned top bar (appears while collapsing) ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerColor.copy(alpha = collapsedFraction))
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                title,
                color = Color.White.copy(alpha = collapsedFraction),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (isPlaylist && playlist?.editable == true) {
                IconButton(onClick = { navController.navigate(Routes.editPlaylist(viewModel.id)) }) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit playlist", tint = Color.White)
                }
            }
        }
    }

    // --- Song context menu ---
    sheetSong?.let { song ->
        val liked = song.id in likedIds
        OptionSheet(
            title = song.title,
            subtitle = song.artistName,
            options = listOf(
                SheetOption(
                    if (liked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    if (liked) "Remove from Liked Songs" else "Like",
                    tint = if (liked) SpotifyGreen else Color.White
                ) { viewModel.toggleLikeSong(song.id) },
                SheetOption(Icons.Default.QueueMusic, "Add to queue") { playerViewModel.addToQueue(song) },
                SheetOption(Icons.Default.PlaylistAdd, "Add to playlist") { showPlaylistPickerFor = song },
                SheetOption(Icons.Default.Person, "Go to artist") { navController.navigate(Routes.artist(song.artistId)) },
                SheetOption(Icons.Default.Share, "Share") {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Listening to ${song.title} by ${song.artistName}")
                    }
                    context.startActivity(Intent.createChooser(intent, "Share"))
                }
            ),
            onDismiss = { sheetSong = null }
        )
    }

    // --- Header 3-dot menu ---
    if (showHeaderMenu) {
        OptionSheet(
            title = title,
            subtitle = subtitle,
            options = listOf(
                SheetOption(Icons.Default.QueueMusic, "Add all to queue") {
                    songs.forEach { playerViewModel.addToQueue(it) }
                },
                SheetOption(Icons.Default.Share, "Share") {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Check out $title on Spotify Clone")
                    }
                    context.startActivity(Intent.createChooser(intent, "Share"))
                }
            ),
            onDismiss = { showHeaderMenu = false }
        )
    }

    // --- Add to playlist picker ---
    showPlaylistPickerFor?.let { song ->
        val userPlaylists by viewModel.userPlaylists.collectAsState()
        OptionSheet(
            title = "Add to playlist",
            subtitle = song.title,
            options = listOf(
                SheetOption(Icons.Default.Add, "New playlist") {
                    navController.navigate(Routes.editPlaylist(null))
                }
            ) + userPlaylists.map { p ->
                SheetOption(Icons.Default.PlaylistAdd, p.title) {
                    viewModel.addSongToUserPlaylist(p.id, song.id)
                }
            },
            onDismiss = { showPlaylistPickerFor = null }
        )
    }
}
