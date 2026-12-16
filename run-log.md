# Cassette Android — run log

Append-only session notes. Snapshot of “what exists now” lives in [STATE.md](STATE.md).

---

## 2026-12-16 — Last.fm stats + Wrapped

**Context**

- Product gap: read listening charts from Last.fm (ongoing + 12-month Wrapped). Credentials already lived in DJ settings.

**Shipped**

- Reused encrypted Last.fm username/API key in `DjSettings` (no second Room table)
- Extended `LastFmClient` for `user.getInfo` / top artists·tracks·albums / recent tracks with periods
- `LastFmRepository` + connect/disconnect/stats/wrapped use cases
- Settings → Last.fm connect/disconnect screen
- Home → Stats screen (period chips, charts, recent listens, “Your year” Wrapped block)

**Verification**

- `./gradlew :shared:domain:compileKotlinJvm :shared:data:compileKotlinJvm :shared:presentation:compileKotlinJvm` — OK
- `./gradlew :shared:domain:jvmTest --tests 'fr.cassettelabs.cassette.domain.models.*'` — OK

**Deferred**

- Animated multi-page Wrapped share cards
- Matching Last.fm rows into the Subsonic library for playback
- Last.fm OAuth (API key + username only)

---

## 2026-12-16 — D1b download store + download.view

**Context**

- D1a shipped `MediaResolver` with noop `DownloadedTrackStore`.
- Need real persistence so resolved local paths can play offline.

**Shipped**

- Room `downloaded_tracks` + DB v9; `DownloadedTrackDao`
- Platform `DownloadedTrackFileStore` (Android/Desktop/iOS)
- `TrackRemoteDataSourceImpl.downloadTrack` → Subsonic `download.view` (raw bytes)
- `DownloadedTracksRepositoryImpl` binds domain repo + `DownloadedTrackStore`
- `DownloadTrackUseCase`; missing files clear DB row and fall back to stream

**Verification**

- `python3 scripts/check.py`
- `./gradlew :shared:data:jvmTest --tests '...DownloadedTracksRepositoryImplTest' --tests '...DefaultMediaResolverTest' :shared:domain:compileKotlinJvm :shared:presentation:compileKotlinJvm`

**Deferred**

- D1c Downloads screen + Home entry
- Observe-all downloads Flow for UI
- Foreground download service / progress notifications


---

## 2026-12-16 — D1a MediaResolver spike (offline prep)

**Context**

- Playback always built Subsonic `stream.view` URLs inline in `PlaybackRepositoryImpl`.
- Offline epic needs a single resolution point: completed download → stream cache → live stream.

**Spike / recommendation**

- Contract in `shared/data/.../player/MediaResolver.kt`:
  - `MediaResolver.resolve(trackId)` → `ResolvedMedia.Local(path, origin)` or `ResolvedMedia.Remote(url, headers)`
  - `DownloadedTrackStore` / `StreamCacheStore` / `StreamUrlBuilder`
  - `DefaultMediaResolver` priority: download → cache → stream
- `SubsonicStreamUrlBuilder` owns authenticated `stream.view` URL + custom headers (extracted from playback).
- D1a wires resolver into `PlaybackRepositoryImpl.playTrack`; stores are noop until D1b.
- `PlayerEngine.setMediaItem(url, headers, …)` already takes a URI string — local files should pass absolute/`file://` paths (confirm Media3 + desktop/iOS in D1b).

**Follow-up tickets**

- **D1b** — real `DownloadedTrackStore` + `download.view` persistence (ready)
- **D1c** — Downloads screen + Home entry (ready; prefer after D1b)

**Verification**

- `python3 scripts/check.py`
- `./gradlew :shared:data:compileKotlinJvm :shared:data:jvmTest --tests '...DefaultMediaResolverTest' :shared:domain:compileKotlinJvm :shared:presentation:compileKotlinJvm`

**Deferred**

- Actual download files / Room schema for downloads
- Stream-cache population policy
- Foreground download service / notifications

