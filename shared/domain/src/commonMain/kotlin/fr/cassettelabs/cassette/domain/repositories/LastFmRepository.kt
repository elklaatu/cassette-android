package fr.cassettelabs.cassette.domain.repositories

import fr.cassettelabs.cassette.domain.models.LastFmPeriod
import fr.cassettelabs.cassette.domain.models.LastFmStats
import fr.cassettelabs.cassette.domain.models.LastFmWrapped
import kotlinx.coroutines.flow.Flow

interface LastFmRepository {
    val isConfigured: Flow<Boolean>

    suspend fun hasCredentials(): Boolean

    suspend fun getUsername(): String?

    suspend fun connect(
        username: String,
        apiKey: String,
    ): Result<Unit>

    suspend fun disconnect()

    suspend fun getStats(period: LastFmPeriod): Result<LastFmStats>

    suspend fun getWrapped(): Result<LastFmWrapped>
}
