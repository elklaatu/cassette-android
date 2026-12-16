package fr.cassettelabs.cassette.domain.usecases.trackList

import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.domain.repositories.TrackRepository
import kotlinx.coroutines.flow.Flow

class ObserveAllTracksUseCase(
    private val trackRepository: TrackRepository,
) {
    operator fun invoke(): Flow<List<Track>> = trackRepository.observeAllTracks()
}
