package com.example.spotifyclone.data.model

enum class MediaType { ALBUM, PLAYLIST, ARTIST, PODCAST }

enum class RepeatMode { OFF, ALL, ONE }

enum class DeviceKind { PHONE, SPEAKER, TV, LAPTOP }

/** Lightweight reference used by cards, home sections, search results & library rows. */
data class MediaRef(
    val id: String,
    val type: MediaType,
    val title: String,
    val subtitle: String,
    val colorIndex: Int,
    val circular: Boolean = false
)

data class Artist(
    val id: String,
    val name: String,
    val monthlyListeners: Long,
    val bio: String,
    val colorIndex: Int
) {
    fun toRef() = MediaRef(id, MediaType.ARTIST, name, "Artist", colorIndex, circular = true)
}

data class Album(
    val id: String,
    val title: String,
    val artistId: String,
    val artistName: String,
    val year: Int,
    val genre: String,
    val colorIndex: Int
) {
    fun toRef() = MediaRef(id, MediaType.ALBUM, title, artistName, colorIndex)
}

data class Song(
    val id: String,
    val title: String,
    val artistName: String,
    val artistId: String,
    val albumId: String,
    val albumName: String,
    val durationSec: Int,
    val explicit: Boolean,
    val plays: Long,
    val colorIndex: Int
)

data class Playlist(
    val id: String,
    val title: String,
    val description: String,
    val songIds: List<String>,
    val owner: String,
    val editable: Boolean,
    val colorIndex: Int
) {
    fun toRef() = MediaRef(id, MediaType.PLAYLIST, title, "Playlist • $owner", colorIndex)
}

data class PodcastShow(
    val id: String,
    val name: String,
    val publisher: String,
    val description: String,
    val rating: Double,
    val colorIndex: Int
) {
    fun toRef() = MediaRef(id, MediaType.PODCAST, name, "Podcast • $publisher", colorIndex)
}

data class Episode(
    val id: String,
    val showId: String,
    val title: String,
    val description: String,
    val dateLabel: String,
    val durationMin: Int,
    /** 0f = unplayed, 1f = fully played, in-between = resumable. */
    val progress: Float
)

data class CategoryItem(val name: String, val colorIndex: Int)

enum class NotificationKind { NEW_RELEASE, FRIEND, PLAYLIST_UPDATE }

data class AppNotification(
    val id: String,
    val kind: NotificationKind,
    val title: String,
    val body: String,
    val timeLabel: String
)

data class DeviceInfo(
    val id: String,
    val name: String,
    val kind: DeviceKind
)

data class HomeSection(
    val id: String,
    val title: String,
    val items: List<MediaRef>
)

data class Profile(val id: String, val name: String, val colorIndex: Int)

data class SearchResults(
    val top: MediaRef?,
    val songs: List<Song>,
    val artists: List<Artist>,
    val albums: List<Album>,
    val playlists: List<Playlist>,
    val podcasts: List<PodcastShow>,
    val profiles: List<Profile>
) {
    val isEmpty: Boolean
        get() = top == null && songs.isEmpty() && artists.isEmpty() && albums.isEmpty() &&
                playlists.isEmpty() && podcasts.isEmpty() && profiles.isEmpty()
}

enum class LibrarySort(val label: String) {
    RECENTS("Recents"),
    RECENTLY_ADDED("Recently added"),
    ALPHABETICAL("Alphabetical"),
    CREATOR("Creator")
}

enum class LibraryFilter(val label: String) {
    PLAYLISTS("Playlists"),
    ALBUMS("Albums"),
    ARTISTS("Artists"),
    PODCASTS("Podcasts & Shows"),
    DOWNLOADED("Downloaded")
}

data class LibraryEntry(
    val ref: MediaRef,
    val creator: String,
    val pinned: Boolean,
    val downloaded: Boolean,
    val lastPlayedAt: Long,
    val addedAt: Long
)

fun Song.toRef() = MediaRef(id, MediaType.ALBUM, title, artistName, colorIndex)

fun formatDuration(totalSec: Int): String {
    val m = totalSec / 60
    val s = totalSec % 60
    return "%d:%02d".format(m, s)
}

fun formatPlays(plays: Long): String {
    return when {
        plays >= 1_000_000_000 -> "%.1fB".format(plays / 1_000_000_000.0)
        plays >= 1_000_000 -> "%,d".format(plays)
        else -> plays.toString()
    }
}

fun formatListeners(listeners: Long): String = "%,d monthly listeners".format(listeners)
