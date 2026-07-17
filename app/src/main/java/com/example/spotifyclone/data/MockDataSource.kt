package com.example.spotifyclone.data

import com.example.spotifyclone.data.model.Album
import com.example.spotifyclone.data.model.AppNotification
import com.example.spotifyclone.data.model.Artist
import com.example.spotifyclone.data.model.CategoryItem
import com.example.spotifyclone.data.model.DeviceInfo
import com.example.spotifyclone.data.model.DeviceKind
import com.example.spotifyclone.data.model.Episode
import com.example.spotifyclone.data.model.HomeSection
import com.example.spotifyclone.data.model.MediaRef
import com.example.spotifyclone.data.model.MediaType
import com.example.spotifyclone.data.model.NotificationKind
import com.example.spotifyclone.data.model.Playlist
import com.example.spotifyclone.data.model.PodcastShow
import com.example.spotifyclone.data.model.Profile
import com.example.spotifyclone.data.model.SearchResults
import com.example.spotifyclone.data.model.Song
import com.example.spotifyclone.data.model.toRef

/**
 * Single source of the simulated catalog. Five songs are reused across every
 * screen (home, search, library, queue, liked songs...), exactly as the spec asks.
 * No real audio and no real lyrics are bundled -- everything is placeholder data.
 */
object MockDataSource {

    // ---------------- Artists ----------------
    val artists = listOf(
        Artist(
            "ar1", "The Weeknd", 107_412_356,
            "Placeholder bio: a chart-topping singer, songwriter and producer known for " +
                "moody, cinematic pop and R&B. This text is demo copy for the clone app.",
            0
        ),
        Artist(
            "ar2", "Dua Lipa", 82_664_210,
            "Placeholder bio: a pop artist celebrated for disco-inflected dance records " +
                "and global hits. This text is demo copy for the clone app.",
            5
        ),
        Artist(
            "ar3", "Justin Bieber", 74_120_884,
            "Placeholder bio: a pop superstar whose catalog spans dance-pop and R&B. " +
                "This text is demo copy for the clone app.",
            11
        ),
        Artist(
            "ar4", "Olivia Rodrigo", 51_338_402,
            "Placeholder bio: a singer-songwriter mixing pop-punk energy with confessional " +
                "ballads. This text is demo copy for the clone app.",
            10
        ),
        Artist(
            "ar5", "The Kid LAROI", 33_905_177,
            "Placeholder bio: an Australian artist blending melodic rap and pop hooks. " +
                "This text is demo copy for the clone app.",
            16
        ),
        Artist(
            "ar6", "Daniel Caesar", 18_244_951,
            "Placeholder bio: a soulful vocalist known for smooth, guitar-led R&B. " +
                "This text is demo copy for the clone app.",
            21
        ),
        Artist(
            "ar7", "ישי ריבו", 477_600,
            "ישי ריבו נולד וגדל בצרפת, ועלה לישראל בגיל 8. בתחילה התגורר בכפר אדומים, לאחר מכן המשפחה עברה תהליך של התקרבות ומשפחתו התחרדה ועברה לתל ציון. הוא התחנך במוסדות חרדיים ולמד...",
            12
        )
    )

    // ---------------- Albums ----------------
    val albums = listOf(
        Album("al1", "After Hours", "ar1", "The Weeknd", 2020, "Pop", 20),
        Album("al2", "Future Nostalgia", "ar2", "Dua Lipa", 2020, "Dance Pop", 5),
        Album("al3", "Justice", "ar3", "Justin Bieber", 2021, "Pop", 11),
        Album("al4", "SOUR", "ar4", "Olivia Rodrigo", 2021, "Pop Rock", 10),
        Album("al5", "F*CK LOVE 3", "ar5", "The Kid LAROI", 2021, "Hip-Hop", 16),
        Album("al6", "שטח אפור", "ar7", "ישי ריבו", 2018, "Israeli Pop", 12)
    )

    // ---------------- The 5 songs ----------------
    val songs = listOf(
        Song("s1", "Blinding Lights", "The Weeknd", "ar1", "al1", "After Hours", 202, false, 4_213_998_054, 20),
        Song("s2", "Levitating", "Dua Lipa", "ar2", "al2", "Future Nostalgia", 203, false, 2_101_337_420, 5),
        Song("s3", "Peaches", "Justin Bieber ft. Daniel Caesar", "ar3", "al3", "Justice", 198, true, 1_744_902_318, 11),
        Song("s4", "Good 4 U", "Olivia Rodrigo", "ar4", "al4", "SOUR", 178, true, 2_356_114_907, 10),
        Song("s5", "Stay", "The Kid LAROI & Justin Bieber", "ar5", "al5", "F*CK LOVE 3", 141, true, 3_048_557_112, 16),
        Song("s6", "לשוב הביתה", "ישי ריבו", "ar7", "al6", "שטח אפור", 197, false, 84_120_884, 12)
    )

