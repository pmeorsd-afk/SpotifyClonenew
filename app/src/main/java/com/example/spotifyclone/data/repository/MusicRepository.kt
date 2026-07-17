package com.example.spotifyclone.data.repository

import com.example.spotifyclone.data.MockDataSource
import com.example.spotifyclone.data.local.FollowedArtistDao
import com.example.spotifyclone.data.local.FollowedArtistEntity
import com.example.spotifyclone.data.local.LikedSongDao
import com.example.spotifyclone.data.local.LikedSongEntity
import com.example.spotifyclone.data.local.PinnedDao
import com.example.spotifyclone.data.local.PinnedEntity
import com.example.spotifyclone.data.local.PlaylistSongEntity
import com.example.spotifyclone.data.local.RecentPlayDao
import com.example.spotifyclone.data.local.RecentPlayEntity
import com.example.spotifyclone.data.local.SavedAlbumDao
import com.example.spotifyclone.data.local.SavedAlbumEntity
import com.example.spotifyclone.data.local.UserPlaylistDao
import com.example.spotifyclone.data.local.UserPlaylistEntity
import com.example.spotifyclone.data.model.Playlist
import com.example.spotifyclone.data.model.SearchResults
import com.example.spotifyclone.data.model.Song
import com.example.spotifyclone.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MusicRepository @Inject constructor(
    private val likedSongDao: LikedSongDao,
    private val pinnedDao: PinnedDao,
    private val followedArtistDao: FollowedArtistDao,
    private val savedAlbumDao: SavedAlbumDao,
    private val userPlaylistDao: UserPlaylistDao,
    private val recentPlayDao: RecentPlayDao,
    @ApplicationScope private val scope: CoroutineScope
) {

    /** Editorial (mock) playlists the user "has in library" -- in-memory. */
    val savedPlaylistIds = MutableStateFlow(setOf("pl1", "pl5"))

    /** Followed podcast shows -- in-memory. */
    val followedShowIds = MutableStateFlow(setOf("po2"))

    init {
        // First-run seeding so the library is not empty in the demo.
        scope.launch {
            val now = System.currentTimeMillis()
            if (likedSongDao.count("s1") == 0 && likedSongDao.count("s4") == 0) {
                likedSongDao.insert(LikedSongEntity("s1", now - 86_400_000L))
                likedSongDao.insert(LikedSongEntity("s4", now - 3_600_000L))
            }
            if (savedAlbumDao.count("al1") == 0) savedAlbumDao.insert(SavedAlbumEntity("al1", now - 172_800_000L))
            if (savedAlbumDao.count("al4") == 0) savedAlbumDao.insert(SavedAlbumEntity("al4", now - 7_200_000L))
            if (followedArtistDao.count("ar1") == 0) followedArtistDao.insert(FollowedArtistEntity("ar1", now - 259_200_000L))
            if (followedArtistDao.count("ar4") == 0) followedArtistDao.insert(FollowedArtistEntity("ar4", now - 10_800_000L))
            if (pinnedDao.count("PLAYLIST:liked") == 0) pinnedDao.insert(PinnedEntity("PLAYLIST:liked", now))
        }
    }

    // ---------------- Liked songs ----------------
    val likedSongIds: Flow<Set<String>> = likedSongDao.observeAll().map { list -> list.map { it.songId }.toSet() }

    val likedSongs: Flow<List<Song>> = likedSongDao.observeAll().map { list ->
        list.mapNotNull { MockDataSource.songById(it.songId) }
    }

    suspend fun toggleLike(songId: String) {
        if (likedSongDao.count(songId) > 0) likedSongDao.delete(songId)
        else likedSongDao.insert(LikedSongEntity(songId, System.currentTimeMillis()))
    }

    // ---------------- Pins ----------------
    val pinnedKeys: Flow<Set<String>> = pinnedDao.observeAll().map { list -> list.map { it.key }.toSet() }

    suspend fun togglePin(key: String) {
        if (pinnedDao.count(key) > 0) pinnedDao.delete(key)
        else pinnedDao.insert(PinnedEntity(key, System.currentTimeMillis()))
    }

    // ---------------- Follows / saved ----------------
    val followedArtistIds: Flow<Set<String>> = followedArtistDao.observeAll().map { list -> list.map { it.artistId }.toSet() }

    suspend fun toggleFollowArtist(artistId: String) {
        if (followedArtistDao.count(artistId) > 0) followedArtistDao.delete(artistId)
        else followedArtistDao.insert(FollowedArtistEntity(artistId, System.currentTimeMillis()))
    }

    val savedAlbumIds: Flow<Set<String>> = savedAlbumDao.observeAll().map { list -> list.map { it.albumId }.toSet() }

    suspend fun toggleSavedAlbum(albumId: String) {
        if (savedAlbumDao.count(albumId) > 0) savedAlbumDao.delete(albumId)
        else savedAlbumDao.insert(SavedAlbumEntity(albumId, System.currentTimeMillis()))
    }

    fun toggleSavedPlaylist(playlistId: String) {
        savedPlaylistIds.value =
            if (playlistId in savedPlaylistIds.value) savedPlaylistIds.value - playlistId
            else savedPlaylistIds.value + playlistId
    }

    fun toggleFollowShow(showId: String) {
        followedShowIds.value =
            if (showId in followedShowIds.value) followedShowIds.value - showId
            else followedShowIds.value + showId
    }

    // ---------------- User playlists ----------------
    val userPlaylists: Flow<List<Playlist>> =
        combine(userPlaylistDao.observeAll(), userPlaylistDao.observeAllSongs()) { playlists, songs ->
            playlists.map { p ->
                val ids = songs.filter { it.playlistId == p.id }.sortedBy { it.position }.map { it.songId }
                Playlist(p.id, p.title, p.description, ids, "You", editable = true, colorIndex = p.colorIndex)
            }
        }

    fun userPlaylistFlow(id: String): Flow<Playlist?> =
        combine(userPlaylistDao.observeById(id), userPlaylistDao.observeSongs(id)) { entity, songs ->
            entity?.let {
                Playlist(it.id, it.title, it.description, songs.map { s -> s.songId }, "You", true, it.colorIndex)
            }
        }

    suspend fun createPlaylist(title: String, description: String, songIds: List<String>): String {
        val id = "up-" + UUID.randomUUID().toString().take(8)
        val colorIndex = (title.hashCode() and 0x7fffffff) % 24
        userPlaylistDao.upsert(UserPlaylistEntity(id, title.ifBlank { "My Playlist" }, description, colorIndex, System.currentTimeMillis()))
        userPlaylistDao.upsertSongs(songIds.mapIndexed { i, s -> PlaylistSongEntity(id, s, i) })
        return id
    }

    suspend fun updatePlaylist(id: String, title: String, description: String, songIds: List<String>) {
        val existing = MockDataSource.playlistById(id)
        if (existing != null) return // editorial playlists are read-only
        val colorIndex = (title.hashCode() and 0x7fffffff) % 24
        userPlaylistDao.upsert(UserPlaylistEntity(id, title.ifBlank { "My Playlist" }, description, colorIndex, System.currentTimeMillis()))
        userPlaylistDao.clearSongs(id)
        userPlaylistDao.upsertSongs(songIds.mapIndexed { i, s -> PlaylistSongEntity(id, s, i) })
    }

    suspend fun addSongToPlaylist(playlistId: String, songId: String) {
        // Monotonically increasing position keeps append-order without a read.
        val position = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        userPlaylistDao.upsertSongs(listOf(PlaylistSongEntity(playlistId, songId, position)))
    }

    suspend fun removeSongFromPlaylist(playlistId: String, songId: String) {
        userPlaylistDao.removeSong(playlistId, songId)
    }

    suspend fun deletePlaylist(id: String) {
        userPlaylistDao.clearSongs(id)
        userPlaylistDao.delete(id)
    }

    // ---------------- Recents ----------------
    val recentSongs: Flow<List<Song>> = recentPlayDao.observeRecent().map { list ->
        list.mapNotNull { MockDataSource.songById(it.songId) }
    }

    fun recordPlay(songId: String) {
        scope.launch { recentPlayDao.insert(RecentPlayEntity(songId, System.currentTimeMillis())) }
    }

    // ---------------- Catalog passthrough ----------------
    fun search(query: String): SearchResults = MockDataSource.search(query)

    fun playlistFlow(id: String): Flow<Playlist?> {
        val editorial = MockDataSource.playlistById(id)
        return if (editorial != null) {
            MutableStateFlow<Playlist?>(editorial)
        } else {
            userPlaylistFlow(id)
        }
    }
}
