package fr.cassettelabs.cassette.domain.repositories

import fr.cassettelabs.cassette.domain.models.TrackLyrics

interface LyricsRepository {
    suspend fun getLyricsForTrack(
        trackId: String,
        artist: String?,
        title: String,
    ): TrackLyrics?
}