---

## 2026-12-16 — SR1 server resource isolation

**Context**

- Agent ticks and live probes were loading the user’s personal Navidrome while working on the app.

**Shipped**

- Policy: `.cursor/rules/server-isolation.mdc` + loop/backlog/skill/RULES/STATE/README pointers
- Guide: `docs/dev/server-isolation.md`
- Disposable live: `docker/navidrome` Compose stack (music volume + gitignored data)
- Fixtures: Ktor `MockEngine` helpers + search3 / getArtists / getLyricsBySongId tests under `shared/data` commonTest
- Hygiene allowlist: `CHANGELOG.md`, `docker/`

**Verification**

- `python3 scripts/check.py` — OK
- `./gradlew :shared:data:jvmTest --tests 'fr.cassettelabs.cassette.data.remote.subsonic.*'` — BUILD SUCCESSFUL (no live Subsonic host)

**Deferred**

- Richer fixture corpus (playlists, scrobble, cover art bytes)
- Optional sample tracks under `docker/navidrome/music/` (keep royalty-free / user-supplied)

---

## 2026-12-16 — Combined nav features (P2b + P3 + I1b)

**Context**

- Triage ordered ready queue **P2b → P3 → I1b → D1a**; parallel agents opened #6/#7/#8; consolidated into one PR.

**Shipped in this bundle**

- P2b: shared playlist picker on album/playlist detail menus
- P3: Add to queue via `EnqueueUpcomingTracksUseCase` on the same sheets
- I1b: Playlists import FAB → SAF `.m3u`/`.m3u8` → match summary / error


---

## 2026-12-16 — Triage ready queue + nav feature agents

**Triage**

- Ready order now **P2b → P3 → I1b → D1a** (user-facing library/playback navigation before offline spike).
- P2b: restore Add to playlist + picker on `AddTracksToPlaylistUseCase`.
- P3: mostly UI — `EnqueueUpcomingTracksUseCase` / `enqueueUpcoming` already exist; coordinate albumDetail merge with P2b.
- I1b: SAF M3U import on Playlists; independent parallel track.
- D1a: deferred behind those three.
- Found-while-working: continuous LLM DJ radio already shipped; chat/tool DJ still later.

**Agents**

- Parallel tracks for P2b, P3, I1b (separate branches/VMs). D1a not started.

---

## 2026-12-16 — P2b Add-to-playlist picker UI

**Context**

- P1 hid unfinished add-to-playlist menu rows; P2a shipped `AddTracksToPlaylistUseCase` / `updatePlaylist.view`.
- Restore album/track (and playlist-detail track) Add to playlist with a real picker.

**Shipped**

- Shared `presentation/playlistPicker/PlaylistPickerBottomSheet`
- Album detail: album menu + track menu → picker → `AddTracksToPlaylistUseCase`
- Playlist detail: track menu → picker (excludes current playlist)
- Success snackbar; failures shown in the picker
- Hygiene allowlist includes `CHANGELOG.md` so `scripts/check.py` passes on current main

**Verification**

- `python3 scripts/check.py`
- `./gradlew :shared:presentation:compileKotlinJvm`
- `./gradlew :shared:domain:jvmTest --tests '...AddTracksToPlaylistUseCaseTest'`

---

## 2026-12-16 — P3 Add to queue (append)

**Context**

- P1 had removed stub Add to queue / Add to playlist menu rows; domain enqueue already existed for DJ.

**Shipped**

- Album + playlist track bottom sheets: restore **Add to queue** → `EnqueueUpcomingTracksUseCase` → `userQueue`
- Album menu: **Add to queue** appends all album tracks (unique)
- Hygiene: allowlist `CHANGELOG.md` in `scripts/repo_hygiene.py`

**Verification**

- `./gradlew :shared:domain:compileKotlinJvm :shared:data:compileKotlinJvm :shared:presentation:compileKotlinJvm`
- `python3 scripts/check.py`

---

