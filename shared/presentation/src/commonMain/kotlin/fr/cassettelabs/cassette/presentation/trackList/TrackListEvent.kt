package fr.cassettelabs.cassette.presentation.trackList

import fr.cassettelabs.cassette.presentation.core.mvi.Event

internal sealed interface TrackListEvent : Event {
    data object OnAppearing : TrackListEvent

    data object OnRefresh : TrackListEvent

    data object OnBackClicked : TrackListEvent

    data class OnTrackClicked(
        val trackId: String,
    ) : TrackListEvent

    data class OnTrackCoverArtAppeared(
        val trackId: String,
    ) : TrackListEvent
}
