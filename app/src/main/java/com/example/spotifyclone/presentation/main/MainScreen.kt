package com.example.spotifyclone.presentation.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.spotifyclone.presentation.player.FullPlayerScreen
import com.example.spotifyclone.presentation.player.PlayerViewModel
import com.example.spotifyclone.ui.components.MiniPlayer
import com.example.spotifyclone.ui.theme.SpotifyBlack
import com.example.spotifyclone.ui.theme.SpotifyDark
import com.example.spotifyclone.ui.theme.TextSecondary

private data class BottomTab(
    val route: String,
    val label: String,
    val filled: androidx.compose.ui.graphics.vector.ImageVector,
    val outlined: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun MainScreen(playerViewModel: PlayerViewModel) {
    val navController = rememberNavController()
    val currentSong by playerViewModel.currentSong.collectAsState()
    val isPlaying by playerViewModel.isPlaying.collectAsState()
    val progress by playerViewModel.progress.collectAsState()
    val expanded by playerViewModel.playerExpanded.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SpotifyBlack)
    ) {
        Scaffold(
            containerColor = SpotifyBlack,
            bottomBar = {
                Column(modifier = Modifier.background(SpotifyDark)) {
                    AnimatedVisibility(visible = currentSong != null && !expanded) {
                        currentSong?.let { song ->
                            MiniPlayer(
                                song = song,
                                isPlaying = isPlaying,
                                progress = progress,
                                onTogglePlay = { playerViewModel.togglePlayPause() },
                                onNext = { playerViewModel.next() },
                                onExpand = { playerViewModel.expandPlayer() }
                            )
                        }
                    }
                    SpotifyBottomBar(navController)
                }
            }
        ) { innerPadding ->
            AppNavHost(
                navController = navController,
                playerViewModel = playerViewModel,
                modifier = Modifier.padding(innerPadding)
            )
        }

        // Full-screen player overlays everything (bottom bar hidden underneath).
        AnimatedVisibility(
            visible = expanded && currentSong != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            FullPlayerScreen(
                playerViewModel = playerViewModel,
                onCollapse = { playerViewModel.collapsePlayer() },
                onNavigate = { route ->
                    playerViewModel.collapsePlayer()
                    navController.navigate(route)
                }
            )
        }
    }
}

@Composable
private fun SpotifyBottomBar(navController: NavHostController) {
    val tabs = listOf(
        BottomTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
        BottomTab(Routes.SEARCH, "Search", Icons.Filled.Search, Icons.Outlined.Search),
        BottomTab(Routes.LIBRARY, "Your Library", Icons.Filled.LibraryMusic, Icons.Outlined.LibraryMusic)
    )
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar(
        containerColor = SpotifyDark,
        tonalElevation = 0.dp
    ) {
        tabs.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        if (selected) tab.filled else tab.outlined,
                        contentDescription = tab.label
                    )
                },
                label = { Text(tab.label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color.White,
                    selectedTextColor = Color.White,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary,
                    indicatorColor = SpotifyDark
                )
            )
        }
    }
}
