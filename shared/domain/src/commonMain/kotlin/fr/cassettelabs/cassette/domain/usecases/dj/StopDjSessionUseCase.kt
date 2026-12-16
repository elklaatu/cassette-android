package fr.cassettelabs.cassette.domain.usecases.dj

import fr.cassettelabs.cassette.domain.repositories.DjSessionRepository

class StopDjSessionUseCase(
    private val djSessionRepository: DjSessionRepository,
) {
    suspend operator fun invoke() {
        djSessionRepository.stopSession()
    }
}