    // ---------------- Editorial playlists ----------------
    val playlists = listOf(
        Playlist("pl1", "Today's Top Hits", "The hottest tracks right now.", listOf("s6", "s1", "s2", "s3", "s4", "s5"), "Spotify", false, 15),
        Playlist("pl2", "Chill Mix", "Ease into the evening.", listOf("s3", "s2", "s5"), "Spotify", false, 9),
        Playlist("pl3", "Pop Rising", "Who's next in pop.", listOf("s4", "s5", "s1"), "Spotify", false, 14),
        Playlist("pl4", "Workout Energy", "Keep the pace up.", listOf("s1", "s4", "s2"), "Spotify", false, 3),
        Playlist("pl5", "Daily Mix 1", "The Weeknd, Dua Lipa and more.", listOf("s6", "s1", "s2", "s4", "s5", "s3"), "Spotify", false, 19),
        Playlist("pl6", "Discover Weekly", "Your weekly mixtape of fresh music.", listOf("s5", "s3", "s1"), "Spotify", false, 1)
    )

    // ---------------- Podcasts ----------------
    val podcasts = listOf(
        PodcastShow("po1", "Tech Waves", "Wavelength Studio", "Placeholder description: weekly conversations about technology, product design and the future of software.", 4.7, 2),
        PodcastShow("po2", "Mindful Mornings", "Calm Air Media", "Placeholder description: short daily episodes to start the morning focused and relaxed.", 4.9, 6)
    )

    val episodes = listOf(
        Episode("ep1", "po1", "The Rise of On-Device AI", "Placeholder summary of an episode about running models on phones.", "Jul 12", 42, 0f),
        Episode("ep2", "po1", "Designing for Attention", "Placeholder summary about product design and focus.", "Jul 5", 38, 0.45f),
        Episode("ep3", "po1", "Interview: Building an Indie App", "Placeholder summary of a founder interview.", "Jun 28", 55, 1f),
        Episode("ep4", "po1", "The State of Wearables", "Placeholder summary about wearables in 2026.", "Jun 21", 47, 0f),
        Episode("ep5", "po2", "Five Minutes of Stillness", "Placeholder summary of a short guided session.", "Jul 14", 6, 1f),
        Episode("ep6", "po2", "Breathing Through Stress", "Placeholder summary of a breathing exercise.", "Jul 13", 8, 0.2f),
        Episode("ep7", "po2", "A Gentle Start", "Placeholder summary of a morning wind-up.", "Jul 12", 7, 0f)
    )

    // ---------------- Search categories ----------------
    val categories = listOf(
        "Podcasts", "Live Events", "Made For You", "New Releases", "Pop", "Hip-Hop",
        "Rock", "Latin", "Dance/Electronic", "R&B", "K-Pop", "Country", "Indie",
        "Classical", "Jazz", "Metal", "Punk", "Blues", "Soul", "Reggae", "Mood",
        "Workout", "Focus", "Sleep", "Party"
    ).mapIndexed { i, name -> CategoryItem(name, i) }

    // ---------------- Notifications ----------------
    val notifications = listOf(
        AppNotification("n1", NotificationKind.NEW_RELEASE, "New release", "The Weeknd released a new single.", "2h"),
        AppNotification("n2", NotificationKind.FRIEND, "Friend activity", "Maya added Levitating to her playlist.", "5h"),
        AppNotification("n3", NotificationKind.PLAYLIST_UPDATE, "Playlist update", "Today's Top Hits was updated with 5 songs.", "1d"),
        AppNotification("n4", NotificationKind.NEW_RELEASE, "New release", "Olivia Rodrigo dropped a new album.", "2d"),
        AppNotification("n5", NotificationKind.FRIEND, "Friend activity", "Daniel started following you.", "4d")
    )

    // ---------------- Devices (Spotify Connect simulation) ----------------
    val devices = listOf(
        DeviceInfo("d1", "This phone", DeviceKind.PHONE),
        DeviceInfo("d2", "Living Room TV", DeviceKind.TV),
        DeviceInfo("d3", "Kitchen Speaker", DeviceKind.SPEAKER),
        DeviceInfo("d4", "MacBook Pro", DeviceKind.LAPTOP)
    )

    val profiles = listOf(
        Profile("u1", "Maya Levi", 7),
        Profile("u2", "Alex Doe", 12)
    )

    // ---------------- Lookup helpers ----------------
    fun songById(id: String): Song? = songs.firstOrNull { it.id == id }
    fun albumById(id: String): Album? = albums.firstOrNull { it.id == id }
    fun artistById(id: String): Artist? = artists.firstOrNull { it.id == id }
    fun playlistById(id: String): Playlist? = playlists.firstOrNull { it.id == id }
    fun podcastById(id: String): PodcastShow? = podcasts.firstOrNull { it.id == id }
    fun episodesFor(showId: String): List<Episode> = episodes.filter { it.showId == showId }

