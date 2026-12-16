package fr.cassettelabs.cassette.presentation.settings.dj

import androidx.lifecycle.viewModelScope
import fr.cassettelabs.cassette.core.logger.Logger
import fr.cassettelabs.cassette.domain.models.DjSettings
import fr.cassettelabs.cassette.domain.usecases.dj.GetDjSettingsUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.SaveDjSettingsUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.TestDjLastFmConnectionUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.TestDjLlmConnectionUseCase
import fr.cassettelabs.cassette.presentation.core.mvi.BaseViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

internal class DjSettingsViewModel(
    private val getDjSettingsUseCase: GetDjSettingsUseCase,
    private val saveDjSettingsUseCase: SaveDjSettingsUseCase,
    private val testDjLlmConnectionUseCase: TestDjLlmConnectionUseCase,
    private val testDjLastFmConnectionUseCase: TestDjLastFmConnectionUseCase,
    logger: Logger,
) : BaseViewModel<DjSettingsUiState, DjSettingsEvent>(
        viewModelName = "DjSettingsViewModel",
        logger = logger,
        initialState = DjSettingsUiState(),
    ) {
    init {
        getDjSettingsUseCase()
            .onEach { settings -> applySettings(settings) }
            .launchIn(viewModelScope)
    }

    override fun handleEvent(event: DjSettingsEvent) {
        when (event) {
            DjSettingsEvent.OnAppearing -> Unit
            DjSettingsEvent.OnBackClicked -> Unit
            is DjSettingsEvent.OnLlmBaseUrlChanged -> updateState { it.copy(llmBaseUrl = event.value, errorMessage = null) }
            is DjSettingsEvent.OnLlmApiKeyChanged -> updateState { it.copy(llmApiKey = event.value, errorMessage = null) }
            is DjSettingsEvent.OnLlmModelChanged -> updateState { it.copy(llmModel = event.value, errorMessage = null) }
            is DjSettingsEvent.OnLastFmUsernameChanged -> updateState { it.copy(lastFmUsername = event.value, errorMessage = null) }
            is DjSettingsEvent.OnLastFmApiKeyChanged -> updateState { it.copy(lastFmApiKey = event.value, errorMessage = null) }
            is DjSettingsEvent.OnLastFmEnabledChanged -> updateState { it.copy(lastFmEnabled = event.enabled, errorMessage = null) }
            DjSettingsEvent.OnSaveClicked -> save()
            DjSettingsEvent.OnTestLlmClicked -> testLlm()
            DjSettingsEvent.OnTestLastFmClicked -> testLastFm()
        }
    }

    private fun applySettings(settings: DjSettings) {
        updateState {
            it.copy(
                llmBaseUrl = settings.llmBaseUrl,
                llmApiKey = "",
                llmApiKeyConfigured = settings.llmApiKey.isNotBlank(),
                llmModel = settings.llmModel,
                lastFmUsername = settings.lastFmUsername,
                lastFmApiKey = "",
                lastFmApiKeyConfigured = settings.lastFmApiKey.isNotBlank(),
                lastFmEnabled = settings.lastFmEnabled,
            )
        }
    }

    private fun save() {
        val state = uiState.value
        if (!state.canSave || state.isSaving) return
        viewModelScope.launch {
            updateState { it.copy(isSaving = true, errorMessage = null, statusMessage = null) }
            runCatching {
                val current = getDjSettingsUseCase.current()
                saveDjSettingsUseCase(
                    DjSettings(
                        llmBaseUrl = state.llmBaseUrl.trim(),
                        llmApiKey = state.llmApiKey.ifBlank { current.llmApiKey },
                        llmModel = state.llmModel.trim(),
                        lastFmUsername = state.lastFmUsername.trim(),
                        lastFmApiKey = state.lastFmApiKey.ifBlank { current.lastFmApiKey },
                        lastFmEnabled = state.lastFmEnabled,
                    ),
                )
            }.onSuccess {
                updateState { it.copy(isSaving = false, statusMessage = "Saved", llmApiKey = "", lastFmApiKey = "") }
            }.onFailure { exception ->
                logger.w("Unable to save DJ settings: ${exception.message}")
                updateState {
                    it.copy(
                        isSaving = false,
                        errorMessage = exception.message ?: "Unable to save settings",
                    )
                }
            }
        }
    }

    private fun testLlm() {
        if (!uiState.value.canTestLlm) return
        viewModelScope.launch {
            updateState { it.copy(isTestingLlm = true, errorMessage = null, statusMessage = null) }
            // Persist first so test uses current form values
            saveAwaitingResult()
            val result = testDjLlmConnectionUseCase()
            updateState {
                it.copy(
                    isTestingLlm = false,
                    statusMessage = if (result.isSuccess) "LLM connection OK" else null,
                    errorMessage = result.exceptionOrNull()?.message,
                )
            }
        }
    }

    private fun testLastFm() {
        if (!uiState.value.canTestLastFm) return
        viewModelScope.launch {
            updateState { it.copy(isTestingLastFm = true, errorMessage = null, statusMessage = null) }
            saveAwaitingResult()
            val result = testDjLastFmConnectionUseCase()
            updateState {
                it.copy(
                    isTestingLastFm = false,
                    statusMessage = if (result.isSuccess) "Last.fm connection OK" else null,
                    errorMessage = result.exceptionOrNull()?.message,
                )
            }
        }
    }

    private suspend fun saveAwaitingResult() {
        val state = uiState.value
        val current = getDjSettingsUseCase.current()
        saveDjSettingsUseCase(
            DjSettings(
                llmBaseUrl = state.llmBaseUrl.trim(),
                llmApiKey = state.llmApiKey.ifBlank { current.llmApiKey },
                llmModel = state.llmModel.trim(),
                lastFmUsername = state.lastFmUsername.trim(),
                lastFmApiKey = state.lastFmApiKey.ifBlank { current.lastFmApiKey },
                lastFmEnabled = state.lastFmEnabled,
            ),
        )
    }
}
