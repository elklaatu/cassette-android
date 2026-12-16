# Backlog

Ordered work queue for the agent development loop. One tick works the first `ready` ticket from the top. Ticket rules: [.cursor/rules/backlog.mdc](../../.cursor/rules/backlog.mdc). Procedure: [.cursor/skills/cassette-loop/SKILL.md](../../.cursor/skills/cassette-loop/SKILL.md).

## Ticket format

```
### <ID> — <title>
- Pillar: hygiene | library | playback | server | parity | docs
- Status: ready | doing | done | blocked
- Goal: one line.
- Touches: files or folders.
- Accept: a command that passes, or a fact a reader can check.
- Skill: optional skill to read first.
- Notes: optional. Blocked tickets say what they wait on.
```

## Queue

### SR1 — Server resource isolation (policy + Docker + fixtures)
- Pillar: server
- Status: done
- Goal: Keep personal Navidrome off agent/dev verification via policy, disposable Docker Navidrome, and Subsonic MockEngine fixtures.
- Touches: `.cursor/rules/server-isolation.mdc`, loop/backlog/skill docs, `docs/dev/server-isolation.md`, `docker/navidrome/`, `shared/data` commonTest Subsonic fixtures, `scripts/repo_hygiene.py`, `STATE.md` / run-log
- Accept: `python3 scripts/check.py`; `./gradlew :shared:data:jvmTest` (fixture tests pass with no live Subsonic host)
- Notes: Personal server probes forbidden for agents; Docker or public demo only when Accept requires live HTTP.

### LY1 — Now Playing lyrics
- Pillar: parity
- Status: done
- Goal: Show lyrics on Now Playing via OpenSubsonic `getLyricsBySongId` (legacy `getLyrics` fallback), with synced-line highlight when available.
- Touches: lyrics domain/data (`TrackLyrics`, `LyricsRepository`, DTOs, use case), `nowPlaying/` UI + strings, DI; `STATE.md` / run-log
- Accept: `./gradlew :shared:domain:jvmTest :shared:data:compileKotlinJvm :shared:presentation:compileKotlinJvm`; Now Playing lyrics control loads lyrics or empty/error; synced lines track playback position when present.
- Skill: jetpack-compose-ui
- Notes: Navidrome returns structured synced lyrics for many tracks.

### SC1 — Subsonic scrobble on play
- Pillar: playback
- Status: done
- Goal: Call Subsonic `scrobble.view` so Navidrome can forward listens to Last.fm (server already has credentials).
- Touches: `TrackRemoteDataSourceImpl`, `ScrobbleRules`, `PlaybackRepositoryImpl`; `STATE.md` / run-log
- Accept: `./gradlew :shared:data:compileKotlinJvm`; playing a track issues now-playing (`submission=false`) and a submission (`submission=true`) once the listen threshold is met; failures must not break playback.
- Notes: No in-app Last.fm secrets — Navidrome owns those. User must still link Last.fm in the Navidrome account UI.

### H0 — Agent loop scaffold
- Pillar: hygiene
- Status: done
- Goal: Add STATE, run-log, cursor rules/skills, and a seeded backlog so agents can run one-ticket ticks locally.
- Touches: `STATE.md`, `run-log.md`, `.cursor/rules/`, `.cursor/skills/cassette-loop/`, `docs/loop/BACKLOG.md`, `AGENTS.md`
- Accept: Those files exist; `AGENTS.md` links to STATE and the loop; no feature/Kotlin behaviour change required.
- Notes: Local git only for this ticket (no push).

### L1 — Artists list (replace placeholder)
- Pillar: library
- Status: done
- Goal: Replace `Screens.ArtistList` placeholder with a real browsable artist list backed by existing domain/data.
- Touches: `presentation/libraryPlaceholder/` (or replace callers), new `presentation/artistList/`, `MainScreen.kt`, domain/data artist list APIs if missing, strings
- Accept: `./gradlew :androidApp:assembleDebug` succeeds; navigating Home → Artists shows server artists (or a real empty/error state), not the placeholder copy.
- Skill: jetpack-compose-ui

### L2 — Tracks list (replace placeholder)
- Pillar: library
- Status: done
- Goal: Replace `Screens.TrackList` placeholder with a browsable all-tracks list (may reuse `GetAllTracksUseCase` / playlist-create track loading).
- Touches: `MainScreen.kt`, new `presentation/trackList/` (or equivalent), strings, existing track repository/use cases
- Accept: `./gradlew :androidApp:assembleDebug` succeeds; Home → Tracks is not the placeholder screen.
- Skill: jetpack-compose-ui

### L3 — Wire Settings Local storage or remove the dead row
- Pillar: hygiene
- Status: done
- Goal: Either implement a Local storage settings screen or remove/hide the row until it exists (`SettingsDestinations.LocalStorage` currently has `destination = null`).
- Touches: `presentation/settings/`, `SettingsDestinations.kt`, strings; optional cache clear use cases
- Accept: Tapping Local storage either opens a working screen or the row is gone; no no-op list item.
- Skill: jetpack-compose-ui

