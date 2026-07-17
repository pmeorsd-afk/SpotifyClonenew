package com.example.spotifyclone.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LikedSongDao {
    @Query("SELECT * FROM liked_songs ORDER BY likedAt DESC")
    fun observeAll(): Flow<List<LikedSongEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: LikedSongEntity)

    @Query("DELETE FROM liked_songs WHERE songId = :songId")
    suspend fun delete(songId: String)

    @Query("SELECT COUNT(*) FROM liked_songs WHERE songId = :songId")
    suspend fun count(songId: String): Int
}

@Dao
interface PinnedDao {
    @Query("SELECT * FROM pinned_items")
    fun observeAll(): Flow<List<PinnedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: PinnedEntity)

    @Query("DELETE FROM pinned_items WHERE `key` = :key")
    suspend fun delete(key: String)

    @Query("SELECT COUNT(*) FROM pinned_items WHERE `key` = :key")
    suspend fun count(key: String): Int
}

@Dao
interface FollowedArtistDao {
    @Query("SELECT * FROM followed_artists")
    fun observeAll(): Flow<List<FollowedArtistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FollowedArtistEntity)

    @Query("DELETE FROM followed_artists WHERE artistId = :artistId")
    suspend fun delete(artistId: String)

    @Query("SELECT COUNT(*) FROM followed_artists WHERE artistId = :artistId")
    suspend fun count(artistId: String): Int
}

@Dao
interface SavedAlbumDao {
    @Query("SELECT * FROM saved_albums")
    fun observeAll(): Flow<List<SavedAlbumEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SavedAlbumEntity)

    @Query("DELETE FROM saved_albums WHERE albumId = :albumId")
    suspend fun delete(albumId: String)

    @Query("SELECT COUNT(*) FROM saved_albums WHERE albumId = :albumId")
    suspend fun count(albumId: String): Int
}

@Dao
interface UserPlaylistDao {
    @Query("SELECT * FROM user_playlists ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<UserPlaylistEntity>>

    @Query("SELECT * FROM user_playlists WHERE id = :id")
    fun observeById(id: String): Flow<UserPlaylistEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: UserPlaylistEntity)

    @Query("DELETE FROM user_playlists WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM playlist_songs WHERE playlistId = :playlistId ORDER BY position ASC")
    fun observeSongs(playlistId: String): Flow<List<PlaylistSongEntity>>

    @Query("SELECT * FROM playlist_songs")
    fun observeAllSongs(): Flow<List<PlaylistSongEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSongs(entities: List<PlaylistSongEntity>)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId")
    suspend fun clearSongs(playlistId: String)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeSong(playlistId: String, songId: String)
}

@Dao
interface RecentPlayDao {
    @Query("SELECT * FROM recent_plays ORDER BY playedAt DESC LIMIT 20")
    fun observeRecent(): Flow<List<RecentPlayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RecentPlayEntity)
}
