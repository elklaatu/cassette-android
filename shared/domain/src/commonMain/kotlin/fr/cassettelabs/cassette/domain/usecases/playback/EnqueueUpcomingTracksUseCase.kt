package fr.cassettelabs.cassette.domain.usecases.playback

import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.domain.repositories.PlaybackRepository

class EnqueueUpcomingTracksUseCase(
    private val playbackRepository: PlaybackRepository,
) {
    suspend operator fun invoke(tracks: List<Track>) {
        playbackRepository.enqueueUpcoming(tracks)
    }
}
