package fr.cassettelabs.cassette.presentation.search

import androidx.lifecycle.viewModelScope
import fr.cassettelabs.cassette.core.logger.Logger
import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.domain.usecases.GetAlbumCoverArtUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.PlayTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.search.SearchLibraryUseCase
import fr.cassettelabs.cassette.presentation.core.mvi.BaseViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
internal class SearchViewModel(
    private val searchLibraryUseCase: SearchLibraryUseCase,
    private val getAlbumCoverArtUseCase: GetAlbumCoverArtUseCase,
    private val playTrackUseCase: PlayTrackUseCase,
    logger: Logger,
) : BaseViewModel<SearchUiState, SearchEvent>(
        viewModelName = "SearchViewModel",
        logger = logger,
        initialState = SearchUiState(),
    ) {
    private val queryFlow = MutableStateFlow("")
    private var searchJob: Job? = null
    private val coverArtJobs = mutableMapOf<String, Job>()

    override fun handleEvent(event: SearchEvent) {
        when (event) {
            SearchEvent.OnAppearing -> observeQuery()
            SearchEvent.OnBackClicked -> Unit
            is SearchEvent.OnQueryChanged -> {
                updateState { it.copy(query = event.query) }
                queryFlow.value = event.query
            }
            is SearchEvent.OnArtistClicked -> Unit
            is SearchEvent.OnAlbumClicked -> Unit
            is SearchEvent.OnTrackClicked -> playTrack(event.trackId)
            is SearchEvent.OnArtistCoverArtAppeared -> downloadArtistCoverArtIfNeeded(event.artistId)
            is SearchEvent.OnAlbumCoverArtAppeared -> downloadAlbumCoverArtIfNeeded(event.albumId)
            is SearchEvent.OnTrackCoverArtAppeared -> downloadTrackCoverArtIfNeeded(event.trackId)
        }
    }

    private fun observeQuery() {
        if (searchJob?.isActive == true) return

        searchJob =
            queryFlow
                .debounce(DEBOUNCE_MS)
                .distinctUntilChanged()
                .onEach { query -> performSearch(query) }
                .launchIn(viewModelScope)
    }

    private suspend fun performSearch(query: String) {
        if (query.isBlank()) {
            updateState {
                it.copy(
                    isSearching = false,
                    hasSearched = false,
                    artists = emptyList(),
                    albums = emptyList(),
                    tracks = emptyList(),
                    errorMessage = null,
                )
            }
            return
        }

        updateState { it.copy(isSearching = true, errorMessage = null) }
        try {
            val result = searchLibraryUseCase(query)
            updateState {
                it.copy(
                    isSearching = false,
                    hasSearched = true,
                    artists = result.artists,
                    albums = result.albums,
                    tracks = result.songs,
                    artistCoverArtStatuses = emptyMap(),
                    albumCoverArtStatuses = emptyMap(),
                    trackCoverArtStatuses = emptyMap(),
                )
            }
        } catch (exception: Exception) {
            logger.w("Unable to search library" + ": " + exception.message)
            updateState {
                it.copy(
                    isSearching = false,
                    hasSearched = true,
                    artists = emptyList(),
                    albums = emptyList(),
                    tracks = emptyList(),
                    errorMessage = exception.message,
                )
            }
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

    private fun downloadArtistCoverArtIfNeeded(artistId: String) {
        val state = uiState.value
        val artist = state.artists.firstOrNull { it.id == artistId } ?: return
        val currentStatus = state.artistCoverArtStatuses[artistId]
        val jobKey = "artist:$artistId"

        if (artist.coverArtFilePath != null || currentStatus != null || coverArtJobs[jobKey]?.isActive == true) return

        val coverArtId = artist.coverArt ?: return
        coverArtJobs[jobKey] =
            getAlbumCoverArtUseCase(coverArtId = coverArtId, size = ARTIST_COVER_ART_SIZE)
                .onEach { status ->
                    updateState { currentState ->
                        currentState.copy(artistCoverArtStatuses = currentState.artistCoverArtStatuses + (artist.id to status))
                    }
                }.launchIn(viewModelScope).also { job ->
                    job.invokeOnCompletion { coverArtJobs.remove(jobKey) }
                }
    }

    private fun downloadAlbumCoverArtIfNeeded(albumId: String) {
        val state = uiState.value
        val album = state.albums.firstOrNull { it.id == albumId } ?: return
        val currentStatus = state.albumCoverArtStatuses[albumId]
        val jobKey = "album:$albumId"

        if (album.coverArtFilePath != null || currentStatus != null || coverArtJobs[jobKey]?.isActive == true) return

        val coverArtId = album.coverArt ?: album.id
        coverArtJobs[jobKey] =
            getAlbumCoverArtUseCase(
                coverArtId = coverArtId,
                size = ALBUM_COVER_ART_SIZE,
                albumId = album.id,
            ).onEach { status ->
                updateState { currentState ->
                    currentState.copy(albumCoverArtStatuses = currentState.albumCoverArtStatuses + (album.id to status))
                }
            }.launchIn(viewModelScope).also { job ->
                job.invokeOnCompletion { coverArtJobs.remove(jobKey) }
            }
    }

    private fun downloadTrackCoverArtIfNeeded(trackId: String) {
        val state = uiState.value
        val track = state.tracks.firstOrNull { it.id == trackId } ?: return
        val currentStatus = state.trackCoverArtStatuses[trackId]
        val jobKey = "track:$trackId"

        if (track.coverArtFilePath != null || currentStatus != null || coverArtJobs[jobKey]?.isActive == true) return

        val coverArtId = track.coverArt ?: return
        coverArtJobs[jobKey] =
            getAlbumCoverArtUseCase(
                coverArtId = coverArtId,
                size = TRACK_COVER_ART_SIZE,
                albumId = track.albumId,
            ).onEach { status ->
                if (status is CoverArtLoadingStatus.Loaded) {
                    updateTrackCoverArt(track = track, coverArtFilePath = status.filePath)
                }
                updateState { currentState ->
                    currentState.copy(trackCoverArtStatuses = currentState.trackCoverArtStatuses + (track.id to status))
                }
            }.launchIn(viewModelScope).also { job ->
                job.invokeOnCompletion { coverArtJobs.remove(jobKey) }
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
        const val DEBOUNCE_MS = 300L
        const val ARTIST_COVER_ART_SIZE = 240
        const val ALBUM_COVER_ART_SIZE = 240
        const val TRACK_COVER_ART_SIZE = 160
    }
}
