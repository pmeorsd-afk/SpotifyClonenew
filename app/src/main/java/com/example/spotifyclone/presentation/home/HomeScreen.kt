package com.example.spotifyclone.presentation.home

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.example.spotifyclone.data.model.MediaRef
import com.example.spotifyclone.presentation.main.Routes
import com.example.spotifyclone.presentation.main.routeFor
import com.example.spotifyclone.presentation.player.PlayerViewModel
import com.example.spotifyclone.ui.components.Artwork
import com.example.spotifyclone.ui.components.MediaCard
import com.example.spotifyclone.ui.components.SectionHeader
import com.example.spotifyclone.ui.theme.SpotifyDark
import com.example.spotifyclone.ui.theme.SpotifyGreen

@Composable
fun HomeScreen(
    navController: NavHostController,
    playerViewModel: PlayerViewModel,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val listState = rememberLazyListState()
    // Transparent at top, fades to #121212 while scrolling.
    val headerAlpha by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 300f).coerceIn(0f, 1f)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize()
        ) {
            item { Spacer(modifier = Modifier.statusBarsPadding().height(56.dp)) }

            // Quick access: 6 tiles, 2 columns
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    viewModel.quickAccess.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { ref ->
                                QuickAccessTile(
                                    ref = ref,
                                    modifier = Modifier.weight(1f),
                                    onClick = { navController.navigate(routeFor(ref)) }
                                )
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            viewModel.sections.forEach { section ->
                item(key = section.id) {
                    SectionHeader(
                        title = section.title,
                        onSeeAll = { navController.navigate(Routes.seeAll(section.id)) }
                    )
                    LazyRow(
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(section.items.size) { index ->
                            val ref = section.items[index]
                            MediaCard(ref = ref, onClick = { navController.navigate(routeFor(ref)) })
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }

        // Floating header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SpotifyDark.copy(alpha = headerAlpha))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = viewModel.greeting,
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { navController.navigate(Routes.NOTIFICATIONS) }) {
                Box {
                    Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = Color.White)
                    // notification dot
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .width(8.dp)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(SpotifyGreen)
                    )
                }
            }
            // Profile avatar -> Settings
            Box(
                modifier = Modifier
                    .padding(start = 4.dp)
                    .width(32.dp)
                    .height(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF7358FF))
                    .clickable { navController.navigate(Routes.SETTINGS) },
                contentAlignment = Alignment.Center
            ) {
                Text("D", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun QuickAccessTile(ref: MediaRef, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .height(56.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF2A2A2A))
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Artwork(title = ref.title, colorIndex = ref.colorIndex, size = 56.dp, cornerRadius = 0.dp)
        Text(
            text = ref.title,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}
