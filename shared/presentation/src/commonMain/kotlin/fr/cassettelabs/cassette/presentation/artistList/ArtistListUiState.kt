package fr.cassettelabs.cassette.presentation.artistList

import fr.cassettelabs.cassette.domain.models.Artist
import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.presentation.core.mvi.UiState

internal data class ArtistListUiState(
    val isLoading: Boolean = true,
    val isPullToRefreshIndicatorVisible: Boolean = false,
    val isRefreshing: Boolean = false,
    val artists: List<Artist> = emptyList(),
    val artistCoverArtStatuses: Map<String, CoverArtLoadingStatus> = emptyMap(),
) : UiState
