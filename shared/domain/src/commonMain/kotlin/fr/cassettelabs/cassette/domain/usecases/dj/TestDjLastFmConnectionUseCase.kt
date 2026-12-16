package fr.cassettelabs.cassette.domain.usecases.dj

import fr.cassettelabs.cassette.domain.repositories.DjSessionRepository

class TestDjLastFmConnectionUseCase(
    private val djSessionRepository: DjSessionRepository,
) {
    suspend operator fun invoke(): Result<Unit> = djSessionRepository.testLastFmConnection()
}
