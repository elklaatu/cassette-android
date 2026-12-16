package fr.cassettelabs.cassette.domain.usecases.lastfm

import fr.cassettelabs.cassette.domain.repositories.LastFmRepository

class DisconnectLastFmUseCase(
    private val lastFmRepository: LastFmRepository,
) {
    suspend operator fun invoke() = lastFmRepository.disconnect()
}
