package com.example.spotifyclone.presentation.album

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spotifyclone.data.MockDataSource
import com.example.spotifyclone.data.model.Album
import com.example.spotifyclone.data.model.Playlist
import com.example.spotifyclone.data.model.Song
import com.example.spotifyclone.data.repository.MusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Shared state holder for both the Album and Playlist detail screens. */
@HiltViewModel
class CollectionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: MusicRepository
) : ViewModel() {

    val id: String = savedStateHandle.get<String>("id") ?: ""

    val album: Album? = MockDataSource.albumById(id)

    val playlist: StateFlow<Playlist?> =
        repository.playlistFlow(id).stateIn(viewModelScope, SharingStarted.Eagerly, MockDataSource.playlistById(id))

    val likedIds: StateFlow<Set<String>> =
        repository.likedSongIds.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val albumSaved: StateFlow<Boolean> =
        repository.savedAlbumIds.map { id in it }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val playlistSaved: StateFlow<Boolean> =
        repository.savedPlaylistIds.map { id in it }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val userPlaylists: StateFlow<List<Playlist>> =
        repository.userPlaylists.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun songsForAlbum(): List<Song> = MockDataSource.songsForAlbum(id)

    fun songsFor(playlist: Playlist): List<Song> = MockDataSource.songsForPlaylist(playlist)

    fun toggleLikeSong(songId: String) = viewModelScope.launch { repository.toggleLike(songId) }

    fun toggleSaveAlbum() = viewModelScope.launch { repository.toggleSavedAlbum(id) }

    fun toggleSavePlaylist() = repository.toggleSavedPlaylist(id)

    fun addSongToUserPlaylist(playlistId: String, songId: String) =
        viewModelScope.launch { repository.addSongToPlaylist(playlistId, songId) }

    fun moreByArtist(artistId: String): List<Album> = MockDataSource.albumsByArtist(artistId)

    fun fansAlsoLike(artistId: String) = MockDataSource.relatedArtists(artistId)
}
