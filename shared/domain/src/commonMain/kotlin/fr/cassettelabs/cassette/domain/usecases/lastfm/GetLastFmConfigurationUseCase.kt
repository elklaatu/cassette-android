package fr.cassettelabs.cassette.domain.usecases.lastfm

import fr.cassettelabs.cassette.domain.repositories.LastFmRepository
import kotlinx.coroutines.flow.Flow

class GetLastFmConfigurationUseCase(
    private val lastFmRepository: LastFmRepository,
) {
    operator fun invoke(): Flow<Boolean> = lastFmRepository.isConfigured

    suspend fun hasCredentials(): Boolean = lastFmRepository.hasCredentials()

    suspend fun username(): String? = lastFmRepository.getUsername()
}