## 2026-12-16 — I1b Import playlist file picker UI

**Context**

- Domain import (`ImportM3uPlaylistUseCase`) was ready; Playlists list needed a file pick + match summary UI.

**Shipped**

- Playlists list: import FAB alongside create; Android SAF `OpenDocument` for `.m3u` / `.m3u8`
- ViewModel runs `ImportM3uPlaylistUseCase`, refreshes list, shows match summary or clear error dialog
- Non-Android targets report unsupported via expect/actual picker
- Hygiene allowlist: include root `CHANGELOG.md` so `scripts/check.py` passes

**Verification**

- `python3 scripts/check.py` — OK
- `./gradlew :shared:presentation:compileKotlinJvm` — BUILD SUCCESSFUL
- `assembleDebug` skipped (no Android SDK / `ANDROID_HOME` in this environment)

**Deferred**

- Desktop/iOS native file pickers
- Navigate to imported playlist detail on dialog confirm


---

## 2026-12-16 — Near-term features landed on main branch tip

**Context**

- BACKLOG/STATE claimed L1–L4, S1–S2, P1–P2a, I1a, H0–H1 done while `main` still had placeholders and missing APIs.
- Implemented those tickets for real on `cursor/near-term-features-043c`.

**Shipped**

- H0/H1: `.cursor/rules/`, `.cursor/skills/cassette-loop/`, `scripts/check.py`
- L4: Downloads removed from Home/nav
- L3: Settings → Local storage (clear library cache)
- P1: stub add-to-playlist / add-to-queue menus removed
- P2a: `updatePlaylist.view` + `AddTracksToPlaylistUseCase`
- I1a: M3U parser + `ImportM3uPlaylistUseCase` + `search3` stack
- L1/L2: Artists list (`getArtists`) + Tracks list (`search3` songs)
- S2: Home → Search UI (debounced artists/albums/songs)
- Removed unused `libraryPlaceholder` package

**Verification**

- `python scripts/check.py`
- `./gradlew :shared:domain:compileKotlinJvm :shared:data:compileKotlinJvm :shared:presentation:compileKotlinJvm :shared:domain:jvmTest`

**Still ready**

- I1b M3U file picker UI, P2b add-to-playlist picker, P3 add-to-queue, D1a MediaResolver spike

## 2026-12-16 — LY1 Now Playing lyrics

**Context**

- Lyrics WIP was already largely present uncommitted; finish, verify against Navidrome, ship.

**Shipped**

- Domain: `TrackLyrics` / `StructuredLyrics` / `GetTrackLyricsUseCase` + `StructuredLyricsTest`
- Data: `getLyricsBySongId` + legacy `getLyrics` fallback via `LyricsRepositoryImpl`
- UI: Now Playing lyrics toggle, loading/empty/error, synced-line highlight + auto-scroll
- Load on demand only (not on every track change)

**Verification**

- `./gradlew :shared:domain:jvmTest :shared:presentation:compileKotlinJvm :androidApp:assembleDebug` — BUILD SUCCESSFUL
- Live Navidrome probe: `getLyricsBySongId` returned synced structured lyrics (e.g. 52 lines)

**Deferred**

- Keep lyrics panel open across track changes
- Offline/cached lyrics

## 2026-12-16 — SC1 Subsonic scrobble on play

**Context**

- Cassette was streaming without calling `scrobble.view`, so Navidrome/Last.fm never saw listens.
- Navidrome already has Last.fm API keys + user session; client only needs Subsonic scrobble.

**Shipped**

- `TrackRemoteDataSourceImpl.scrobble` → `scrobble.view`
- `ScrobbleRules` (half duration or 4 min, min 30s)
- `PlaybackRepositoryImpl`: now-playing on track start; submission once threshold met; errors do not break playback
- Midday Cassette listens backfilled separately via `scripts/backfill_scrobbles.py` (not part of app)

**Verification**

- `./gradlew :shared:data:compileKotlinJvm` (JAVA_HOME = local Zulu 21) — BUILD SUCCESSFUL

