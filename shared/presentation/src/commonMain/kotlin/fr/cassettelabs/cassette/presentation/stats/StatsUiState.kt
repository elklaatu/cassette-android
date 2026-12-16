package fr.cassettelabs.cassette.presentation.stats

import fr.cassettelabs.cassette.domain.models.LastFmChartAlbum
import fr.cassettelabs.cassette.domain.models.LastFmChartArtist
import fr.cassettelabs.cassette.domain.models.LastFmChartTrack
import fr.cassettelabs.cassette.domain.models.LastFmPeriod
import fr.cassettelabs.cassette.domain.models.LastFmRecentTrack
import fr.cassettelabs.cassette.domain.models.LastFmUserInfo
import fr.cassettelabs.cassette.presentation.core.mvi.UiState

internal data class StatsUiState(
    val isConfigured: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val selectedPeriod: LastFmPeriod = LastFmPeriod.SevenDay,
    val user: LastFmUserInfo? = null,
    val topArtists: List<LastFmChartArtist> = emptyList(),
    val topTracks: List<LastFmChartTrack> = emptyList(),
    val topAlbums: List<LastFmChartAlbum> = emptyList(),
    val recentTracks: List<LastFmRecentTrack> = emptyList(),
    val wrappedArtists: List<LastFmChartArtist> = emptyList(),
    val wrappedTracks: List<LastFmChartTrack> = emptyList(),
    val wrappedAlbums: List<LastFmChartAlbum> = emptyList(),
    val errorMessage: String? = null,
) : UiState {
    val showEmptyCredentials: Boolean = !isConfigured && !isLoading
    val showContent: Boolean = isConfigured && user != null && errorMessage == null
}
