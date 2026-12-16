# Changelog

All notable changes to this fork are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

This repository is a public fork of [CassetteLab/cassette-android](https://github.com/CassetteLab/cassette-android) (MPL-2.0), maintained at [elklaatu/cassette-android](https://github.com/elklaatu/cassette-android).

## Provenance notes (retracked 2026-12-16)

| Claim | Status in `elklaatu/cassette-android` |
| --- | --- |
| Artist detail page | **Upstream** (`0ce6ed8` by Thomas Bernard), inherited by the fork — not a fork-only change. |
| Subsonic scrobble + wall-clock flush | **On `main`** via [#1](https://github.com/elklaatu/cassette-android/pull/1) (`2910b0a`, `03acc0c`). |
| OpenSubsonic lyrics on Now Playing | **On `main`** via [#3](https://github.com/elklaatu/cassette-android/pull/3) (`fa9a71b`). |
| Near-term library / search / loop hygiene | **On `main`** via [#4](https://github.com/elklaatu/cassette-android/pull/4) (`da45986`). |
| LLM DJ continuous radio | **This PR** (`cursor/llm-dj-radio-c5ac`). |

## [Unreleased]

### Added

- LLM DJ continuous radio (BYO OpenAI-compatible API; optional Last.fm **read-only** taste; library-only queue refill)
- Settings → LLM DJ; Home / Now Playing start–stop controls
- Playback enqueue APIs + `PlaybackContextType.Dj`
- Domain tests for ID filtering / `PlayDjSessionUseCase`
- Android app unlock gate (biometric or device PIN) when a server is configured; re-locks when the app goes to background

### Merged from `main` (not part of this PR’s original commit)

- Subsonic `scrobble.view` submissions with wall-clock listen flush
- OpenSubsonic lyrics on Now Playing
- Near-term library, search, and loop hygiene (#4)

## [Fork baseline] — 2026-12-11

- Fork created from CassetteLab `main` at [`9493148`](https://github.com/CassetteLab/cassette-android/commit/9493148afac32c256f3a3fc06ecf6d75f937b7de)
- No fork-only commits on `main` at baseline
