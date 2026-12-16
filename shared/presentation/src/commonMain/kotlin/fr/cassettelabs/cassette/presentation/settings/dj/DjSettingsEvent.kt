package fr.cassettelabs.cassette.presentation.settings.dj

import fr.cassettelabs.cassette.presentation.core.mvi.Event

internal sealed interface DjSettingsEvent : Event {
    data object OnAppearing : DjSettingsEvent

    data object OnBackClicked : DjSettingsEvent

    data class OnLlmBaseUrlChanged(
        val value: String,
    ) : DjSettingsEvent

    data class OnLlmApiKeyChanged(
        val value: String,
    ) : DjSettingsEvent

    data class OnLlmModelChanged(
        val value: String,
    ) : DjSettingsEvent

    data class OnLastFmUsernameChanged(
        val value: String,
    ) : DjSettingsEvent

    data class OnLastFmApiKeyChanged(
        val value: String,
    ) : DjSettingsEvent

    data class OnLastFmEnabledChanged(
        val enabled: Boolean,
    ) : DjSettingsEvent

    data object OnSaveClicked : DjSettingsEvent

    data object OnTestLlmClicked : DjSettingsEvent

    data object OnTestLastFmClicked : DjSettingsEvent
}
