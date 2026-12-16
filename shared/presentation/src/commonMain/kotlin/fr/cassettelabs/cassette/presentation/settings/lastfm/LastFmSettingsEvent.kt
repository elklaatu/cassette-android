package fr.cassettelabs.cassette.presentation.settings.lastfm

import fr.cassettelabs.cassette.presentation.core.mvi.Event
import fr.cassettelabs.cassette.presentation.core.mvi.SensitiveEvent

internal sealed interface LastFmSettingsEvent : Event {
    data object OnAppearing : LastFmSettingsEvent

    data object OnBackClicked : LastFmSettingsEvent

    data class OnUsernameChanged(
        val value: String,
    ) : LastFmSettingsEvent

    data class OnApiKeyChanged(
        val value: String,
    ) : LastFmSettingsEvent,
        SensitiveEvent

    data object OnConnectClicked : LastFmSettingsEvent

    data object OnDisconnectClicked : LastFmSettingsEvent
}
