# Cassette Android — STATE

Living snapshot for agents. Update when behaviour, data, schema, or a decision changes. Session notes go in [run-log.md](run-log.md). The work queue is [docs/loop/BACKLOG.md](docs/loop/BACKLOG.md).

## Goal

Native Android (KMP) client for Subsonic / OpenSubsonic / Navidrome — stream **your** library with no Cassette account, no analytics, no tracking. Android is the priority platform; desktop/JVM and iOS source sets exist for shared reuse.

Product north star: [CassetteLab/cassette](https://github.com/CassetteLab/cassette) (iOS/macOS). Marketing: [getcassette.app](https://getcassette.app).

## Stack

- Kotlin Multiplatform: `:androidApp`, `:desktopApp`, `:shared`, `:shared:core`, `:shared:domain`, `:shared:data`, `:shared:presentation`
- Compose Multiplatform UI in `shared/presentation` (`commonMain` preferred)
- Koin DI; Room + SQLite local cache; Ktor Subsonic client; Android Media3 / ExoPlayer
- Gradle wrapper; daemon JDK 21; `minSdk` 24, `compileSdk`/`targetSdk` 36

## Surfaces (shipped)

| Area | Status | Entry |
|------|--------|--------|
| Onboarding welcome → server config → complete | Shipped | `presentation/onBoarding/**`, `CassetteNavigation.kt` |
| Main shell (bottom tabs + snack + now-playing sheet) | Shipped | `presentation/main/MainScreen.kt` |
| Home hub (recent albums/playlists + section links) | Shipped | `presentation/home/HomeScreen.kt` |
| Artists list | Shipped | `presentation/artistList/` (`getArtists.view`) |
| Tracks list | Shipped | `presentation/trackList/` (`search3.view` songs) |
| Search | Shipped | Home → Search; `presentation/search/` via `SearchLibraryUseCase` / `search3.view` |
| Albums list + album detail | Shipped | `albumList/`, `albumDetail/` |
| Playlists list / create / detail (delete) | Shipped | `playlistList/`, `playlistCreate/`, `playlistDetail/` |
| Import M3U playlist | Domain ready, UI pending (I1b) | `ImportM3uPlaylistUseCase` + `M3uPlaylistParser`; match via `search3` |
| Starred albums + tracks | Shipped | `starred/` |
| Artist detail (from album / now playing) | Shipped | `artistDetail/` |
| Now playing + playback queue + lyrics | Shipped | `nowPlaying/` (`getLyricsBySongId` / `getLyrics`), `playbackQueue/` |
| Settings: info, local storage (clear cache), appearance, logs, server config, logout | Shipped | `settings/**` |
| Server config + custom headers + encrypted credentials | Shipped | `ServerConfiguration*`, cipher helpers |

## Surfaces (placeholder / stub)

| Area | Status | Notes |
|------|--------|--------|
| Onboarding cache step | Stub screen, not in nav | `onBoarding/onBoardingCache/` |
| Add to playlist (detail menus) | API ready, UI pending (P2b) | `AddTracksToPlaylistUseCase` / `updatePlaylist.view`; menus still hidden |
| Add to queue (detail menus) | Shipped | Album/playlist track sheets + album menu → `EnqueueUpcomingTracksUseCase` / `userQueue` |
| Offline downloads | Not in UI | Removed from Home until the downloads epic ships (`D1*`) |

## Persistence (Room v7)

Entities under `shared/data/.../local/entities/`: server config + custom headers, albums, album tracks, artists, tracks, playlists, playlist tracks, starred albums/tracks, cover art, playback session, playback queue.

## Playback

- Android: Media3 / ExoPlayer + `AndroidMediaSessionController`
- Queue + session persisted locally
- Subsonic `scrobble.view`: now-playing on track start; submission after half track or 4 minutes (min 30s). Failures are swallowed so playback continues. Navidrome forwards to Last.fm when the user account is linked.
- No dedicated foreground `Service` in the AndroidManifest yet
- No `MediaResolver` (downloaded → cache → stream) yet — planned when downloads land

## Verification (today)

Loop hygiene: `python scripts/check.py` (root allowlist, loop files, ≤1 `doing` ticket). No CI / ktlint / detekt yet. Gradle per [AGENTS.md](AGENTS.md), for example:

```bash
python scripts/check.py
./gradlew :androidApp:assembleDebug
./gradlew :shared:domain:allTests
./gradlew :shared:data:allTests
./gradlew :shared:presentation:allTests
```

## Open product gaps (vs iOS Cassette)

Real offline downloads, ListenBrainz (direct), mood/AudioMuse, Wrapped, multi-server, store release. Continuous LLM DJ radio shipped (Settings → DJ); chat/tool DJ later. Add-to-playlist picker and M3U file-picker UI still pending (P2b, I1b); then D1a. Add-to-queue menus shipped (P3). Lyrics: Now Playing via OpenSubsonic `getLyricsBySongId` (legacy `getLyrics` fallback). Last.fm works via Navidrome + client `scrobble.view` (SC1). See README roadmap.

## Agent loop

- Rules: `.cursor/rules/`
- Skill: `.cursor/skills/cassette-loop/SKILL.md`
- One ticket at a time from `docs/loop/BACKLOG.md`
