package fr.cassettelabs.cassette.presentation.settings.lastfm

import androidx.lifecycle.viewModelScope
import fr.cassettelabs.cassette.core.logger.Logger
import fr.cassettelabs.cassette.domain.usecases.dj.GetDjSettingsUseCase
import fr.cassettelabs.cassette.domain.usecases.lastfm.ConnectLastFmUseCase
import fr.cassettelabs.cassette.domain.usecases.lastfm.DisconnectLastFmUseCase
import fr.cassettelabs.cassette.presentation.core.mvi.BaseViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

internal class LastFmSettingsViewModel(
    private val getDjSettingsUseCase: GetDjSettingsUseCase,
    private val connectLastFmUseCase: ConnectLastFmUseCase,
    private val disconnectLastFmUseCase: DisconnectLastFmUseCase,
    logger: Logger,
) : BaseViewModel<LastFmSettingsUiState, LastFmSettingsEvent>(
        viewModelName = "LastFmSettingsViewModel",
        logger = logger,
        initialState = LastFmSettingsUiState(),
    ) {
    init {
        getDjSettingsUseCase()
            .onEach { settings ->
                updateState {
                    it.copy(
                        username = settings.lastFmUsername,
                        apiKey = "",
                        apiKeyConfigured = settings.lastFmApiKey.isNotBlank(),
                        isConnected = settings.hasLastFmCredentials,
                    )
                }
            }.launchIn(viewModelScope)
    }

    override fun handleEvent(event: LastFmSettingsEvent) {
        when (event) {
            LastFmSettingsEvent.OnAppearing -> Unit
            LastFmSettingsEvent.OnBackClicked -> Unit
            is LastFmSettingsEvent.OnUsernameChanged ->
                updateState { it.copy(username = event.value, errorMessage = null, statusMessage = null) }
            is LastFmSettingsEvent.OnApiKeyChanged ->
                updateState { it.copy(apiKey = event.value, errorMessage = null, statusMessage = null) }
            LastFmSettingsEvent.OnConnectClicked -> connect()
            LastFmSettingsEvent.OnDisconnectClicked -> disconnect()
        }
    }

    private fun connect() {
        val state = uiState.value
        if (!state.canConnect) return
        viewModelScope.launch {
            updateState { it.copy(isConnecting = true, errorMessage = null, statusMessage = null) }
            val current = getDjSettingsUseCase.current()
            val apiKey = state.apiKey.ifBlank { current.lastFmApiKey }
            val result = connectLastFmUseCase(username = state.username, apiKey = apiKey)
            updateState {
                it.copy(
                    isConnecting = false,
                    apiKey = "",
                    statusMessage = if (result.isSuccess) "Connected to Last.fm" else null,
                    errorMessage = result.exceptionOrNull()?.message,
                )
            }
        }
    }

    private fun disconnect() {
        if (!uiState.value.canDisconnect) return
        viewModelScope.launch {
            updateState { it.copy(isDisconnecting = true, errorMessage = null, statusMessage = null) }
            runCatching { disconnectLastFmUseCase() }
                .onSuccess {
                    updateState {
                        it.copy(
                            isDisconnecting = false,
                            username = "",
                            apiKey = "",
                            apiKeyConfigured = false,
                            isConnected = false,
                            statusMessage = "Disconnected",
                        )
                    }
                }.onFailure { exception ->
                    updateState {
                        it.copy(
                            isDisconnecting = false,
                            errorMessage = exception.message ?: "Unable to disconnect",
                        )
                    }
                }
        }
    }
}
