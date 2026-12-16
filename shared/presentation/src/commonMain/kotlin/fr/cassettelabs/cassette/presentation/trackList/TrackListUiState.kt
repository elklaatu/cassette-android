package fr.cassettelabs.cassette.presentation.trackList

import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.presentation.core.mvi.UiState

internal data class TrackListUiState(
    val isLoading: Boolean = true,
    val isPullToRefreshIndicatorVisible: Boolean = false,
    val isRefreshing: Boolean = false,
    val tracks: List<Track> = emptyList(),
    val trackCoverArtStatuses: Map<String, CoverArtLoadingStatus> = emptyMap(),
) : UiState
