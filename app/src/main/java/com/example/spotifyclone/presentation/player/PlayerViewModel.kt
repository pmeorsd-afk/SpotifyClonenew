package com.example.spotifyclone.presentation.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spotifyclone.data.MockDataSource
import com.example.spotifyclone.data.model.DeviceInfo
import com.example.spotifyclone.data.model.RepeatMode
import com.example.spotifyclone.data.model.Song
import com.example.spotifyclone.data.repository.MusicRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Single shared playback ViewModel (activity-scoped, injected via Hilt).
 * Audio is fully simulated: a coroutine ticker advances [progress].
 */
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val repository: MusicRepository
) : ViewModel() {

    private val _currentSong = MutableStateFlow<Song?>(MockDataSource.songs.firstOrNull { it.id == "s6" })
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    /** 0f..1f of the current song. */
    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    private val _shuffleEnabled = MutableStateFlow(true)
    val shuffleEnabled: StateFlow<Boolean> = _shuffleEnabled.asStateFlow()

    private val _repeatMode = MutableStateFlow(RepeatMode.OFF)
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    /** Songs the user explicitly queued ("Next in queue"). */
    private val _userQueue = MutableStateFlow<List<Song>>(emptyList())
    val userQueue: StateFlow<List<Song>> = _userQueue.asStateFlow()

    /** Upcoming songs from the current source ("Next from ..."). */
    private val _sourceQueue = MutableStateFlow<List<Song>>(emptyList())
    val sourceQueue: StateFlow<List<Song>> = _sourceQueue.asStateFlow()

    private val _sourceName = MutableStateFlow("Today's Top Hits")
    val sourceName: StateFlow<String> = _sourceName.asStateFlow()

    private val _sourceType = MutableStateFlow("PLAYLIST")
    val sourceType: StateFlow<String> = _sourceType.asStateFlow()

    /** Full-screen player expanded state (mini <-> full). */
    private val _playerExpanded = MutableStateFlow(false)
    val playerExpanded: StateFlow<Boolean> = _playerExpanded.asStateFlow()

    private val _volume = MutableStateFlow(0.7f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val _activeDeviceId = MutableStateFlow("d1")
    val activeDeviceId: StateFlow<String> = _activeDeviceId.asStateFlow()
    val devices: List<DeviceInfo> = MockDataSource.devices

    val likedIds: StateFlow<Set<String>> =
        repository.likedSongIds.stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    private var baseList: List<Song> = MockDataSource.songs
    private var baseIndex: Int = MockDataSource.songs.indexOfFirst { it.id == "s6" }.coerceAtLeast(0)

    init {
        // Simulated playback ticker (no real audio).
        viewModelScope.launch {
            while (isActive) {
                delay(250)
                val song = _currentSong.value ?: continue
                if (!_isPlaying.value) continue
                val increment = 0.25f / song.durationSec
                val next = _progress.value + increment
                if (next >= 1f) onSongEnded() else _progress.value = next
            }
        }
    }

    // ---------------- Public API ----------------

    fun playFromList(songs: List<Song>, startIndex: Int, sourceName: String, sourceType: String = "PLAYLIST") {
        if (songs.isEmpty()) return
        baseList = songs
        baseIndex = startIndex.coerceIn(0, songs.lastIndex)
        _sourceName.value = sourceName
        _sourceType.value = sourceType
        startSong(baseList[baseIndex])
        rebuildSourceQueue()
    }

    fun playSong(song: Song, sourceName: String = "Search") {
        val all = MockDataSource.songs
        val index = all.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        playFromList(all, index, sourceName)
    }

    fun togglePlayPause() {
        if (_currentSong.value == null) return
        _isPlaying.value = !_isPlaying.value
    }

    fun pause() { _isPlaying.value = false }
    fun resume() { if (_currentSong.value != null) _isPlaying.value = true }

    fun next() {
        val queued = _userQueue.value
        if (queued.isNotEmpty()) {
            _userQueue.value = queued.drop(1)
            startSong(queued.first())
            return
        }
        if (baseList.isEmpty()) return
        baseIndex = (baseIndex + 1) % baseList.size
        startSong(baseList[baseIndex])
        rebuildSourceQueue()
    }

    /** Tap = restart if >3% in, otherwise previous track (spec's double-tap behavior collapsed). */
    fun previous() {
        if (_progress.value > 0.03f) {
            _progress.value = 0f
            return
        }
        if (baseList.isEmpty()) return
        baseIndex = (baseIndex - 1 + baseList.size) % baseList.size
        startSong(baseList[baseIndex])
        rebuildSourceQueue()
    }

    fun seekTo(fraction: Float) {
        if (_currentSong.value == null) return
        _progress.value = fraction.coerceIn(0f, 1f)
    }

    fun toggleShuffle() {
        _shuffleEnabled.value = !_shuffleEnabled.value
        rebuildSourceQueue()
    }

    fun cycleRepeatMode() {
        _repeatMode.value = when (_repeatMode.value) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
    }

    fun addToQueue(song: Song) {
        _userQueue.value = _userQueue.value + song
    }

    fun removeFromUserQueue(index: Int) {
        _userQueue.value = _userQueue.value.filterIndexed { i, _ -> i != index }
    }

    fun moveInUserQueue(from: Int, to: Int) {
        val list = _userQueue.value.toMutableList()
        if (from !in list.indices || to !in list.indices) return
        val item = list.removeAt(from)
        list.add(to, item)
        _userQueue.value = list
    }

    fun clearUserQueue() { _userQueue.value = emptyList() }

    fun toggleFavorite(songId: String) {
        viewModelScope.launch { repository.toggleLike(songId) }
    }

    fun isFavorite(songId: String): Boolean = songId in likedIds.value

    fun expandPlayer() { if (_currentSong.value != null) _playerExpanded.value = true }
    fun collapsePlayer() { _playerExpanded.value = false }

    fun setVolume(v: Float) { _volume.value = v.coerceIn(0f, 1f) }

    fun selectDevice(id: String) { _activeDeviceId.value = id }

    // ---------------- Internals ----------------

    private fun startSong(song: Song) {
        _currentSong.value = song
        _progress.value = 0f
        _isPlaying.value = true
        repository.recordPlay(song.id)
    }

    private fun onSongEnded() {
        when (_repeatMode.value) {
            RepeatMode.ONE -> _progress.value = 0f
            RepeatMode.ALL -> next()
            RepeatMode.OFF -> {
                val hasQueued = _userQueue.value.isNotEmpty()
                val hasMore = baseList.isNotEmpty() && baseIndex < baseList.lastIndex
                if (hasQueued || hasMore) next()
                else {
                    _progress.value = 0f
                    _isPlaying.value = false
                }
            }
        }
    }

    private fun rebuildSourceQueue() {
        if (baseList.isEmpty()) {
            _sourceQueue.value = emptyList()
            return
        }
        val upcoming = (baseList.indices)
            .map { (baseIndex + 1 + it) % baseList.size }
            .distinct()
            .filter { it != baseIndex }
            .map { baseList[it] }
        _sourceQueue.value = if (_shuffleEnabled.value) upcoming.shuffled() else upcoming
    }
}
