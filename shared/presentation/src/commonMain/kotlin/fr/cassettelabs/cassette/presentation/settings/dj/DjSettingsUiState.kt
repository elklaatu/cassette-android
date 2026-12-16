package fr.cassettelabs.cassette.presentation.settings.dj

import fr.cassettelabs.cassette.presentation.core.mvi.UiState

internal data class DjSettingsUiState(
    val llmBaseUrl: String = "",
    val llmApiKey: String = "",
    val llmApiKeyConfigured: Boolean = false,
    val llmModel: String = "",
    val lastFmUsername: String = "",
    val lastFmApiKey: String = "",
    val lastFmApiKeyConfigured: Boolean = false,
    val lastFmEnabled: Boolean = false,
    val isSaving: Boolean = false,
    val isTestingLlm: Boolean = false,
    val isTestingLastFm: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
) : UiState {
    val canSave: Boolean =
        llmBaseUrl.isNotBlank() &&
            llmModel.isNotBlank() &&
            (llmApiKey.isNotBlank() || llmApiKeyConfigured)

    val canTestLlm: Boolean = canSave && !isTestingLlm && !isSaving

    val canTestLastFm: Boolean =
        lastFmEnabled &&
            lastFmUsername.isNotBlank() &&
            (lastFmApiKey.isNotBlank() || lastFmApiKeyConfigured) &&
            !isTestingLastFm &&
            !isSaving
}
