package fr.cassettelabs.cassette.domain.usecases.lastfm

import fr.cassettelabs.cassette.domain.models.LastFmPeriod
import fr.cassettelabs.cassette.domain.models.LastFmStats
import fr.cassettelabs.cassette.domain.repositories.LastFmRepository

class GetLastFmStatsUseCase(
    private val lastFmRepository: LastFmRepository,
) {
    suspend operator fun invoke(period: LastFmPeriod): Result<LastFmStats> =
        lastFmRepository.getStats(period)
}
