package fr.cassettelabs.cassette.domain.usecases

import fr.cassettelabs.cassette.domain.models.TrackLyrics
import fr.cassettelabs.cassette.domain.repositories.LyricsRepository

class GetTrackLyricsUseCase(
    private val lyricsRepository: LyricsRepository,
) {
    suspend operator fun invoke(
        trackId: String,
        artist: String?,
        title: String,
    ): TrackLyrics? =
        lyricsRepository.getLyricsForTrack(
            trackId = trackId,
            artist = artist,
            title = title,
        )
}
