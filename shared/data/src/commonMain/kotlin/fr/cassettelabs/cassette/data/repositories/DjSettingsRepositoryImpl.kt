package fr.cassettelabs.cassette.data.repositories

import fr.cassettelabs.cassette.core.helpers.CipherHelper
import fr.cassettelabs.cassette.data.local.dao.DjSettingsDao
import fr.cassettelabs.cassette.data.local.entities.DjSettingsEntity
import fr.cassettelabs.cassette.domain.models.DjSettings
import fr.cassettelabs.cassette.domain.repositories.DjSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class DjSettingsRepositoryImpl(
    private val djSettingsDao: DjSettingsDao,
    private val cipherHelper: CipherHelper,
) : DjSettingsRepository {
    override val settings: Flow<DjSettings> =
        djSettingsDao.observeSettings().map { entity -> entity?.toDomain() ?: DjSettings() }

    override suspend fun getSettings(): DjSettings =
        djSettingsDao.getSettings()?.toDomain() ?: DjSettings()

    override suspend fun saveSettings(settings: DjSettings) {
        djSettingsDao.upsert(
            DjSettingsEntity(
                llmBaseUrl = settings.llmBaseUrl.trim().trimEnd('/'),
                encryptedLlmApiKey = settings.llmApiKey.takeIf { it.isNotBlank() }?.let(cipherHelper::encrypt).orEmpty(),
                llmModel = settings.llmModel.trim(),
                lastFmUsername = settings.lastFmUsername.trim(),
                encryptedLastFmApiKey = settings.lastFmApiKey.takeIf { it.isNotBlank() }?.let(cipherHelper::encrypt).orEmpty(),
                lastFmEnabled = settings.lastFmEnabled,
            ),
        )
    }

    private fun DjSettingsEntity.toDomain(): DjSettings =
        DjSettings(
            llmBaseUrl = llmBaseUrl.ifBlank { DjSettings.DEFAULT_LLM_BASE_URL },
            llmApiKey = encryptedLlmApiKey.takeIf { it.isNotBlank() }?.let(cipherHelper::decrypt).orEmpty(),
            llmModel = llmModel.ifBlank { DjSettings.DEFAULT_LLM_MODEL },
            lastFmUsername = lastFmUsername,
            lastFmApiKey = encryptedLastFmApiKey.takeIf { it.isNotBlank() }?.let(cipherHelper::decrypt).orEmpty(),
            lastFmEnabled = lastFmEnabled,
        )
}
