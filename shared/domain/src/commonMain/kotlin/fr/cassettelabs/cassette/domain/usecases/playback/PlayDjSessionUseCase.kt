package fr.cassettelabs.cassette.domain.usecases.playback

import fr.cassettelabs.cassette.domain.models.PlaybackContext
import fr.cassettelabs.cassette.domain.models.PlaybackContextType
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.domain.repositories.PlaybackRepository

class PlayDjSessionUseCase(
    private val playbackRepository: PlaybackRepository,
) {
    suspend operator fun invoke(
        seedTrack: Track,
        upcomingTracks: List<Track> = emptyList(),
        sessionId: String,
    ) {
        playbackRepository.play(
            currentTrack = seedTrack,
            contextTracks = emptyList(),
            context = PlaybackContext(type = PlaybackContextType.Dj, id = sessionId),
        )
        if (upcomingTracks.isNotEmpty()) {
            playbackRepository.enqueueUpcoming(upcomingTracks)
        }
    }
}
