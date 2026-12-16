# Changelog

All notable changes to this fork are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

This repository is a public fork of [CassetteLab/cassette-android](https://github.com/CassetteLab/cassette-android) (MPL-2.0), maintained at [elklaatu/cassette-android](https://github.com/elklaatu/cassette-android).

## Provenance notes (retracked 2026-12-16)

| Claim | Status in `elklaatu/cassette-android` |
| --- | --- |
| Fork diverged from upstream with artist / scrobble work on `main` | **Not found.** `main` == upstream `9493148` (0 ahead / 0 behind). |
| Artist detail page | **Upstream** (`0ce6ed8` by Thomas Bernard), inherited by the fork — not a fork-only change. |
| Last.fm scrobbling + Now Playing, phone installs (`25069PTEBG`), wall-clock flush fix | **Not in this workspace or GitHub.** Described in another Cursor session (device install + Navidrome log debugging). No matching branch, commit, PR, or source files here. |
| LLM DJ continuous radio | **Present only as uncommitted WIP** on `cursor/llm-dj-radio-c5ac` in this agent run. |

Until the scrobble session’s branch/PR/APK source is linked or recovered, those items stay under **Unverified / missing from git** below — not claimed as shipped fork history.

## [Unreleased]

### Added (WIP — `cursor/llm-dj-radio-c5ac`, uncommitted)

- LLM DJ continuous radio (BYO OpenAI-compatible API; optional Last.fm **read-only** taste; library-only queue refill)
- Settings → LLM DJ; Home / Now Playing start–stop controls
- Playback enqueue APIs + `PlaybackContextType.Dj`
- Domain tests for ID filtering / `PlayDjSessionUseCase`

### Unverified / missing from git (other Cursor session)

Reported by maintainers but **not recoverable from this repo’s refs**:

- Last.fm / Navidrome Now Playing submissions from Cassette
- Bug: UI showed “Scrobbling now” / Now Playing reached Navidrome, but completed **Scrobbled** submissions were never posted
- Cause attributed to: scrobble threshold used ExoPlayer position only while `isPlaying`, and did not flush on track end/change (stream reconnects resetting position)
- Fix attributed to: wall-clock listen time + flush on track end/skip; installed to device `25069PTEBG`

**Action needed:** provide the other agent URL, local branch, or patch so this can be imported and moved into a real Unreleased/release entry.

## [Fork baseline] — 2026-12-11

- Fork created from CassetteLab `main` at [`9493148`](https://github.com/CassetteLab/cassette-android/commit/9493148afac32c256f3a3fc06ecf6d75f937b7de)
- No fork-only commits on `main` at baseline
