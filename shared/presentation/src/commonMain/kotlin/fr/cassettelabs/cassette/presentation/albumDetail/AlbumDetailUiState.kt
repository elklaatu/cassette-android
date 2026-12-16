package fr.cassettelabs.cassette.presentation.albumDetail

import fr.cassettelabs.cassette.domain.models.Album
import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.domain.models.Playlist
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.presentation.core.mvi.UiState

internal data class AlbumDetailUiState(
    val albumId: String = "",
    val album: Album? = null,
    val tracks: List<Track> = emptyList(),
    val currentTrackId: String? = null,
    val isPlaying: Boolean = false,
    val coverArtStatus: CoverArtLoadingStatus? = null,
    val albumStarred: Boolean = false,
    val trackStarredStatuses: Map<String, Boolean> = emptyMap(),

    val isLoading: Boolean = false,
    val isTracksLoading: Boolean = false,

    val isPullToRefreshIndicatorVisible: Boolean = false,
    val isRefreshing: Boolean = false,

    val playlistPickerTrackIds: List<String>? = null,
    val playlistPickerPlaylists: List<Playlist> = emptyList(),
    val isPlaylistPickerLoading: Boolean = false,
    val isAddingToPlaylist: Boolean = false,
    val playlistPickerError: String? = null,
    val addToPlaylistSucceeded: Boolean = false,
) : UiState {
    val isPlaylistPickerVisible: Boolean
        get() = playlistPickerTrackIds != null
}
