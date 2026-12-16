package fr.cassettelabs.cassette.domain.repositories

import fr.cassettelabs.cassette.domain.models.DjSettings
import kotlinx.coroutines.flow.Flow

interface DjSettingsRepository {
    val settings: Flow<DjSettings>

    suspend fun getSettings(): DjSettings

    suspend fun saveSettings(settings: DjSettings)
}
