package fr.cassettelabs.cassette.presentation.settings.localStorage

import fr.cassettelabs.cassette.presentation.core.mvi.Event

internal sealed interface LocalStorageSettingsEvent : Event {
    data object OnBackClicked : LocalStorageSettingsEvent

    data object OnClearLibraryCacheClicked : LocalStorageSettingsEvent

    data object OnClearResultConsumed : LocalStorageSettingsEvent
}
