package fr.cassettelabs.cassette.domain.usecases.trackList

import fr.cassettelabs.cassette.domain.repositories.TrackRepository

class RefreshTracksUseCase(
    private val trackRepository: TrackRepository,
) {
    suspend operator fun invoke() {
        trackRepository.refreshTracks()
    }
}
