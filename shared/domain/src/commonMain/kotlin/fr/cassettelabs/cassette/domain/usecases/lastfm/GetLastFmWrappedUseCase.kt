package fr.cassettelabs.cassette.domain.usecases.lastfm

import fr.cassettelabs.cassette.domain.models.LastFmWrapped
import fr.cassettelabs.cassette.domain.repositories.LastFmRepository

class GetLastFmWrappedUseCase(
    private val lastFmRepository: LastFmRepository,
) {
    suspend operator fun invoke(): Result<LastFmWrapped> = lastFmRepository.getWrapped()
}
