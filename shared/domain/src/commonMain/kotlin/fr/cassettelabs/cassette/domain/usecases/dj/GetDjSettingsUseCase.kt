package fr.cassettelabs.cassette.domain.usecases.dj

import fr.cassettelabs.cassette.domain.models.DjSettings
import fr.cassettelabs.cassette.domain.repositories.DjSettingsRepository
import kotlinx.coroutines.flow.Flow

class GetDjSettingsUseCase(
    private val djSettingsRepository: DjSettingsRepository,
) {
    operator fun invoke(): Flow<DjSettings> = djSettingsRepository.settings

    suspend fun current(): DjSettings = djSettingsRepository.getSettings()
}
