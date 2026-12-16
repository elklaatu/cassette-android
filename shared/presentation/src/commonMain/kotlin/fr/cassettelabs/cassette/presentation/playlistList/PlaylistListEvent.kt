package fr.cassettelabs.cassette.presentation.playlistList

import fr.cassettelabs.cassette.presentation.core.mvi.Event

internal sealed interface PlaylistListEvent : Event {
    data object OnAppearing : PlaylistListEvent

    data object OnRefresh : PlaylistListEvent

    data object OnCreatePlaylistClicked : PlaylistListEvent

    data object OnImportPlaylistClicked : PlaylistListEvent

    data class OnM3uFileSelected(
        val fileName: String,
        val content: String,
    ) : PlaylistListEvent

    data object OnImportInvalidFile : PlaylistListEvent

    data object OnImportReadError : PlaylistListEvent

    data object OnImportUnsupported : PlaylistListEvent

    data object OnImportResultConsumed : PlaylistListEvent

    data class OnPlaylistClicked(
        val playlistId: String,
    ) : PlaylistListEvent

    data class OnPlaylistCoverArtAppeared(
        val playlistId: String,
    ) : PlaylistListEvent
}
