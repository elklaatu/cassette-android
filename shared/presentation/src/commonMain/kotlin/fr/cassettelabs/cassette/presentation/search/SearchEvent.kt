package fr.cassettelabs.cassette.presentation.search

import fr.cassettelabs.cassette.presentation.core.mvi.Event

internal sealed interface SearchEvent : Event {
    data object OnAppearing : SearchEvent

    data object OnBackClicked : SearchEvent

    data class OnQueryChanged(
        val query: String,
    ) : SearchEvent

    data class OnArtistClicked(
        val artistId: String,
    ) : SearchEvent

    data class OnAlbumClicked(
        val albumId: String,
    ) : SearchEvent

    data class OnTrackClicked(
        val trackId: String,
    ) : SearchEvent

    data class OnArtistCoverArtAppeared(
        val artistId: String,
    ) : SearchEvent

    data class OnAlbumCoverArtAppeared(
        val albumId: String,
    ) : SearchEvent

    data class OnTrackCoverArtAppeared(
        val trackId: String,
    ) : SearchEvent
}
