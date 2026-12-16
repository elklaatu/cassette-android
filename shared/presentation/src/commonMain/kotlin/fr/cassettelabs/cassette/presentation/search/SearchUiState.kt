package fr.cassettelabs.cassette.presentation.search

import fr.cassettelabs.cassette.domain.models.Album
import fr.cassettelabs.cassette.domain.models.Artist
import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.presentation.core.mvi.UiState

internal data class SearchUiState(
    val query: String = "",
    val isSearching: Boolean = false,
    val hasSearched: Boolean = false,
    val artists: List<Artist> = emptyList(),
    val albums: List<Album> = emptyList(),
    val tracks: List<Track> = emptyList(),
    val artistCoverArtStatuses: Map<String, CoverArtLoadingStatus> = emptyMap(),
    val albumCoverArtStatuses: Map<String, CoverArtLoadingStatus> = emptyMap(),
    val trackCoverArtStatuses: Map<String, CoverArtLoadingStatus> = emptyMap(),
    val errorMessage: String? = null,
) : UiState {
    val isEmptyResult: Boolean
        get() = hasSearched && !isSearching && artists.isEmpty() && albums.isEmpty() && tracks.isEmpty()
}
