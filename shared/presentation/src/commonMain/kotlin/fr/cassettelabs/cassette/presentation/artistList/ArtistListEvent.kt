package fr.cassettelabs.cassette.presentation.artistList

import fr.cassettelabs.cassette.presentation.core.mvi.Event

internal sealed interface ArtistListEvent : Event {
    data object OnAppearing : ArtistListEvent

    data object OnRefresh : ArtistListEvent

    data object OnBackClicked : ArtistListEvent

    data class OnArtistClicked(
        val artistId: String,
    ) : ArtistListEvent

    data class OnArtistCoverArtAppeared(
        val artistId: String,
    ) : ArtistListEvent
}
