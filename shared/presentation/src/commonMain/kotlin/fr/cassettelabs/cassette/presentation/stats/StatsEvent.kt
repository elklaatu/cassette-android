package fr.cassettelabs.cassette.presentation.stats

import fr.cassettelabs.cassette.domain.models.LastFmPeriod
import fr.cassettelabs.cassette.presentation.core.mvi.Event

internal sealed interface StatsEvent : Event {
    data object OnAppearing : StatsEvent

    data object OnBackClicked : StatsEvent

    data object OnRefresh : StatsEvent

    data object OnConfigureClicked : StatsEvent

    data class OnPeriodSelected(
        val period: LastFmPeriod,
    ) : StatsEvent
}