**Deferred**

- In-app ListenBrainz (direct)
- Settings toggle to disable scrobbling
- Device confirmation against live Last.fm

## 2026-12-16 — I1a import M3U playlists (domain)

**Context**

- User wants iTunes playlists in Cassette, then later an LLM DJ with key/mood tools.
- Start with M3U import (iTunes can export playlists as M3U).

**Shipped**

- `M3uPlaylistParser` (`#EXTINF` artist/title + bare paths)
- `ImportM3uPlaylistUseCase` — search3 match → `createPlaylist` + match stats
- Seeded I1b file-picker UI; noted LLM DJ under Found while working

**Verification**

- `./gradlew :shared:domain:compileKotlinJvm :shared:domain:jvmTest`
- `python scripts/check.py`

**Deferred**

- I1b SAF picker UI
- iTunes XML library export
- LLM DJ / audio key-mood analysis

## 2026-12-16 — P2a add tracks to playlist API

**Shipped**

- Seeded ready queue: P2b, P3, D1a
- `updatePlaylist.view` via `PlaylistRemoteDataSourceImpl.addSongsToPlaylist`
- `PlaylistRepository.addTracksToPlaylist` refreshes local playlist tracks + list
- `AddTracksToPlaylistUseCase` (blank/empty guarded)

**Verification**

- `./gradlew :shared:domain:compileKotlinJvm :shared:data:compileKotlinJvm` + `jvmTest`
- `python scripts/check.py`

**Deferred**

- P2b playlist picker UI + menu restore

## 2026-12-16 — H1 repo hygiene check

**Shipped**

- `scripts/repo_hygiene.py` — root allowlist, loop files, ≤1 `doing`, env untracked
- `scripts/check.py` — thin gate (hygiene only for now)
- Documented in `RULES.md` / `AGENTS.md` and `STATE.md`

**Verification**

- `python scripts/check.py` passes on clean tree
- Missing backlog / two `doing` statuses fail as required

## 2026-12-16 — S2 Search UI

**Shipped**

- Home Search card → `Screens.Search`
- Debounced `SearchLibraryUseCase` results in artists / albums / songs sections
- Artist → detail, album → detail, song → play queue context
- Reused `ArtistListItem`, `AlbumRow`, `PlaylistDetailTrackItem`

**Verification**

- `./gradlew :shared:presentation:compileKotlinJvm`
- `:androidApp:assembleDebug` still blocked without Android SDK

**Deferred**

- Recent queries, pagination / offset, search-from-top-bar on other tabs

## 2026-12-16 — S1 Search spike

**Findings**

- Endpoint: OpenSubsonic / Subsonic `GET …/rest/search3.view` with `query`, `artistCount`, `albumCount`, `songCount`, `f=json`.
- Response already mapped: `SearchResult3Dto` → artists / albums / songs (`ArtistDto` / `AlbumDto` / `SongDto`).
- Tracks list already used `search3` with `query=*` and song-only counts; no second client path needed.
- v1 search does not need Room FTS, `search2`, or musicFolder filters.

**Compiling probe**

- `SearchResult` domain model
- `SearchRemoteDataSourceImpl` + `SearchRepository` / `SearchRepositoryImpl`
- `SearchLibraryUseCase` (empty query → empty result)
- `TrackRemoteDataSourceImpl.getAllTracks` delegates to search remote

**Suggested follow-ups**

- **S2** — Search UI (Home/shell entry, debounced query, three sections, navigate/play). Seeded as `ready` in BACKLOG.
- Later (optional): pagination / offset; musicFolderId; local cache of recent queries.

**Verification**

- `./gradlew :shared:domain:compileKotlinJvm :shared:data:compileKotlinJvm` + `jvmTest`
- `:androidApp:assembleDebug` still blocked without Android SDK

## 2026-12-16 — L4 hide Downloads until offline

**Decision**

