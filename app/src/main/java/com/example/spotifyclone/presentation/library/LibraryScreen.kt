package com.example.spotifyclone.presentation.library

import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowCircleDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.ViewList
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.spotifyclone.data.model.LibraryEntry
import com.example.spotifyclone.data.model.LibraryFilter
import com.example.spotifyclone.data.model.LibrarySort
import com.example.spotifyclone.presentation.main.Routes
import com.example.spotifyclone.presentation.main.routeFor
import com.example.spotifyclone.presentation.player.PlayerViewModel
import com.example.spotifyclone.ui.components.Artwork
import com.example.spotifyclone.ui.components.OptionSheet
import com.example.spotifyclone.ui.components.SheetOption
import com.example.spotifyclone.ui.components.SwipeRightAction
import com.example.spotifyclone.ui.theme.SpotifyGreen
import com.example.spotifyclone.ui.theme.SpotifySurface
import com.example.spotifyclone.ui.theme.TextSecondary

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(
    navController: NavHostController,
    playerViewModel: PlayerViewModel,
    viewModel: LibraryViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val entries by viewModel.entries.collectAsState()
    val filter by viewModel.filter.collectAsState()
    val sort by viewModel.sort.collectAsState()
    val gridMode by viewModel.gridMode.collectAsState()
    val filterText by viewModel.filterText.collectAsState()

    var showSearchField by remember { mutableStateOf(false) }
    var showSortSheet by remember { mutableStateOf(false) }
    var showAddSheet by remember { mutableStateOf(false) }
    var contextEntry by remember { mutableStateOf<LibraryEntry?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF7358FF))
                    .clickable { navController.navigate(Routes.SETTINGS) },
                contentAlignment = Alignment.Center
            ) {
                Text("D", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Text(
                "Your Library",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
            IconButton(onClick = { showSearchField = !showSearchField }) {
                Icon(Icons.Default.Search, contentDescription = "Filter library", tint = Color.White)
            }
            IconButton(onClick = { showAddSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "Create", tint = Color.White)
            }
        }

        if (showSearchField) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(SpotifySurface)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = filterText,
                    onValueChange = { viewModel.filterText.value = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                    cursorBrush = SolidColor(SpotifyGreen),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (filterText.isEmpty()) Text("Find in Your Library", color = TextSecondary, fontSize = 14.sp)
                        inner()
                    }
                )
                IconButton(onClick = {
                    viewModel.filterText.value = ""
                    showSearchField = false
                }, modifier = Modifier.size(22.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }
        }

        // Filter pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LibraryFilter.entries.size) { i ->
                val f = LibraryFilter.entries[i]
                val selected = filter == f
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) SpotifyGreen else SpotifySurface,
                    modifier = Modifier.clickable {
                        viewModel.filter.value = if (selected) null else f
                    }
                ) {
                    Text(
                        f.label,
                        color = if (selected) Color.Black else Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }

        // Sort row + view toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { showSortSheet = true }
            ) {
                Icon(Icons.Default.SwapVert, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                Text(sort.label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 6.dp))
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { viewModel.gridMode.value = !gridMode }) {
                Icon(
                    if (gridMode) Icons.Default.ViewList else Icons.Default.GridView,
                    contentDescription = "Toggle view",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        if (gridMode) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(entries.size) { i ->
                    val entry = entries[i]
                    Column(
                        horizontalAlignment = if (entry.ref.circular) Alignment.CenterHorizontally else Alignment.Start,
                        modifier = Modifier.combinedClickable(
                            onClick = { navController.navigate(routeFor(entry.ref)) },
                            onLongClick = { contextEntry = entry }
                        )
                    ) {
                        Artwork(title = entry.ref.title, colorIndex = entry.ref.colorIndex, size = 160.dp, circular = entry.ref.circular)
                        Text(entry.ref.title, color = Color.White, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
                        Text(entry.ref.subtitle, color = TextSecondary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(entries.size) { i ->
                    val entry = entries[i]
                    SwipeRightAction(
                        icon = Icons.Default.PushPin,
                        background = SpotifyGreen,
                        onAction = { viewModel.togglePin(entry) }
                    ) {
                        LibraryRow(
                            entry = entry,
                            onClick = { navController.navigate(routeFor(entry.ref)) },
                            onLongClick = { contextEntry = entry }
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }

    if (showSortSheet) {
        OptionSheet(
            title = "Sort by",
            options = LibrarySort.entries.map { s ->
                SheetOption(
                    icon = if (s == sort) Icons.Default.Check else Icons.Default.SwapVert,
                    label = s.label,
                    tint = if (s == sort) SpotifyGreen else Color.White
                ) { viewModel.sort.value = s }
            },
            onDismiss = { showSortSheet = false }
        )
    }

    if (showAddSheet) {
        OptionSheet(
            title = "Create",
            options = listOf(
                SheetOption(Icons.Default.PlaylistAdd, "Playlist") {
                    navController.navigate(Routes.editPlaylist(null))
                },
                SheetOption(Icons.Default.Add, "Add a podcast") {
                    Toast.makeText(context, "Follow shows from a podcast page", Toast.LENGTH_SHORT).show()
                }
            ),
            onDismiss = { showAddSheet = false }
        )
    }

    contextEntry?.let { entry ->
        OptionSheet(
            title = entry.ref.title,
            subtitle = entry.ref.subtitle,
            options = listOf(
                SheetOption(Icons.Default.PushPin, if (entry.pinned) "Unpin" else "Pin") { viewModel.togglePin(entry) },
                SheetOption(Icons.Default.ArrowCircleDown, "Download") {
                    Toast.makeText(context, "Downloads are simulated in this clone", Toast.LENGTH_SHORT).show()
                },
                SheetOption(Icons.Default.Share, "Share") {
                    Toast.makeText(context, "Sharing " + entry.ref.title, Toast.LENGTH_SHORT).show()
                },
                SheetOption(Icons.Default.Delete, "Remove from Your Library", tint = Color(0xFFE91429)) {
                    viewModel.removeFromLibrary(entry)
                }
            ),
            onDismiss = { contextEntry = null }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryRow(entry: LibraryEntry, onClick: () -> Unit, onLongClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF191414))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Artwork(
            title = entry.ref.title,
            colorIndex = entry.ref.colorIndex,
            size = 56.dp,
            circular = entry.ref.circular
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp)
        ) {
            Text(entry.ref.title, color = Color.White, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (entry.pinned) {
                    Icon(Icons.Default.PushPin, contentDescription = "Pinned", tint = SpotifyGreen, modifier = Modifier.size(12.dp))
                }
                if (entry.downloaded) {
                    Icon(Icons.Default.ArrowCircleDown, contentDescription = "Downloaded", tint = SpotifyGreen, modifier = Modifier.size(14.dp))
                }
                Text(entry.ref.subtitle, color = TextSecondary, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
