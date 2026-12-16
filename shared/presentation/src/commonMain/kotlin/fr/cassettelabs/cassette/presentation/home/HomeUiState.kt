package fr.cassettelabs.cassette.presentation.home

import fr.cassettelabs.cassette.domain.models.Album
import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.domain.models.DjSessionState
import fr.cassettelabs.cassette.domain.models.Playlist
import fr.cassettelabs.cassette.presentation.core.mvi.UiState

internal data class HomeUiState(
    val albums: List<Album> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val albumCoverArtStatuses: Map<String, CoverArtLoadingStatus> = emptyMap(),
    val playlistCoverArtStatuses: Map<String, CoverArtLoadingStatus> = emptyMap(),
    val isLlmConfigured: Boolean = false,
    val djSessionState: DjSessionState = DjSessionState.Idle,
    val showDjDialog: Boolean = false,
    val djVibePrompt: String = "",
    val djStatusMessage: String? = null,
) : UiState {
    val isDjActive: Boolean =
        djSessionState is DjSessionState.Active ||
            djSessionState is DjSessionState.Refilling ||
            djSessionState is DjSessionState.Starting
}
