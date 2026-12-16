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
| Add to playlist (album/track menus) | Shipped | Shared `playlistPicker/` + `AddTracksToPlaylistUseCase` / `updatePlaylist.view` |
| Add to queue (detail menus) | Shipped | Album/playlist track sheets + album menu → `EnqueueUpcomingTracksUseCase` / `userQueue` |
| Import M3U playlist | Shipped | Playlists → import FAB; SAF `.m3u`/`.m3u8` pick → `ImportM3uPlaylistUseCase`; match summary / error dialog |
| Starred albums + tracks | Shipped | `starred/` |
| Artist detail (from album / now playing) | Shipped | `artistDetail/` |
| Now playing + playback queue + lyrics | Shipped | `nowPlaying/` (`getLyricsBySongId` / `getLyrics`), `playbackQueue/` |
| Settings: info, local storage (clear cache), appearance, logs, LLM DJ, Last.fm, server config, logout | Shipped | `settings/**` |
| Server config + custom headers + encrypted credentials | Shipped | `ServerConfiguration*`, cipher helpers |
| Last.fm stats + Wrapped (12-month) | Shipped | Home → Stats; Settings → Last.fm; shares encrypted credentials with DJ taste (`DjSettings`) |

## Surfaces (placeholder / stub)

| Area | Status | Notes |
|------|--------|--------|
| Onboarding cache step | Stub screen, not in nav | `onBoarding/onBoardingCache/` |
| Offline downloads | Store ready, UI pending (D1c) | `DownloadTrackUseCase` + Room/files; Home entry still removed |

## Persistence (Room v9)

Entities under `shared/data/.../local/entities/`: server config + custom headers, albums, album tracks, artists, tracks, playlists, playlist tracks, starred albums/tracks, cover art, playback session, playback queue, DJ settings (LLM + Last.fm credentials), downloaded tracks.

## Playback

- Android: Media3 / ExoPlayer + `AndroidMediaSessionController`
- Queue + session persisted locally
- Subsonic `scrobble.view`: now-playing on track start; submission after half track or 4 minutes (min 30s). Failures are swallowed so playback continues. Navidrome forwards to Last.fm when the user account is linked.
- No dedicated foreground `Service` in the AndroidManifest yet
- `MediaResolver` (download → cache → stream) wired into playback; downloads via `DownloadedTracksRepository` / `download.view` (stream-cache store still noop)

## Verification (today)

Loop hygiene: `python3 scripts/check.py` (root allowlist, loop files, ≤1 `doing` ticket). No CI / ktlint / detekt yet. Gradle per [AGENTS.md](AGENTS.md), for example:

```bash
python3 scripts/check.py
./gradlew :androidApp:assembleDebug
./gradlew :shared:domain:allTests
./gradlew :shared:data:allTests
./gradlew :shared:presentation:allTests
```

**Server isolation:** agents must not hit a personal Navidrome. Prefer offline tests + Subsonic fixtures (`shared/data` commonTest). Optional disposable live: `docker/navidrome` or the public demo. See [docs/dev/server-isolation.md](docs/dev/server-isolation.md).

## Open product gaps (vs iOS Cassette)

Offline Downloads UI (D1c), ListenBrainz (direct), mood/AudioMuse, multi-server, store release. Continuous LLM DJ radio shipped (Settings → DJ); chat/tool DJ later. Last.fm stats/Wrapped read via user API key (Settings → Last.fm); scrobble write path remains Navidrome + client `scrobble.view` (SC1). Next ready ticket: D1c Downloads screen. Lyrics: Now Playing via OpenSubsonic `getLyricsBySongId` (legacy `getLyrics` fallback). See README roadmap.

## Agent loop

- Rules: `.cursor/rules/` (includes `server-isolation.mdc`)
- Skill: `.cursor/skills/cassette-loop/SKILL.md`
- One ticket at a time from `docs/loop/BACKLOG.md`
- Dev server isolation guide: `docs/dev/server-isolation.md`
