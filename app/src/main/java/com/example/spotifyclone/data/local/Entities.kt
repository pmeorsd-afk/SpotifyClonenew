package com.example.spotifyclone.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "liked_songs")
data class LikedSongEntity(
    @PrimaryKey val songId: String,
    val likedAt: Long
)

@Entity(tableName = "pinned_items")
data class PinnedEntity(
    /** "type:id" e.g. "PLAYLIST:pl1", or the special "PLAYLIST:liked". */
    @PrimaryKey val key: String,
    val pinnedAt: Long
)

@Entity(tableName = "followed_artists")
data class FollowedArtistEntity(
    @PrimaryKey val artistId: String,
    val followedAt: Long
)

@Entity(tableName = "saved_albums")
data class SavedAlbumEntity(
    @PrimaryKey val albumId: String,
    val savedAt: Long
)

@Entity(tableName = "user_playlists")
data class UserPlaylistEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val colorIndex: Int,
    val createdAt: Long
)

@Entity(tableName = "playlist_songs", primaryKeys = ["playlistId", "songId"])
data class PlaylistSongEntity(
    val playlistId: String,
    val songId: String,
    val position: Int
)

@Entity(tableName = "recent_plays")
data class RecentPlayEntity(
    @PrimaryKey val songId: String,
    val playedAt: Long
)
