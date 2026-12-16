package fr.cassettelabs.cassette.presentation.playlistList

import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.domain.models.Playlist
import fr.cassettelabs.cassette.presentation.core.mvi.UiState

internal data class PlaylistListUiState(
    val isLoading: Boolean = true,
    val isPullToRefreshIndicatorVisible: Boolean = false,
    val isRefreshing: Boolean = false,
    val playlists: List<Playlist> = emptyList(),
    val playlistCoverArtStatuses: Map<String, CoverArtLoadingStatus> = emptyMap(),
    val isImporting: Boolean = false,
    val importSummary: PlaylistImportSummary? = null,
    val importError: PlaylistImportError? = null,
) : UiState

internal data class PlaylistImportSummary(
    val playlistId: String,
    val playlistName: String,
    val matchedCount: Int,
    val unmatchedCount: Int,
    val totalCount: Int,
)

internal enum class PlaylistImportError {
    Generic,
    InvalidFile,
    ReadFailed,
    Unsupported,
}
