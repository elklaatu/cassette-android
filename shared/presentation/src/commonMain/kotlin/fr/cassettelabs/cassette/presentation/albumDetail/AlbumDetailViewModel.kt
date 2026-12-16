package fr.cassettelabs.cassette.presentation.albumDetail

import androidx.lifecycle.viewModelScope
import fr.cassettelabs.cassette.core.logger.Logger
import fr.cassettelabs.cassette.domain.models.Album
import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.domain.models.PlaybackContext
import fr.cassettelabs.cassette.domain.models.PlaybackContextType
import fr.cassettelabs.cassette.domain.usecases.GetAlbumCoverArtUseCase
import fr.cassettelabs.cassette.domain.usecases.GetCurrentTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.albumDetail.GetAlbumTracksUseCase
import fr.cassettelabs.cassette.domain.usecases.albumDetail.GetAlbumUseCase
import fr.cassettelabs.cassette.domain.usecases.albumDetail.RefreshAlbumTracksUseCase
import fr.cassettelabs.cassette.domain.usecases.albumDetail.RefreshAlbumUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.EnqueueUpcomingTracksUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.GetPlaybackStateUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.PlayTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.playlistDetail.AddTracksToPlaylistUseCase
import fr.cassettelabs.cassette.domain.usecases.playlistList.GetAllPlaylistsUseCase
import fr.cassettelabs.cassette.domain.usecases.playlistList.RefreshPlaylistsUseCase
import fr.cassettelabs.cassette.domain.usecases.starred.SetAlbumStarredUseCase
import fr.cassettelabs.cassette.domain.usecases.starred.SetTrackStarredUseCase
import fr.cassettelabs.cassette.presentation.core.mvi.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

