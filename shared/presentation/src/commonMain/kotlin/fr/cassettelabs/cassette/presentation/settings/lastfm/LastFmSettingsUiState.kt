package fr.cassettelabs.cassette.presentation.settings.lastfm

import fr.cassettelabs.cassette.presentation.core.mvi.UiState

internal data class LastFmSettingsUiState(
    val username: String = "",
    val apiKey: String = "",
    val apiKeyConfigured: Boolean = false,
    val isConnected: Boolean = false,
    val isConnecting: Boolean = false,
    val isDisconnecting: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
) : UiState {
    val canConnect: Boolean =
        username.isNotBlank() &&
            (apiKey.isNotBlank() || apiKeyConfigured) &&
            !isConnecting &&
            !isDisconnecting

    val canDisconnect: Boolean = isConnected && !isConnecting && !isDisconnecting
}
