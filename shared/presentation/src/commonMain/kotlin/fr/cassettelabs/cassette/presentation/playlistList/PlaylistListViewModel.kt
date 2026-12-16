package fr.cassettelabs.cassette.presentation.playlistList

import androidx.lifecycle.viewModelScope
import fr.cassettelabs.cassette.core.logger.Logger
import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.domain.usecases.GetPlaylistCoverArtUseCase
import fr.cassettelabs.cassette.domain.usecases.playlistCreate.ImportM3uPlaylistUseCase
import fr.cassettelabs.cassette.domain.usecases.playlistList.GetAllPlaylistsUseCase
import fr.cassettelabs.cassette.domain.usecases.playlistList.RefreshPlaylistsUseCase
import fr.cassettelabs.cassette.presentation.core.mvi.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

internal class PlaylistListViewModel(
    private val getAllPlaylistsUseCase: GetAllPlaylistsUseCase,
    private val refreshPlaylistsUseCase: RefreshPlaylistsUseCase,
    private val getPlaylistCoverArtUseCase: GetPlaylistCoverArtUseCase,
    private val importM3uPlaylistUseCase: ImportM3uPlaylistUseCase,
    logger: Logger,
) : BaseViewModel<PlaylistListUiState, PlaylistListEvent>(
        viewModelName = "PlaylistListViewModel",
        logger = logger,
        initialState = PlaylistListUiState(),
    ) {
    private var observingPlaylistsJob: Job? = null
    private var refreshingPlaylistsJob: Job? = null
    private var importingPlaylistJob: Job? = null
    private val coverArtJobs = mutableMapOf<String, Job>()

    override fun handleEvent(event: PlaylistListEvent) {
        when (event) {
            PlaylistListEvent.OnAppearing -> {
                observingPlaylistsJob?.cancel()
                observingPlaylistsJob =
                    viewModelScope.launch {
                        getAllPlaylistsUseCase()
                            .onStart { updateState { it.copy(isLoading = true) } }
                            .collect { playlists ->
                                updateState { it.copy(isLoading = false, playlists = playlists) }
                            }
                    }

                if (refreshingPlaylistsJob?.isActive?.not() ?: true) {
                    refreshingPlaylistsJob =
                        viewModelScope.launch {
                            updateState { it.copy(isRefreshing = true) }
                            refreshPlaylists()
                        }
                    refreshingPlaylistsJob?.invokeOnCompletion {
                        updateState { it.copy(isRefreshing = false) }
                    }
                }
            }
            PlaylistListEvent.OnCreatePlaylistClicked -> Unit
            PlaylistListEvent.OnImportPlaylistClicked -> Unit
            is PlaylistListEvent.OnM3uFileSelected -> importM3uPlaylist(event.fileName, event.content)
            PlaylistListEvent.OnImportInvalidFile -> {
                updateState {
                    it.copy(
                        isImporting = false,
                        importSummary = null,
                        importError = PlaylistImportError.InvalidFile,
                    )
                }
            }
            PlaylistListEvent.OnImportReadError -> {
                updateState {
                    it.copy(
                        isImporting = false,
                        importSummary = null,
                        importError = PlaylistImportError.ReadFailed,
                    )
                }
            }
            PlaylistListEvent.OnImportUnsupported -> {
                updateState {
                    it.copy(
                        isImporting = false,
                        importSummary = null,
                        importError = PlaylistImportError.Unsupported,
                    )
                }
            }
            PlaylistListEvent.OnImportResultConsumed -> {
                updateState { it.copy(importSummary = null, importError = null) }
            }
            is PlaylistListEvent.OnPlaylistClicked -> Unit
            is PlaylistListEvent.OnPlaylistCoverArtAppeared -> downloadPlaylistCoverArtIfNeeded(event.playlistId)
            PlaylistListEvent.OnRefresh -> {
                if (refreshingPlaylistsJob?.isActive == true) {
                    logger.w("refreshingPlaylistsJob is active, can't refresh playlists")
                    return
                }

                refreshingPlaylistsJob =
                    viewModelScope.launch {
                        updateState { it.copy(isRefreshing = true, isPullToRefreshIndicatorVisible = true) }
                        refreshPlaylists()
                    }
                refreshingPlaylistsJob?.invokeOnCompletion {
                    updateState { it.copy(isRefreshing = false, isPullToRefreshIndicatorVisible = false) }
                }
            }
        }
    }

    private fun importM3uPlaylist(
        fileName: String,
        content: String,
    ) {
        if (importingPlaylistJob?.isActive == true) return

        val playlistName = playlistNameFromFileName(fileName)
        importingPlaylistJob =
            viewModelScope.launch {
                updateState {
                    it.copy(
                        isImporting = true,
                        importSummary = null,
                        importError = null,
                    )
                }
                try {
                    val result = importM3uPlaylistUseCase(name = playlistName, m3uContent = content)
                    refreshPlaylists()
                    updateState {
                        it.copy(
                            isImporting = false,
                            importSummary =
                                PlaylistImportSummary(
                                    playlistId = result.playlist.id,
                                    playlistName = result.playlist.name,
                                    matchedCount = result.matchedCount,
                                    unmatchedCount = result.unmatchedCount,
                                    totalCount = result.totalCount,
                                ),
                            importError = null,
                        )
                    }
                } catch (exception: Exception) {
                    logger.w("Unable to import M3U playlist: ${exception.message}")
                    updateState {
                        it.copy(
                            isImporting = false,
                            importSummary = null,
                            importError = PlaylistImportError.Generic,
                        )
                    }
                }
            }
    }

    private suspend fun refreshPlaylists() {
        try {
            refreshPlaylistsUseCase()
        } catch (exception: Exception) {
            logger.w("Unable to refresh playlists" + ": " + exception.message)
        }
    }

    private fun downloadPlaylistCoverArtIfNeeded(playlistId: String) {
        val state = uiState.value
        val playlist = state.playlists.firstOrNull { it.id == playlistId } ?: return
        val currentStatus = state.playlistCoverArtStatuses[playlistId]

        if (playlist.coverArtFilePath != null || currentStatus != null || coverArtJobs[playlistId]?.isActive == true) return

        val coverArtId = playlist.coverArt ?: playlist.id
        coverArtJobs[playlistId] =
            getPlaylistCoverArtUseCase(
                coverArtId = coverArtId,
                size = COVER_ART_SIZE,
                playlistId = playlist.id,
            ).onEach { status ->
                if (status is CoverArtLoadingStatus.Error) {
                    logger.w("Unable to load cover art for playlist ${playlist.id}" + ": " + status.throwable.message)
                }
                updateState { currentState ->
                    currentState.copy(playlistCoverArtStatuses = currentState.playlistCoverArtStatuses + (playlist.id to status))
                }
            }.launchIn(viewModelScope).also { job ->
                job.invokeOnCompletion { coverArtJobs.remove(playlistId) }
            }
    }

    private companion object {
        const val COVER_ART_SIZE = 900

        fun playlistNameFromFileName(fileName: String): String {
            val baseName =
                fileName
                    .substringAfterLast('/')
                    .substringAfterLast('\\')
            return when {
                baseName.endsWith(".m3u8", ignoreCase = true) -> baseName.dropLast(5)
                baseName.endsWith(".m3u", ignoreCase = true) -> baseName.dropLast(4)
                else -> baseName
            }.ifBlank { "Imported playlist" }
        }
    }
}
