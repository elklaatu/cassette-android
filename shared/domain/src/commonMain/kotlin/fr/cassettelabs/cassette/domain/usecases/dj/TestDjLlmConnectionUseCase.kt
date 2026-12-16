package fr.cassettelabs.cassette.domain.usecases.dj

import fr.cassettelabs.cassette.domain.repositories.DjSessionRepository

class TestDjLlmConnectionUseCase(
    private val djSessionRepository: DjSessionRepository,
) {
    suspend operator fun invoke(): Result<Unit> = djSessionRepository.testLlmConnection()
}
