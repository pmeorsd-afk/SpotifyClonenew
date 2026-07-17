package com.example.spotifyclone.presentation.playlist

import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavHostController
import com.example.spotifyclone.data.MockDataSource
import com.example.spotifyclone.data.model.Song
import com.example.spotifyclone.data.repository.MusicRepository
import com.example.spotifyclone.presentation.main.Routes
import com.example.spotifyclone.ui.components.Artwork
import com.example.spotifyclone.ui.components.OptionSheet
import com.example.spotifyclone.ui.components.SheetOption
import com.example.spotifyclone.ui.components.dragHandle
import com.example.spotifyclone.ui.components.draggedItem
import com.example.spotifyclone.ui.components.rememberDragDropState
import com.example.spotifyclone.ui.theme.SpotifyGreen
import com.example.spotifyclone.ui.theme.SpotifySurface
import com.example.spotifyclone.ui.theme.TextSecondary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditPlaylistViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: MusicRepository
) : ViewModel() {

    val editingId: String? = savedStateHandle.get<String>("playlistId")
    val isEditing: Boolean = editingId != null

    val title = MutableStateFlow("")
    val description = MutableStateFlow("")
    val songIds = MutableStateFlow<List<String>>(emptyList())
    val loaded = MutableStateFlow(!isEditing)

    init {
        val id = editingId
        if (id != null) {
            viewModelScope.launch {
                val existing = repository.userPlaylistFlow(id).first()
                    ?: MockDataSource.playlistById(id)
                if (existing != null) {
                    title.value = existing.title
                    description.value = existing.description
                    songIds.value = existing.songIds
                }
                loaded.value = true
            }
        }
    }

    fun addSong(songId: String) {
        if (songId !in songIds.value) songIds.value = songIds.value + songId
    }

    fun removeSong(songId: String) {
        songIds.value = songIds.value - songId
    }

    fun move(from: Int, to: Int) {
        val list = songIds.value.toMutableList()
        if (from in list.indices && to in list.indices) {
            val item = list.removeAt(from)
            list.add(to, item)
            songIds.value = list
        }
    }

    /** Persists and returns the playlist id to navigate to. */
    fun save(onDone: (String) -> Unit) {
        viewModelScope.launch {
            val name = title.value.ifBlank { "My playlist" }
            val id = editingId
            if (id == null) {
                val newId = repository.createPlaylist(name, description.value, songIds.value)
                onDone(newId)
            } else {
                repository.updatePlaylist(id, name, description.value, songIds.value)
                onDone(id)
            }
        }
    }
}

/** Screen 9: Create / Edit playlist with add-songs search and drag-to-reorder. */
@Composable
fun EditPlaylistScreen(
    navController: NavHostController,
    viewModel: EditPlaylistViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val title by viewModel.title.collectAsState()
    val description by viewModel.description.collectAsState()
    val songIds by viewModel.songIds.collectAsState()
    val loaded by viewModel.loaded.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var showArtSheet by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(loaded) {
        if (loaded && !viewModel.isEditing) runCatching { focusRequester.requestFocus() }
    }

    val songs = songIds.mapNotNull { MockDataSource.songById(it) }
    val searchResults = remember(searchQuery, songIds) {
        if (searchQuery.isBlank()) emptyList()
        else MockDataSource.songs.filter {
            it.id !in songIds &&
                (it.title.contains(searchQuery, true) || it.artistName.contains(searchQuery, true))
        }
    }

    // Absolute indices in the LazyColumn: header items 0..3, playlist songs start at 4.
    val songsStartIndex = 4
    val listState = rememberLazyListState()
    val dragState = rememberDragDropState(
        listState = listState,
        validRange = {
            val n = viewModel.songIds.value.size
            if (n == 0) IntRange.EMPTY else songsStartIndex until songsStartIndex + n
        },
        onMove = { from, to -> viewModel.move(from - songsStartIndex, to - songsStartIndex) }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(Icons.Default.Close, contentDescription = "Cancel", tint = Color.White)
            }
            Text(
                if (viewModel.isEditing) "Edit playlist" else "Create playlist",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Text(
                "Save",
                color = SpotifyGreen,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .clickable {
                        viewModel.save { id ->
                            navController.navigate(Routes.playlist(id)) {
                                popUpTo(Routes.LIBRARY)
                            }
                        }
                    }
            )
        }

        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
            // 0: artwork
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.clickable { showArtSheet = true }) {
                        Artwork(
                            title = title.ifBlank { "New Playlist" },
                            colorIndex = (title.hashCode() and 0x7fffffff) % 24,
                            size = 180.dp
                        )
                        Text(
                            "CHANGE IMAGE",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .background(Color.Black.copy(alpha = 0.55f))
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            // 1: title field
            item {
                BasicTextField(
                    value = title,
                    onValueChange = { viewModel.title.value = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    ),
                    cursorBrush = SolidColor(SpotifyGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .focusRequester(focusRequester),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.Center) {
                            if (title.isEmpty()) {
                                Text(
                                    "My playlist",
                                    color = TextSecondary,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            inner()
                        }
                    }
                )
            }
            // 2: description field
            item {
                BasicTextField(
                    value = description,
                    onValueChange = { viewModel.description.value = it },
                    singleLine = true,
                    textStyle = TextStyle(color = TextSecondary, fontSize = 14.sp, textAlign = TextAlign.Center),
                    cursorBrush = SolidColor(SpotifyGreen),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 10.dp),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.Center) {
                            if (description.isEmpty()) {
                                Text("Add an optional description", color = TextSecondary.copy(alpha = 0.6f), fontSize = 14.sp)
                            }
                            inner()
                        }
                    }
                )
            }
            // 3: songs header
            item {
                Text(
                    if (songs.isEmpty()) "No songs yet" else "${songs.size} songs • drag to reorder",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            // 4..: playlist songs (draggable)
            items(songs.size) { i ->
                val absoluteIndex = songsStartIndex + i
                val song = songs[i]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .draggedItem(dragState, absoluteIndex)
                        .background(Color(0xFF191414))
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
                    IconButton(onClick = { viewModel.removeSong(song.id) }) {
                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = TextSecondary, modifier = Modifier.size(20.dp))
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

            // Add-songs search
            item {
                Text(
                    "Add songs",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(42.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(SpotifySurface)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.size(8.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                        cursorBrush = SolidColor(SpotifyGreen),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (searchQuery.isEmpty()) Text("Search for songs", color = TextSecondary, fontSize = 14.sp)
                            inner()
                        }
                    )
                }
            }
            items(searchResults.size) { i ->
                val song = searchResults[i]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.addSong(song.id) }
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
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(SpotifyGreen)
                            .clickable { viewModel.addSong(song.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.Black, modifier = Modifier.size(18.dp))
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(48.dp)) }
        }
    }

    if (showArtSheet) {
        OptionSheet(
            title = "Change playlist image",
            options = listOf(
                SheetOption(Icons.Default.PhotoCamera, "Take photo") {
                    Toast.makeText(context, "Camera is simulated in this clone", Toast.LENGTH_SHORT).show()
                },
                SheetOption(Icons.Default.Image, "Choose from library") {
                    Toast.makeText(context, "Gallery is simulated in this clone", Toast.LENGTH_SHORT).show()
                }
            ),
            onDismiss = { showArtSheet = false }
        )
    }
}