### P1 — Add-to-playlist actions (stop stubbing)
- Pillar: library
- Status: done
- Goal: Make album/track “add to playlist” do something real, or hide the actions until ready (today ViewModels use `Unit` and some menu rows are commented out).
- Touches: `albumDetail/`, `playlistDetail/`, playlist repository/use cases, strings
- Accept: No dead `OnAddToPlaylist -> Unit` handlers on shipped menus; either flow works end-to-end or UI does not offer it.
- Skill: jetpack-compose-ui
- Notes: Hid unfinished add-to-playlist / add-to-queue menu actions and removed dead events. Real add-to-existing-playlist (`updatePlaylist` + picker) is a follow-up.

### L4 — Downloads surface decision
- Pillar: parity
- Status: done
- Goal: Decide and document whether Downloads stays a placeholder, is removed from Home until offline exists, or gets a minimal “coming soon” that matches product copy — then implement that decision.
- Touches: `STATE.md`, `HomeScreen.kt` / `MainScreen.kt` / `LibraryPlaceholderScreen`, README roadmap alignment
- Accept: STATE and UI agree; user is not promised offline listening on a dead-end placeholder without clear copy.
- Notes: Decision — remove Downloads from Home/nav until offline exists. Full offline epic later (`D1a`, `D1b`, …).

### S1 — Search (parity spike)
- Pillar: parity
- Status: done
- Goal: Spike Subsonic/OpenSubsonic search against existing Ktor layer and propose the smallest Android search UI ticket(s).
- Touches: `shared/data` remote layer, short note in `docs/` or BACKLOG “Found while working”, no large UI required in this ticket
- Accept: Written spike result in run-log (endpoints, DTOs needed, suggested L/S follow-up tickets) after a compiling probe or explicit blocker.
- Notes: Compiling probe shipped `SearchLibraryUseCase` + `search3` remote; UI deferred to S2.

### S2 — Search UI (Home entry)
- Pillar: parity
- Status: done
- Goal: Ship a minimal search screen (query field + artists/albums/songs sections) wired to `SearchLibraryUseCase`, reachable from Home or the main shell.
- Touches: `presentation/search/` (new), `MainScreen.kt` / `HomeScreen.kt`, strings, presentation DI
- Accept: `./gradlew :shared:presentation:compileKotlinJvm` (or assembleDebug when SDK available); typing a query shows sections from `search3` (or empty/error); no placeholder-only route.
- Skill: jetpack-compose-ui
- Notes: Live network call only (no Room index). Debounce in ViewModel. Navigate artist → artist detail, album → album detail, song → play.

### H1 — Repo hygiene + check script
- Pillar: hygiene
- Status: done
- Goal: Add a lightweight hygiene check (root allowlist, loop files present, at most one `doing` ticket) and document how to run it.
- Touches: `scripts/`, optional `Makefile`, `AGENTS.md`, `STATE.md`
- Accept: Running the documented check command fails if `docs/loop/BACKLOG.md` is missing or has two `doing` tickets; passes on a clean tree.
- Notes: Tier 2 from the steal list; no CI required yet. Documented as `python scripts/check.py`.

### P2a — Add tracks to playlist (domain/data)
- Pillar: library
- Status: done
- Goal: Expose Subsonic `updatePlaylist` so tracks can be appended to an existing playlist from domain/data (no UI yet).
- Touches: `PlaylistRemoteDataSourceImpl`, `PlaylistRepository` (+ impl), new use case under `domain/usecases/`, `DomainModule`
- Accept: `./gradlew :shared:domain:compileKotlinJvm :shared:data:compileKotlinJvm` (+ relevant `jvmTest`); `AddTracksToPlaylistUseCase` (or equivalent) compiles and calls remote `updatePlaylist.view` with `songIdToAdd`.
- Notes: Split from P1 follow-up. UI picker is P2b.

### I1a — Import M3U playlist (domain)
- Pillar: library
- Status: done
- Goal: Parse an M3U/M3U8 playlist (iTunes-exportable), match songs to the Subsonic library via search, and create the playlist on the server.
- Touches: new domain parser + `ImportM3uPlaylistUseCase` (or equivalent), `DomainModule`; optional small JVM tests
- Accept: `./gradlew :shared:domain:compileKotlinJvm` (+ `jvmTest` if added); given M3U text + name, use case returns created playlist and match stats (matched / unmatched counts).
- Notes: First step toward “bring iTunes playlists over”; UI file picker is I1b. Continuous LLM DJ radio shipped separately; chat/tool DJ still later.

## Triage (2026-12-16)

