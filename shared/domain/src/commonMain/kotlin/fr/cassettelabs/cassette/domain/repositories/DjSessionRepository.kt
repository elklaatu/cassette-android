package fr.cassettelabs.cassette.domain.repositories

import fr.cassettelabs.cassette.domain.models.DjSessionState
import fr.cassettelabs.cassette.domain.models.Track
import kotlinx.coroutines.flow.Flow

interface DjSessionRepository {
    val sessionState: Flow<DjSessionState>

    suspend fun startSession(
        seedTrack: Track?,
        vibePrompt: String?,
    )

    suspend fun stopSession()

    suspend fun testLlmConnection(): Result<Unit>

    suspend fun testLastFmConnection(): Result<Unit>
}
