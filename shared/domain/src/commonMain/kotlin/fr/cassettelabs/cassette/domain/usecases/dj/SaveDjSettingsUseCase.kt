package fr.cassettelabs.cassette.domain.usecases.dj

import fr.cassettelabs.cassette.domain.models.DjSettings
import fr.cassettelabs.cassette.domain.repositories.DjSettingsRepository

class SaveDjSettingsUseCase(
    private val djSettingsRepository: DjSettingsRepository,
) {
    suspend operator fun invoke(settings: DjSettings) {
        djSettingsRepository.saveSettings(settings)
    }
}
