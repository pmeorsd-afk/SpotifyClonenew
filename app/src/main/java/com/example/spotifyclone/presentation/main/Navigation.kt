package com.example.spotifyclone.presentation.main

import com.example.spotifyclone.data.model.MediaRef
import com.example.spotifyclone.data.model.MediaType

object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val LIBRARY = "library"
    const val LIKED_SONGS = "liked_songs"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"
    const val ALBUM = "album/{id}"
    const val PLAYLIST = "playlist/{id}"
    const val ARTIST = "artist/{id}"
    const val PODCAST = "podcast/{id}"
    const val SEE_ALL = "see_all/{id}"
    const val EDIT_PLAYLIST = "edit_playlist?playlistId={playlistId}"

    fun album(id: String) = "album/$id"
    fun playlist(id: String) = "playlist/$id"
    fun artist(id: String) = "artist/$id"
    fun podcast(id: String) = "podcast/$id"
    fun seeAll(id: String) = "see_all/$id"
    fun editPlaylist(id: String?) = if (id == null) "edit_playlist" else "edit_playlist?playlistId=$id"
}

/** Route for tapping any card / library row. */
fun routeFor(ref: MediaRef): String = when (ref.type) {
    MediaType.ALBUM -> Routes.album(ref.id)
    MediaType.ARTIST -> Routes.artist(ref.id)
    MediaType.PODCAST -> Routes.podcast(ref.id)
    MediaType.PLAYLIST -> if (ref.id == "liked") Routes.LIKED_SONGS else Routes.playlist(ref.id)
}
