package com.example.spotifyclone.presentation.main

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.spotifyclone.presentation.album.CollectionScreen
import com.example.spotifyclone.presentation.artist.ArtistScreen
import com.example.spotifyclone.presentation.common.SeeAllScreen
import com.example.spotifyclone.presentation.home.HomeScreen
import com.example.spotifyclone.presentation.library.LibraryScreen
import com.example.spotifyclone.presentation.library.LikedSongsScreen
import com.example.spotifyclone.presentation.notifications.NotificationsScreen
import com.example.spotifyclone.presentation.player.PlayerViewModel
import com.example.spotifyclone.presentation.playlist.EditPlaylistScreen
import com.example.spotifyclone.presentation.podcast.PodcastScreen
import com.example.spotifyclone.presentation.search.SearchScreen
import com.example.spotifyclone.presentation.settings.SettingsScreen

private val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(animationSpec = tween(280), initialOffsetX = { it })
}
private val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(animationSpec = tween(280), targetOffsetX = { -it / 3 }) + fadeOut(tween(280))
}
private val popEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(animationSpec = tween(280), initialOffsetX = { -it / 3 })
}
private val popExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(animationSpec = tween(280), targetOffsetX = { it })
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    playerViewModel: PlayerViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        modifier = modifier,
        enterTransition = enter,
        exitTransition = exit,
        popEnterTransition = popEnter,
        popExitTransition = popExit
    ) {
        composable(Routes.HOME) {
            HomeScreen(navController = navController, playerViewModel = playerViewModel)
        }
        composable(Routes.SEARCH) {
            SearchScreen(navController = navController, playerViewModel = playerViewModel)
        }
        composable(Routes.LIBRARY) {
            LibraryScreen(navController = navController, playerViewModel = playerViewModel)
        }
        composable(Routes.LIKED_SONGS) {
            LikedSongsScreen(navController = navController, playerViewModel = playerViewModel)
        }
        composable(Routes.NOTIFICATIONS) {
            NotificationsScreen(navController = navController)
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(navController = navController)
        }
        composable(
            route = Routes.ALBUM,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) {
            CollectionScreen(navController = navController, playerViewModel = playerViewModel, isPlaylist = false)
        }
        composable(
            route = Routes.PLAYLIST,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) {
            CollectionScreen(navController = navController, playerViewModel = playerViewModel, isPlaylist = true)
        }
        composable(
            route = Routes.ARTIST,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) {
            ArtistScreen(navController = navController, playerViewModel = playerViewModel)
        }
        composable(
            route = Routes.PODCAST,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) {
            PodcastScreen(navController = navController)
        }
        composable(
            route = Routes.SEE_ALL,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) {
            SeeAllScreen(navController = navController)
        }
        composable(
            route = Routes.EDIT_PLAYLIST,
            arguments = listOf(navArgument("playlistId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) {
            EditPlaylistScreen(navController = navController)
        }
    }
}