    /** Album tracklist: its lead single first, then the rest of the catalog as filler tracks. */
    fun songsForAlbum(albumId: String): List<Song> {
        val lead = songs.filter { it.albumId == albumId }
        val rest = songs.filter { it.albumId != albumId }
        return lead + rest
    }

    fun songsForPlaylist(p: Playlist): List<Song> = p.songIds.mapNotNull { songById(it) }

    fun albumsByArtist(artistId: String): List<Album> {
        val own = albums.filter { it.artistId == artistId }
        val rest = albums.filter { it.artistId != artistId }
        return own + rest.take(3)
    }

    fun topSongsForArtist(artistId: String): List<Song> {
        val own = songs.filter { it.artistId == artistId || it.artistName.contains(artistById(artistId)?.name ?: "@@") }
        val rest = songs.filter { it !in own }
        return (own + rest).take(5)
    }

    fun relatedArtists(artistId: String): List<Artist> = artists.filter { it.id != artistId }

    // ---------------- Home feed ----------------
    fun quickAccess(): List<MediaRef> = listOf(
        Playlist("liked", "Liked Songs", "", emptyList(), "You", false, 4).toRef().copy(type = MediaType.PLAYLIST),
        playlists[0].toRef(),
        albums[0].toRef(),
        playlists[4].toRef(),
        albums[3].toRef(),
        playlists[1].toRef()
    )

    fun homeSections(): List<HomeSection> = listOf(
        HomeSection("recent", "Recently played", listOf(albums[0].toRef(), playlists[0].toRef(), albums[3].toRef(), artists[1].toRef(), playlists[3].toRef(), albums[4].toRef())),
        HomeSection("mixes", "Your top mixes", listOf(playlists[4].toRef(), playlists[1].toRef(), playlists[2].toRef(), playlists[5].toRef(), playlists[3].toRef())),
        HomeSection("jump", "Jump back in", listOf(albums[2].toRef(), albums[1].toRef(), playlists[0].toRef(), artists[0].toRef(), albums[4].toRef())),
        HomeSection("stations", "Recommended stations", listOf(artists[0].toRef().copy(circular = false, subtitle = "Radio"), artists[3].toRef().copy(circular = false, subtitle = "Radio"), artists[2].toRef().copy(circular = false, subtitle = "Radio"), artists[1].toRef().copy(circular = false, subtitle = "Radio"))),
        HomeSection("morelike", "More like The Weeknd", listOf(albums[0].toRef(), artists[2].toRef(), artists[4].toRef(), playlists[2].toRef(), albums[1].toRef())),
        HomeSection("unique", "Uniquely yours", listOf(playlists[5].toRef(), playlists[4].toRef(), playlists[1].toRef(), playlists[3].toRef()))
    )

    fun sectionById(id: String): HomeSection? = homeSections().firstOrNull { it.id == id }

    // ---------------- Placeholder lyrics (NOT real lyrics) ----------------
    fun lyricsFor(song: Song): List<String> {
        val lineCount = 16
        return List(lineCount) { i ->
            when (i % 4) {
                0 -> "Placeholder lyric line ${i + 1}"
                1 -> "(demo lyrics for \"${song.title}\")"
                2 -> "La la la, la la la"
                else -> "Real lyrics are not included in this clone"
            }
        }
    }

    // ---------------- Search ----------------
    fun search(rawQuery: String): SearchResults {
        val q = rawQuery.trim().lowercase()
        if (q.isEmpty()) return SearchResults(null, emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList())
        val s = songs.filter { it.title.lowercase().contains(q) || it.artistName.lowercase().contains(q) }
        val ar = artists.filter { it.name.lowercase().contains(q) }
        val al = albums.filter { it.title.lowercase().contains(q) || it.artistName.lowercase().contains(q) }
        val pl = playlists.filter { it.title.lowercase().contains(q) }
        val po = podcasts.filter { it.name.lowercase().contains(q) || it.publisher.lowercase().contains(q) }
        val pr = profiles.filter { it.name.lowercase().contains(q) }
        val top: MediaRef? = when {
            ar.isNotEmpty() -> ar.first().toRef()
            s.isNotEmpty() -> s.first().toRef().copy(subtitle = "Song • " + s.first().artistName)
            al.isNotEmpty() -> al.first().toRef()
            pl.isNotEmpty() -> pl.first().toRef()
            po.isNotEmpty() -> po.first().toRef()
            else -> null
        }
        return SearchResults(top, s, ar, al, pl, po, pr)
    }
}
