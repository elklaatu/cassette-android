package fr.cassettelabs.cassette.presentation.settings.localStorage

import fr.cassettelabs.cassette.presentation.core.mvi.UiState

internal data class LocalStorageSettingsUiState(
    val isClearing: Boolean = false,
    val clearSucceeded: Boolean = false,
    val clearError: Boolean = false,
) : UiState