internal class AlbumDetailViewModel(
    private val albumId: String,
    private val getAlbumUseCase: GetAlbumUseCase,
    private val getAlbumTracksUseCase: GetAlbumTracksUseCase,
    private val getAlbumCoverArtUseCase: GetAlbumCoverArtUseCase,
    private val refreshAlbumUseCase: RefreshAlbumUseCase,
    private val refreshAlbumTracksUseCase: RefreshAlbumTracksUseCase,
    private val getCurrentTrackUseCase: GetCurrentTrackUseCase,
    private val getPlaybackStateUseCase: GetPlaybackStateUseCase,
    private val playTrackUseCase: PlayTrackUseCase,
    private val enqueueUpcomingTracksUseCase: EnqueueUpcomingTracksUseCase,
    private val setTrackStarredUseCase: SetTrackStarredUseCase,
    private val setAlbumStarredUseCase: SetAlbumStarredUseCase,
    private val getAllPlaylistsUseCase: GetAllPlaylistsUseCase,
    private val refreshPlaylistsUseCase: RefreshPlaylistsUseCase,
    private val addTracksToPlaylistUseCase: AddTracksToPlaylistUseCase,
    logger: Logger,
) : BaseViewModel<AlbumDetailUiState, AlbumDetailEvent>(
    viewModelName = "AlbumDetailViewModel",
    logger = logger,
    initialState = AlbumDetailUiState(albumId = albumId),
) {
    private var observingPlaylistsJob: Job? = null

    override fun handleEvent(event: AlbumDetailEvent) {
        when (event) {
            AlbumDetailEvent.OnBackClicked -> Unit
            is AlbumDetailEvent.OnArtistClicked -> Unit
            AlbumDetailEvent.OnAppearing -> {
                loadAlbum()
                loadAlbumTracks()

                getCurrentTrackUseCase()
                    .onEach { currentTrack ->
                        updateState { it.copy(currentTrackId = currentTrack?.id) }
                    }.launchIn(viewModelScope)

                getPlaybackStateUseCase()
                    .onEach { playbackState ->
                        updateState { it.copy(isPlaying = playbackState.isPlaying) }
                    }.launchIn(viewModelScope)
            }
            AlbumDetailEvent.OnRefresh -> refreshAlbumDetail()
            is AlbumDetailEvent.OnTrackClicked -> playTrack(event.trackId)
            is AlbumDetailEvent.OnTrackMoreClicked -> Unit
            is AlbumDetailEvent.OnLikeTrack -> toggleTrackStarred(event.trackId)
            is AlbumDetailEvent.OnAddToPlaylist -> openPlaylistPicker(listOf(event.trackId))
            is AlbumDetailEvent.OnAddToQueue -> enqueueTrack(event.trackId)
            AlbumDetailEvent.OnMenuClicked -> Unit
            AlbumDetailEvent.OnLikeAlbum -> toggleAlbumStarred()
            AlbumDetailEvent.OnAddAlbumToPlaylist -> {
                openPlaylistPicker(uiState.value.tracks.map { it.id })
            }
            AlbumDetailEvent.OnAddAlbumToQueue -> enqueueAlbumTracks()
            AlbumDetailEvent.OnPlaylistPickerDismissed -> dismissPlaylistPicker()
            is AlbumDetailEvent.OnPlaylistPicked -> addTracksToSelectedPlaylist(event.playlistId)
            AlbumDetailEvent.OnAddToPlaylistResultConsumed -> {
                updateState { it.copy(addToPlaylistSucceeded = false) }
            }
        }
    }

    private fun playTrack(trackId: String) {
        val album = uiState.value.album ?: return
        val contextTracks = albumContextTracks(album)
        contextTracks
            .firstOrNull { it.id == trackId }
            ?.let { currentTrack ->
                viewModelScope.launch {
                    playTrackUseCase(
                        currentTrack = currentTrack,
                        contextTracks = contextTracks,
                        context = PlaybackContext(type = PlaybackContextType.Album, id = album.id),
                    )
                }
            }
    }

    private fun enqueueTrack(trackId: String) {
        val album = uiState.value.album ?: return
        val track = albumContextTracks(album).firstOrNull { it.id == trackId } ?: return
        viewModelScope.launch {
            try {
                enqueueUpcomingTracksUseCase(listOf(track))
            } catch (exception: Exception) {
                logger.w("Unable to add track $trackId to queue" + ": " + exception.message)
            }
        }
    }

    private fun enqueueAlbumTracks() {
        val album = uiState.value.album ?: return
        val tracks = albumContextTracks(album)
        if (tracks.isEmpty()) return
        viewModelScope.launch {
            try {
                enqueueUpcomingTracksUseCase(tracks)
            } catch (exception: Exception) {
                logger.w("Unable to add album $albumId tracks to queue" + ": " + exception.message)
            }
        }
    }

    private fun albumContextTracks(album: Album) =
        uiState.value.tracks.map { track ->
            track.copy(
                albumId = album.id,
                albumName = album.name,
                coverArt = album.coverArt ?: album.id,
                coverArtFilePath = album.coverArtFilePath,
            )
        }

    private fun loadAlbum() {
        viewModelScope.launch {
            updateState { it.copy(isLoading = true) }
            try {
                val album = getAlbumUseCase(albumId)
                updateState { it.copy(isLoading = false, album = album) }
                album?.let { loadCoverArt(it) }
            } catch (exception: Exception) {
                logger.w("Unable to load album $albumId" + ": " + exception.message)
                updateState { it.copy(isLoading = false) }
            }
        }
    }

    private fun refreshAlbumDetail() {
        viewModelScope.launch {
            updateState { it.copy(isRefreshing = true, isPullToRefreshIndicatorVisible = true) }

            try {
                val album = refreshAlbumUseCase(albumId)
                updateState { it.copy(album = album) }
                loadCoverArt(album)
            } catch (exception: Exception) {
                logger.w("Unable to refresh album $albumId" + ": " + exception.message)
            }

            try {
                val tracks = refreshAlbumTracksUseCase(albumId)
                updateState { it.copy(tracks = tracks) }
            } catch (exception: Exception) {
                logger.w("Unable to refresh album tracks $albumId" + ": " + exception.message)
            }
        }.invokeOnCompletion {
            updateState { it.copy(isRefreshing = false, isPullToRefreshIndicatorVisible = false) }
        }
    }

    private fun loadCoverArt(album: Album) {
        getAlbumCoverArtUseCase(
            coverArtId = album.coverArt ?: album.id,
            size = COVER_ART_SIZE,
            albumId = album.id,
        ).onEach { status ->
            if (status is CoverArtLoadingStatus.Error) {
                logger.w("Unable to load cover art for album ${album.id}" + ": " + status.throwable.message)
            }
            updateState { it.copy(coverArtStatus = status) }
        }.launchIn(viewModelScope)
    }

    private fun loadAlbumTracks() {
        viewModelScope.launch {
            updateState { it.copy(isTracksLoading = true) }
            try {
                val tracks = getAlbumTracksUseCase(albumId)
                updateState { it.copy(isTracksLoading = false, tracks = tracks) }
            } catch (exception: Exception) {
                logger.w("Unable to load album tracks $albumId" + ": " + exception.message)
                updateState { it.copy(isTracksLoading = false) }
            }
        }
    }

    private fun toggleTrackStarred(trackId: String) {
        viewModelScope.launch {
            val currentTrack = uiState.value.tracks.firstOrNull { it.id == trackId } ?: return@launch
            val currentStatus = uiState.value.trackStarredStatuses[trackId] ?: (currentTrack.starredAt != null)
            val newStatus = !currentStatus
            updateState { it.copy(trackStarredStatuses = it.trackStarredStatuses + (trackId to newStatus)) }
            try {
                setTrackStarredUseCase(trackId = trackId, isStarred = newStatus)
            } catch (exception: Exception) {
                logger.w("Unable to toggle track starred $trackId" + ": " + exception.message)
                updateState { it.copy(trackStarredStatuses = it.trackStarredStatuses + (trackId to currentStatus)) }
            }
        }
    }

    private fun toggleAlbumStarred() {
        viewModelScope.launch {
            val currentStatus = uiState.value.albumStarred || uiState.value.album?.starredAt != null
            val newStatus = !currentStatus
            updateState { it.copy(albumStarred = newStatus) }
            try {
                setAlbumStarredUseCase(albumId = albumId, isStarred = newStatus)
            } catch (exception: Exception) {
                logger.w("Unable to toggle album starred $albumId" + ": " + exception.message)
                updateState { it.copy(albumStarred = currentStatus) }
            }
        }
    }

    private fun openPlaylistPicker(trackIds: List<String>) {
        val songIds = trackIds.map { it.trim() }.filter { it.isNotEmpty() }
        if (songIds.isEmpty()) return

        observingPlaylistsJob?.cancel()
        updateState {
            it.copy(
                playlistPickerTrackIds = songIds,
                playlistPickerPlaylists = emptyList(),
                isPlaylistPickerLoading = true,
                isAddingToPlaylist = false,
                playlistPickerError = null,
            )
        }

        observingPlaylistsJob =
            viewModelScope.launch {
                try {
                    refreshPlaylistsUseCase()
                } catch (exception: Exception) {
                    logger.w("Unable to refresh playlists for picker" + ": " + exception.message)
                }

                getAllPlaylistsUseCase().collect { playlists ->
                    updateState {
                        it.copy(
                            isPlaylistPickerLoading = false,
                            playlistPickerPlaylists = playlists,
                        )
                    }
                }
            }
    }

    private fun dismissPlaylistPicker() {
        observingPlaylistsJob?.cancel()
        observingPlaylistsJob = null
        updateState {
            it.copy(
                playlistPickerTrackIds = null,
                playlistPickerPlaylists = emptyList(),
                isPlaylistPickerLoading = false,
                isAddingToPlaylist = false,
                playlistPickerError = null,
            )
        }
    }

    private fun addTracksToSelectedPlaylist(playlistId: String) {
        val trackIds = uiState.value.playlistPickerTrackIds ?: return
        if (uiState.value.isAddingToPlaylist) return

        viewModelScope.launch {
            updateState { it.copy(isAddingToPlaylist = true, playlistPickerError = null) }
            try {
                addTracksToPlaylistUseCase(playlistId = playlistId, trackIds = trackIds)
                observingPlaylistsJob?.cancel()
                observingPlaylistsJob = null
                updateState {
                    it.copy(
                        playlistPickerTrackIds = null,
                        playlistPickerPlaylists = emptyList(),
                        isPlaylistPickerLoading = false,
                        isAddingToPlaylist = false,
                        playlistPickerError = null,
                        addToPlaylistSucceeded = true,
                    )
                }
            } catch (exception: Exception) {
                logger.w("Unable to add tracks to playlist $playlistId" + ": " + exception.message)
                updateState {
                    it.copy(
                        isAddingToPlaylist = false,
                        playlistPickerError = exception.message,
                    )
                }
            }
        }
    }

    private companion object {
        const val COVER_ART_SIZE = 900
    }
}
