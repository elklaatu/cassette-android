package fr.cassettelabs.cassette.presentation.artistList

import androidx.lifecycle.viewModelScope
import fr.cassettelabs.cassette.core.logger.Logger
import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.domain.usecases.GetAlbumCoverArtUseCase
import fr.cassettelabs.cassette.domain.usecases.artistList.GetAllArtistsUseCase
import fr.cassettelabs.cassette.domain.usecases.artistList.RefreshArtistsUseCase
import fr.cassettelabs.cassette.presentation.core.mvi.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

internal class ArtistListViewModel(
    private val getAllArtistsUseCase: GetAllArtistsUseCase,
    private val refreshArtistsUseCase: RefreshArtistsUseCase,
    private val getAlbumCoverArtUseCase: GetAlbumCoverArtUseCase,
    logger: Logger,
) : BaseViewModel<ArtistListUiState, ArtistListEvent>(
        viewModelName = "ArtistListViewModel",
        logger = logger,
        initialState = ArtistListUiState(),
    ) {
    private var observingArtistsJob: Job? = null
    private var refreshingArtistsJob: Job? = null
    private val coverArtJobs = mutableMapOf<String, Job>()

    override fun handleEvent(event: ArtistListEvent) {
        when (event) {
            ArtistListEvent.OnAppearing -> {
                observingArtistsJob?.cancel()
                observingArtistsJob =
                    viewModelScope.launch {
                        getAllArtistsUseCase()
                            .onStart { updateState { it.copy(isLoading = true) } }
                            .collect { artists ->
                                updateState { it.copy(isLoading = false, artists = artists) }
                            }
                    }

                if (refreshingArtistsJob?.isActive?.not() ?: true) {
                    refreshingArtistsJob =
                        viewModelScope.launch {
                            updateState { it.copy(isRefreshing = true) }
                            refreshArtists()
                        }
                    refreshingArtistsJob?.invokeOnCompletion {
                        updateState { it.copy(isRefreshing = false) }
                    }
                }
            }

            ArtistListEvent.OnRefresh -> {
                if (refreshingArtistsJob?.isActive == true) {
                    logger.w("refreshingArtistsJob is active, can't refresh artists")
                    return
                }

                refreshingArtistsJob =
                    viewModelScope.launch {
                        updateState { it.copy(isRefreshing = true, isPullToRefreshIndicatorVisible = true) }
                        refreshArtists()
                    }
                refreshingArtistsJob?.invokeOnCompletion {
                    updateState { it.copy(isRefreshing = false, isPullToRefreshIndicatorVisible = false) }
                }
            }

            ArtistListEvent.OnBackClicked -> Unit
            is ArtistListEvent.OnArtistClicked -> Unit
            is ArtistListEvent.OnArtistCoverArtAppeared -> downloadArtistCoverArtIfNeeded(event.artistId)
        }
    }

    private suspend fun refreshArtists() {
        try {
            refreshArtistsUseCase()
        } catch (exception: Exception) {
            logger.w("Unable to refresh artists" + ": " + exception.message)
        }
    }

    private fun downloadArtistCoverArtIfNeeded(artistId: String) {
        val state = uiState.value
        val artist = state.artists.firstOrNull { it.id == artistId } ?: return
        val currentStatus = state.artistCoverArtStatuses[artistId]

        if (artist.coverArtFilePath != null || currentStatus != null || coverArtJobs[artistId]?.isActive == true) return

        val coverArtId = artist.coverArt ?: return
        coverArtJobs[artistId] =
            getAlbumCoverArtUseCase(
                coverArtId = coverArtId,
                size = COVER_ART_SIZE,
            ).onEach { status ->
                if (status is CoverArtLoadingStatus.Error) {
                    logger.w("Unable to load cover art for artist ${artist.id}" + ": " + status.throwable.message)
                }
                updateState { currentState ->
                    currentState.copy(artistCoverArtStatuses = currentState.artistCoverArtStatuses + (artist.id to status))
                }
            }.launchIn(viewModelScope).also { job ->
                job.invokeOnCompletion { coverArtJobs.remove(artistId) }
            }
    }

    private companion object {
        const val COVER_ART_SIZE = 240
    }
}
