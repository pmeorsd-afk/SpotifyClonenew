package com.example.spotifyclone.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        LikedSongEntity::class,
        PinnedEntity::class,
        FollowedArtistEntity::class,
        SavedAlbumEntity::class,
        UserPlaylistEntity::class,
        PlaylistSongEntity::class,
        RecentPlayEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SpotifyDatabase : RoomDatabase() {
    abstract fun likedSongDao(): LikedSongDao
    abstract fun pinnedDao(): PinnedDao
    abstract fun followedArtistDao(): FollowedArtistDao
    abstract fun savedAlbumDao(): SavedAlbumDao
    abstract fun userPlaylistDao(): UserPlaylistDao
    abstract fun recentPlayDao(): RecentPlayDao
}
