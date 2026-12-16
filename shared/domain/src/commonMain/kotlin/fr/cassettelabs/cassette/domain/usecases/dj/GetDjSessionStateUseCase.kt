package fr.cassettelabs.cassette.domain.usecases.dj

import fr.cassettelabs.cassette.domain.models.DjSessionState
import fr.cassettelabs.cassette.domain.repositories.DjSessionRepository
import kotlinx.coroutines.flow.Flow

class GetDjSessionStateUseCase(
    private val djSessionRepository: DjSessionRepository,
) {
    operator fun invoke(): Flow<DjSessionState> = djSessionRepository.sessionState
}