Ready queue was reordered for user-facing library/playback navigation first. P2b, P3, and I1b shipped together on `cursor/nav-features-combined-7855` (supersedes #6/#7/#8).

Priority: **D1c** next (D1b done).

### P2b — Add-to-playlist picker UI
- Pillar: library
- Status: done
- Goal: Restore album/track “Add to playlist” with a playlist picker that uses P2a, then hide nothing that is unfinished.
- Touches: `albumDetail/`, optional shared picker under `presentation/`, `MainScreen.kt` if needed, strings
- Accept: `./gradlew :shared:presentation:compileKotlinJvm`; album/track menu offers Add to playlist and selecting a playlist invokes the use case (or shows a real error).
- Skill: jetpack-compose-ui
- Notes: Uses `AddTracksToPlaylistUseCase` from P2a. Shared `PlaylistPickerBottomSheet` on album + playlist detail menus.

### P3 — Add to queue (append)
- Pillar: playback
- Status: done
- Goal: Append a track (or album tracks) to the upcoming playback queue without replacing context, and restore the menu action.
- Touches: `albumDetail/` (and playlist detail if applicable), strings; wire existing enqueue API — avoid inventing a second queue
- Accept: `./gradlew :shared:domain:compileKotlinJvm :shared:data:compileKotlinJvm :shared:presentation:compileKotlinJvm`; Add to queue appears again and appends to `userQueue` (or documented equivalent).
- Skill: jetpack-compose-ui
- Notes: Wired existing `EnqueueUpcomingTracksUseCase` / `enqueueUpcoming` → `userQueue`. Restored track + album menu rows alongside add-to-playlist.

### I1b — Import playlist file picker UI
- Pillar: library
- Status: done
- Goal: From Playlists, pick an `.m3u` / `.m3u8` file and run I1a, showing match summary or error.
- Touches: `playlistList/` (or new import screen), Android file picker wiring, strings, presentation DI
- Accept: `./gradlew :shared:presentation:compileKotlinJvm` (or assembleDebug); user can import an M3U and see a new server playlist (or a clear failure).
- Skill: jetpack-compose-ui
- Notes: Uses `ImportM3uPlaylistUseCase` from I1a. Import FAB on Playlists list; Android OpenDocument (SAF); match summary / error dialogs.

### D1a — MediaResolver spike (offline prep)
- Pillar: parity
- Status: done
- Goal: Spike downloaded → cache → stream resolution against current Media3 playback and propose D1b/D1c tickets (no full offline UI).
- Touches: `shared/data` playback / player engine notes, `run-log.md`, BACKLOG follow-ups
- Accept: Written spike in run-log with recommended MediaResolver interface and D1b/D1c tickets after a compiling probe or explicit blocker.
- Notes: Shipped `MediaResolver` + `DefaultMediaResolver` (download → cache → stream); wired into `PlaybackRepositoryImpl`; noop stores until D1b. Follow-ups: D1b, D1c.

### D1b — Download service + DownloadedTrackStore
- Pillar: parity
- Status: done
- Goal: Persist completed Subsonic `download.view` files and register them with `DownloadedTrackStore` so MediaResolver plays local paths offline.
- Touches: new download store/DAO under `shared/data`, `download.view` remote helper, DI swap for `NoopDownloadedTrackStore`, optional JVM tests with temp files
- Accept: `./gradlew :shared:data:compileKotlinJvm :shared:data:jvmTest`; given a downloaded track id, `MediaResolver` returns `ResolvedMedia.Local` with origin `Downloaded` without network.
- Notes: Room `downloaded_tracks` (DB v9) + platform file stores; `DownloadTrackUseCase`; missing files clear the row and fall back to stream. UI is D1c.

### D1c — Downloads screen + Home entry
- Pillar: parity
- Status: ready
- Goal: Ship a minimal Downloads library surface (list managed downloads + remove) and restore Home entry once D1b works.
- Touches: `presentation/` downloads screen, `HomeScreen` / `MainScreen` / `Screens`, strings; read from D1b store
- Accept: `./gradlew :shared:presentation:compileKotlinJvm`; Home → Downloads lists downloaded tracks (or empty/error), not a dead placeholder.
- Skill: jetpack-compose-ui
- Notes: Uses `DownloadedTracksRepository` from D1b (`downloadTrack` / `removeDownload` / observe later).

## Found while working

- **SR1:** Agent/dev verification hierarchy is offline fixtures → `docker/navidrome` / public demo → never personal Navidrome. Extend `SubsonicFixtures` when a ticket needs a new response shape.
- iOS Cassette / SwiftSonic remain the API and UX north star; do not paste Swift — port contracts and IA.
- Sister engineering patterns live under `C:\Users\acer\Documents\GitHub\` (Atlas loop, boardwise STATE, crypto-state hygiene).
- **S1/S2:** OpenSubsonic `search3.view` is enough for v1 search (artists + albums + songs) via `SearchResponseDto` / `SearchLibraryUseCase`. No separate `search2` / local FTS needed for first UI. Optional later: offset/pagination params, server-side musicFolderId.
- **D1a MediaResolver:** Priority is download → stream-cache → `stream.view`. `PlayerEngine.setMediaItem` already accepts a URI string; local files should use absolute/`file://` paths (validate on Android Media3 in D1b). Stream-cache store stays noop until a dedicated cache ticket if needed.
- **LLM DJ:** Continuous radio + BYO LLM/Last.fm settings shipped (`DjSessionEngine`, Settings → DJ). Still later: chat that calls tools (search, create/update playlist, optional key/mood analysis); keep analysis server-side or user-keyed LLM to preserve no-Cassette-account privacy.
