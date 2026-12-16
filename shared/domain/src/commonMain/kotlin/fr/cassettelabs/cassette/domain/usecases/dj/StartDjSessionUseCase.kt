package fr.cassettelabs.cassette.domain.usecases.dj

import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.domain.repositories.DjSessionRepository

class StartDjSessionUseCase(
    private val djSessionRepository: DjSessionRepository,
) {
    suspend operator fun invoke(
        seedTrack: Track?,
        vibePrompt: String? = null,
    ) {
        djSessionRepository.startSession(seedTrack = seedTrack, vibePrompt = vibePrompt)
    }
}
