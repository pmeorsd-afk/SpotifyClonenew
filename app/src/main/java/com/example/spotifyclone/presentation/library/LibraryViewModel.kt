package com.example.spotifyclone.presentation.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spotifyclone.data.MockDataSource
import com.example.spotifyclone.data.model.LibraryEntry
import com.example.spotifyclone.data.model.LibraryFilter
import com.example.spotifyclone.data.model.LibrarySort
import com.example.spotifyclone.data.model.MediaRef
import com.example.spotifyclone.data.model.MediaType
import com.example.spotifyclone.data.repository.MusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: MusicRepository
) : ViewModel() {

    val filter = MutableStateFlow<LibraryFilter?>(null)
    val sort = MutableStateFlow(LibrarySort.RECENTS)
    val gridMode = MutableStateFlow(false)
    val filterText = MutableStateFlow("")

    private data class Sources(
        val liked: Int,
        val pins: Set<String>,
        val follows: Set<String>,
        val savedAlbums: Set<String>,
        val userPlaylists: List<com.example.spotifyclone.data.model.Playlist>,
        val savedPlaylists: Set<String>,
        val followedShows: Set<String>
    )

    private val sources = combine(
        repository.likedSongs,
        repository.pinnedKeys,
        repository.followedArtistIds,
        repository.savedAlbumIds,
        repository.userPlaylists
    ) { liked, pins, follows, savedAlbums, userPlaylists ->
        Sources(liked.size, pins, follows, savedAlbums, userPlaylists, emptySet(), emptySet())
    }.combine(repository.savedPlaylistIds) { s, savedPl -> s.copy(savedPlaylists = savedPl) }
        .combine(repository.followedShowIds) { s, shows -> s.copy(followedShows = shows) }

    val entries: StateFlow<List<LibraryEntry>> = combine(
        sources, filter, sort, filterText
    ) { src, filter, sort, text ->
        buildEntries(src)
            .filter { entry ->
                when (filter) {
                    null -> true
                    LibraryFilter.PLAYLISTS -> entry.ref.type == MediaType.PLAYLIST
                    LibraryFilter.ALBUMS -> entry.ref.type == MediaType.ALBUM
                    LibraryFilter.ARTISTS -> entry.ref.type == MediaType.ARTIST
                    LibraryFilter.PODCASTS -> entry.ref.type == MediaType.PODCAST
                    LibraryFilter.DOWNLOADED -> entry.downloaded
                }
            }
            .filter { text.isBlank() || it.ref.title.contains(text, ignoreCase = true) }
            .sortedWith(
                compareByDescending<LibraryEntry> { it.pinned }.thenComparator { a, b ->
                    when (sort) {
                        LibrarySort.RECENTS -> b.lastPlayedAt.compareTo(a.lastPlayedAt)
                        LibrarySort.RECENTLY_ADDED -> b.addedAt.compareTo(a.addedAt)
                        LibrarySort.ALPHABETICAL -> a.ref.title.compareTo(b.ref.title, ignoreCase = true)
                        LibrarySort.CREATOR -> a.creator.compareTo(b.creator, ignoreCase = true)
                    }
                }
            )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private fun buildEntries(src: Sources): List<LibraryEntry> {
        val now = System.currentTimeMillis()
        val list = mutableListOf<LibraryEntry>()

        // Liked Songs pseudo-playlist
        list += LibraryEntry(
            ref = MediaRef("liked", MediaType.PLAYLIST, "Liked Songs", "Playlist • ${src.liked} songs", 4),
            creator = "You",
            pinned = "PLAYLIST:liked" in src.pins,
            downloaded = true,
            lastPlayedAt = now - 1_000,
            addedAt = 0
        )

        src.userPlaylists.forEach { p ->
            list += LibraryEntry(
                ref = MediaRef(p.id, MediaType.PLAYLIST, p.title, "Playlist • You", p.colorIndex),
                creator = "You",
                pinned = "PLAYLIST:${p.id}" in src.pins,
                downloaded = false,
                lastPlayedAt = now - 5_000,
                addedAt = now
            )
        }

        src.savedPlaylists.forEach { id ->
            MockDataSource.playlistById(id)?.let { p ->
                list += LibraryEntry(
                    ref = p.toRef(),
                    creator = p.owner,
                    pinned = "PLAYLIST:${p.id}" in src.pins,
                    downloaded = p.id == "pl1",
                    lastPlayedAt = now - 60_000 - p.id.hashCode().mod(100_000),
                    addedAt = now - 400_000
                )
            }
        }

        src.savedAlbums.forEach { id ->
            MockDataSource.albumById(id)?.let { a ->
                list += LibraryEntry(
                    ref = a.toRef().copy(subtitle = "Album • ${a.artistName}"),
                    creator = a.artistName,
                    pinned = "ALBUM:${a.id}" in src.pins,
                    downloaded = a.id == "al1",
                    lastPlayedAt = now - 120_000 - a.id.hashCode().mod(100_000),
                    addedAt = now - 800_000
                )
            }
        }

        src.follows.forEach { id ->
            MockDataSource.artistById(id)?.let { a ->
                list += LibraryEntry(
                    ref = a.toRef(),
                    creator = a.name,
                    pinned = "ARTIST:${a.id}" in src.pins,
                    downloaded = false,
                    lastPlayedAt = now - 300_000 - a.id.hashCode().mod(100_000),
                    addedAt = now - 1_500_000
                )
            }
        }

        src.followedShows.forEach { id ->
            MockDataSource.podcastById(id)?.let { show ->
                list += LibraryEntry(
                    ref = show.toRef(),
                    creator = show.publisher,
                    pinned = "PODCAST:${show.id}" in src.pins,
                    downloaded = false,
                    lastPlayedAt = now - 500_000,
                    addedAt = now - 2_000_000
                )
            }
        }
        return list
    }

    fun togglePin(entry: LibraryEntry) {
        val key = "${entry.ref.type.name}:${entry.ref.id}"
        viewModelScope.launch { repository.togglePin(key) }
    }

    fun removeFromLibrary(entry: LibraryEntry) {
        viewModelScope.launch {
            when (entry.ref.type) {
                MediaType.ALBUM -> repository.toggleSavedAlbum(entry.ref.id)
                MediaType.ARTIST -> repository.toggleFollowArtist(entry.ref.id)
                MediaType.PODCAST -> repository.toggleFollowShow(entry.ref.id)
                MediaType.PLAYLIST -> {
                    if (entry.ref.id == "liked") return@launch
                    if (MockDataSource.playlistById(entry.ref.id) != null) repository.toggleSavedPlaylist(entry.ref.id)
                    else repository.deletePlaylist(entry.ref.id)
                }
            }
        }
    }
}
