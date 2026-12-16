package fr.cassettelabs.cassette.presentation.settings.localStorage

import androidx.lifecycle.viewModelScope
import fr.cassettelabs.cassette.core.logger.Logger
import fr.cassettelabs.cassette.domain.usecases.configuration.ClearLibraryCacheUseCase
import fr.cassettelabs.cassette.presentation.core.mvi.BaseViewModel
import kotlinx.coroutines.launch

internal class LocalStorageSettingsViewModel(
    logger: Logger,
    private val clearLibraryCacheUseCase: ClearLibraryCacheUseCase,
) : BaseViewModel<LocalStorageSettingsUiState, LocalStorageSettingsEvent>(
        viewModelName = "LocalStorageSettingsViewModel",
        logger = logger,
        initialState = LocalStorageSettingsUiState(),
    ) {
    override fun handleEvent(event: LocalStorageSettingsEvent) {
        when (event) {
            LocalStorageSettingsEvent.OnBackClicked -> Unit
            LocalStorageSettingsEvent.OnClearLibraryCacheClicked -> clearLibraryCache()
            LocalStorageSettingsEvent.OnClearResultConsumed -> {
                updateState { it.copy(clearSucceeded = false, clearError = false) }
            }
        }
    }

    private fun clearLibraryCache() {
        if (uiState.value.isClearing) return

        viewModelScope.launch {
            updateState { it.copy(isClearing = true, clearSucceeded = false, clearError = false) }
            try {
                clearLibraryCacheUseCase()
                updateState { it.copy(isClearing = false, clearSucceeded = true) }
            } catch (exception: Exception) {
                logger.w("Unable to clear library cache: ${exception.message}")
                updateState { it.copy(isClearing = false, clearError = true) }
            }
        }
    }
}
