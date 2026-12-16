package fr.cassettelabs.cassette.presentation.trackList

import androidx.lifecycle.viewModelScope
import fr.cassettelabs.cassette.core.logger.Logger
import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.domain.usecases.GetAlbumCoverArtUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.PlayTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.trackList.ObserveAllTracksUseCase
import fr.cassettelabs.cassette.domain.usecases.trackList.RefreshTracksUseCase
import fr.cassettelabs.cassette.presentation.core.mvi.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

internal class TrackListViewModel(
    private val observeAllTracksUseCase: ObserveAllTracksUseCase,
    private val refreshTracksUseCase: RefreshTracksUseCase,
    private val getAlbumCoverArtUseCase: GetAlbumCoverArtUseCase,
    private val playTrackUseCase: PlayTrackUseCase,
    logger: Logger,
) : BaseViewModel<TrackListUiState, TrackListEvent>(
        viewModelName = "TrackListViewModel",
        logger = logger,
        initialState = TrackListUiState(),
    ) {
    private var observingTracksJob: Job? = null
    private var refreshingTracksJob: Job? = null
    private val coverArtJobs = mutableMapOf<String, Job>()

    override fun handleEvent(event: TrackListEvent) {
        when (event) {
            TrackListEvent.OnAppearing -> {
                observingTracksJob?.cancel()
                observingTracksJob =
                    viewModelScope.launch {
                        observeAllTracksUseCase()
                            .onStart { updateState { it.copy(isLoading = true) } }
                            .collect { tracks ->
                                updateState { it.copy(isLoading = false, tracks = tracks) }
                            }
                    }

                if (refreshingTracksJob?.isActive?.not() ?: true) {
                    refreshingTracksJob =
                        viewModelScope.launch {
                            updateState { it.copy(isRefreshing = true) }
                            refreshTracks()
                        }
                    refreshingTracksJob?.invokeOnCompletion {
                        updateState { it.copy(isRefreshing = false) }
                    }
                }
            }

            TrackListEvent.OnRefresh -> {
                if (refreshingTracksJob?.isActive == true) {
                    logger.w("refreshingTracksJob is active, can't refresh tracks")
                    return
                }

                refreshingTracksJob =
                    viewModelScope.launch {
                        updateState { it.copy(isRefreshing = true, isPullToRefreshIndicatorVisible = true) }
                        refreshTracks()
                    }
                refreshingTracksJob?.invokeOnCompletion {
                    updateState { it.copy(isRefreshing = false, isPullToRefreshIndicatorVisible = false) }
                }
            }

            TrackListEvent.OnBackClicked -> Unit
            is TrackListEvent.OnTrackClicked -> playTrack(event.trackId)
            is TrackListEvent.OnTrackCoverArtAppeared -> downloadTrackCoverArtIfNeeded(event.trackId)
        }
    }

    private suspend fun refreshTracks() {
        try {
            refreshTracksUseCase()
        } catch (exception: Exception) {
            logger.w("Unable to refresh tracks" + ": " + exception.message)
        }
    }

    private fun playTrack(trackId: String) {
        val contextTracks = uiState.value.tracks
        contextTracks
            .firstOrNull { it.id == trackId }
            ?.let { currentTrack ->
                viewModelScope.launch {
                    playTrackUseCase(currentTrack = currentTrack, contextTracks = contextTracks)
                }
            }
    }

    private fun downloadTrackCoverArtIfNeeded(trackId: String) {
        val state = uiState.value
        val track = state.tracks.firstOrNull { it.id == trackId } ?: return
        val currentStatus = state.trackCoverArtStatuses[trackId]

        if (track.coverArtFilePath != null || currentStatus != null || coverArtJobs[trackId]?.isActive == true) return

        val coverArtId = track.coverArt ?: return
        coverArtJobs[trackId] =
            getAlbumCoverArtUseCase(
                coverArtId = coverArtId,
                size = COVER_ART_SIZE,
                albumId = track.albumId,
            ).onEach { status ->
                if (status is CoverArtLoadingStatus.Error) {
                    logger.w("Unable to load cover art for track ${track.id}" + ": " + status.throwable.message)
                }
                if (status is CoverArtLoadingStatus.Loaded) {
                    updateTrackCoverArt(track = track, coverArtFilePath = status.filePath)
                }
                updateState { currentState ->
                    currentState.copy(trackCoverArtStatuses = currentState.trackCoverArtStatuses + (track.id to status))
                }
            }.launchIn(viewModelScope).also { job ->
                job.invokeOnCompletion { coverArtJobs.remove(trackId) }
            }
    }

    private fun updateTrackCoverArt(
        track: Track,
        coverArtFilePath: String,
    ) {
        updateState { state ->
            state.copy(
                tracks =
                    state.tracks.map { stateTrack ->
                        if (stateTrack.id == track.id) stateTrack.copy(coverArtFilePath = coverArtFilePath) else stateTrack
                    },
            )
        }
    }

    private companion object {
        const val COVER_ART_SIZE = 160
    }
}