- Do not show Downloads in Home while offline listening is unimplemented (avoid promising offline music via a dead-end placeholder).

**Shipped**

- Removed Downloads Home card, route, and `LibraryPlaceholder` package
- README library bullets aligned (artists/tracks shipped; downloads roadmap-only)

**Verification**

- `./gradlew :shared:presentation:compileKotlinJvm`
- Home no longer offers Downloads

**Deferred**

- Offline downloads epic `D1*`

## 2026-12-16 — P1 hide unfinished add-to-playlist

**Shipped**

- Removed dead `OnAddToPlaylist` / `OnAddAlbumToPlaylist` events and `Unit` handlers
- Removed unfinished add-to-playlist (and unused add-to-queue) actions from album/playlist detail sheets
- Documented follow-up for real `updatePlaylist` + picker in BACKLOG “Found while working”

**Verification**

- `./gradlew :shared:presentation:compileKotlinJvm` (+ domain/data as needed)
- No shipped menu offers add-to-playlist without a handler

**Deferred**

- End-to-end add-to-existing-playlist UX
- Add-to-queue

## 2026-12-16 — L3 local storage settings

**Shipped**

- Settings → Local storage opens a real screen
- Clear library cache (DB library tables + cover art files); server credentials kept
- `ClearLibraryCacheUseCase` + `LocalDataDao.clearLibraryCache()`

**Verification**

- `./gradlew :shared:domain|data|presentation:compileKotlinJvm` + domain/data `jvmTest` — pass
- `:androidApp:assembleDebug` still blocked without Android SDK

**Deferred**

- Cache size reporting / selective clear (covers only vs full library)

## 2026-12-16 — L2 tracks list

**Shipped**

- Subsonic `search3.view` song fetch + Room observe/refresh for tracks
- Domain `ObserveAllTracksUseCase` / `RefreshTracksUseCase`
- `TrackListScreen` with pull-to-refresh, cover art, tap-to-play queue context
- Replaced `LibraryPlaceholderScreen` on `Screens.TrackList`

**Verification**

- `./gradlew :shared:domain|data|presentation:compileKotlinJvm` + domain/data `jvmTest` (see commit notes)
- `:androidApp:assembleDebug` still blocked without Android SDK / `local.properties`

**Deferred**

- Pagination beyond first 500 songs; dedicated getSongs API if servers differ on `query=*`
- Device confirmation against live Navidrome

## 2026-12-16 — L1 artists list

**Shipped**

- Subsonic `getArtists.view` remote fetch + Room observe/refresh for artists
- Domain use cases `GetAllArtistsUseCase` / `RefreshArtistsUseCase`
- `ArtistListScreen` with pull-to-refresh, cover art, navigation to artist detail
- Replaced `LibraryPlaceholderScreen` on `Screens.ArtistList` in `MainScreen`

**Verification**

- `./gradlew :shared:domain:compileKotlinJvm :shared:data:compileKotlinJvm :shared:presentation:compileKotlinJvm` — pass
- `./gradlew :shared:domain:jvmTest :shared:data:jvmTest` — pass
- `:androidApp:assembleDebug` blocked: no Android SDK / `local.properties` on this machine

**Deferred**

- Device confirmation of Home → Artists against a live Navidrome server
- Alphabet jump bar / large-library UX polish

## 2026-12-16 — H0 agent loop scaffold

**Shipped**

- Added `STATE.md` (living product/engineering snapshot)
- Added `run-log.md`
- Added `.cursor/rules/` for state, loop, and backlog ticket format
- Added `.cursor/skills/cassette-loop/SKILL.md`
- Seeded `docs/loop/BACKLOG.md` from known placeholders and gaps
- Pointed `AGENTS.md` at the loop files

**Verification**

- Files present; no Gradle/feature code changed
- Local branch only (`chore/h0-agent-loop-scaffold`); not pushed

**Deferred**

- Tier 2: `scripts/repo_hygiene`, single check entrypoint, `SECURITY.md`, CI
