# Spotify Clone — Kotlin + Jetpack Compose

A pixel-inspired Spotify clone built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Hilt**, **Room** and **Navigation Compose**, following an MVVM + Clean-Architecture-style structure. All content is mock data and playback is simulated — there is **no real audio**.

> **Disclaimer:** This project is for **educational purposes only**. It is not affiliated with, endorsed by, or connected to Spotify AB in any way. "Spotify" and related trademarks belong to Spotify AB. Do not distribute this app, publish it to any store, or use Spotify branding/assets with it.

---

## How to run

1. Open the project folder in **Android Studio Hedgehog (2023.1.1) or newer** with **JDK 17**.
2. The Gradle wrapper **JAR is intentionally not bundled** (binary file). Either:
   - Let Android Studio configure Gradle when prompted ("Use Gradle from: 'gradle-wrapper.properties'" → it downloads Gradle 8.2 automatically), **or**
   - From a terminal with Gradle installed, run: `gradle wrapper --gradle-version 8.2` in the project root once, then use `./gradlew` normally.
3. Sync the project, then run the `app` configuration on an emulator or device with **Android 8.0 (API 26)+**.

**Pinned versions:** AGP 8.2.2 · Gradle 8.2 · Kotlin 1.9.22 · Compose BOM 2024.02.01 (Compose compiler 1.5.8) · Hilt 2.50 · Room 2.6.1 · Navigation 2.7.7 · Coil 2.5.0.

---

## Architecture

```
com.example.spotifyclone
├── data
│   ├── MockDataSource.kt       # All mock catalog data (artists, albums, songs, playlists, podcasts…)
│   ├── local/                  # Room: entities, DAOs, database (likes, pins, follows, saved albums, user playlists, recents)
│   ├── model/                  # Domain models + enums + formatters
│   └── repository/             # MusicRepository — single source of truth combining Room + mock data
├── di/                         # Hilt module (database, DAOs, app coroutine scope)
├── domain/usecase/             # Small use cases (search, favorite toggle, greeting)
├── presentation/               # One package per screen: ViewModel (Hilt) + Composable screen
│   ├── main/                   # Scaffold, bottom nav, mini player, NavHost, routes
│   └── player/                 # Shared PlayerViewModel + full player + device sheet
└── ui
    ├── components/             # Reusable: Artwork, SongRow, MediaCard, OptionSheet, MiniPlayer,
    │                           # PlayingBars, drag-to-reorder, swipe actions
    └── theme/                  # Spotify dark palette, typography, Material 3 theme
```

- **State:** `StateFlow` in ViewModels, collected with `collectAsState()`.
- **Playback:** one `PlayerViewModel` scoped to the Activity and passed to every screen. A 250 ms ticker advances progress; queue logic supports user queue + source queue, shuffle, and repeat OFF → ALL → ONE.
- **Persistence:** likes, pins, followed artists, saved albums, user playlists and recent plays live in Room and survive restarts. Saved editorial playlists / followed podcasts are kept in memory for simplicity.

## Screens (13)

1. **Home** — greeting by time of day, 6 quick-access tiles, horizontal sections, header fade on scroll, bell → Notifications, avatar → Settings.
2. **Search** — browse categories grid, 300 ms debounced search, filter tabs (All/Songs/Artists/Albums/Playlists/Podcasts/Profiles), top result card.
3. **Your Library** — filter pills, sort sheet, list/grid toggle, swipe-right to pin, long-press context menu, create playlist.
4. **Album / Playlist detail** — collapsing gradient header, play/shuffle, like/download/3-dot, playing-bars row indicator, "More by" and "Fans also like".
5. **Artist** — parallax header, monthly listeners, FOLLOW, Popular top 5 with play counts, discography, expandable About card with verified badge.
6. **Full player** — gradient from artwork color, swipe artwork for next/previous, swipe down to collapse, seek + volume sliders, shuffle/repeat, synced (simulated) lyrics overlay.
7. **Queue** — now playing / drag-to-reorder "next in queue" / next-from-source, swipe-left to remove, clear queue.
8. **Liked Songs** — purple gradient, sort pills, unlike hearts.
9. **Create / Edit playlist** — editable title/description/art (simulated picker), search-and-add songs, drag-to-reorder, save to Room.
10. **Settings** — grouped sections with working switches, red Log Out (simulated).
11. **Notifications** — dismissible "What's New" feed.
12. **Podcast** — follow, rating, episode list with played/resume progress states.
13. **Connect device** — bottom sheet with simulated Spotify Connect targets; a "Listening on…" banner appears in the player.

## Known simplifications

- **No real audio** — playback is a simulated progress ticker (the spec requested no audio files).
- **Placeholder artwork** — colored gradient tiles with initials instead of real cover images (Coil is wired in if you want to swap in URLs).
- **Placeholder lyrics** — generated generic lines; real lyrics are copyrighted.
- Camera/gallery for playlist covers, downloads, sharing targets, and log-out are **simulated** (toasts / share intents).
- Album tracklists reuse the 5 mock songs (lead single + filler) since the catalog has exactly 5 songs.
- "Smart previous" restarts the track if more than ~3% has played, otherwise goes to the previous song.
- Pull-to-refresh/pull-to-shuffle gestures are omitted.
- The launcher icon is an **original** green play-triangle design, not the Spotify logo.
