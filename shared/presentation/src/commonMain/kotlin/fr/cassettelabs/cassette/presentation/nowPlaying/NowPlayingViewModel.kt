package fr.cassettelabs.cassette.presentation.nowPlaying

import androidx.lifecycle.viewModelScope
import fr.cassettelabs.cassette.core.logger.Logger
import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.domain.models.LyricsLoadingStatus
import fr.cassettelabs.cassette.domain.models.RepeatMode
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.domain.models.DjSessionState
import fr.cassettelabs.cassette.domain.usecases.GetAlbumCoverArtUseCase
import fr.cassettelabs.cassette.domain.usecases.GetCurrentTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.GetTrackLyricsUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.GetDjSessionStateUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.GetDjSettingsUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.StartDjSessionUseCase
import fr.cassettelabs.cassette.domain.usecases.dj.StopDjSessionUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.GetPlaybackStateUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.PausePlaybackUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.PlayCurrentTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.SeekPlaybackUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.SetPlaybackRepeatModeUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.SetPlaybackShuffleEnabledUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.SkipToNextTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.playback.SkipToPreviousTrackUseCase
import fr.cassettelabs.cassette.domain.usecases.starred.SetTrackStarredUseCase
import fr.cassettelabs.cassette.presentation.core.mvi.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

internal class NowPlayingViewModel(
    private val getAlbumCoverArtUseCase: GetAlbumCoverArtUseCase,
    private val getTrackLyricsUseCase: GetTrackLyricsUseCase,
    private val pausePlaybackUseCase: PausePlaybackUseCase,
    private val playCurrentTrackUseCase: PlayCurrentTrackUseCase,
    private val seekPlaybackUseCase: SeekPlaybackUseCase,
    private val setPlaybackRepeatModeUseCase: SetPlaybackRepeatModeUseCase,
    private val setPlaybackShuffleEnabledUseCase: SetPlaybackShuffleEnabledUseCase,
    private val skipToNextTrackUseCase: SkipToNextTrackUseCase,
    private val skipToPreviousTrackUseCase: SkipToPreviousTrackUseCase,
    private val setTrackStarredUseCase: SetTrackStarredUseCase,
    private val getDjSettingsUseCase: GetDjSettingsUseCase,
    private val getDjSessionStateUseCase: GetDjSessionStateUseCase,
    private val startDjSessionUseCase: StartDjSessionUseCase,
    private val stopDjSessionUseCase: StopDjSessionUseCase,
    private val getCurrentTrackUseCase: GetCurrentTrackUseCase,
    getPlaybackStateUseCase: GetPlaybackStateUseCase,
    logger: Logger,
) : BaseViewModel<NowPlayingUiState, NowPlayingEvent>(
        viewModelName = "NowPlayingViewModel",
        logger = logger,
        initialState = NowPlayingUiState(),
    ) {
    private var lyricsJob: Job? = null

    init {
        getCurrentTrackUseCase()
            .onEach { currentTrack ->
                if (currentTrack != null) {
                    updateCurrentTrack(currentTrack)
                } else {
                    lyricsJob?.cancel()
                    updateState {
                        NowPlayingUiState(
                            isLlmConfigured = it.isLlmConfigured,
                            isDjActive = it.isDjActive,
                            djStatusMessage = it.djStatusMessage,
                        )
                    }
                }
            }.launchIn(viewModelScope)

        getPlaybackStateUseCase()
            .onEach { playbackState ->
                updateState {
                    it.copy(
                        isPlaying = playbackState.isPlaying,
                        currentPositionSeconds = playbackState.positionMs.toSeconds(),
                        durationSeconds =
                            playbackState.durationMs
                                .toSeconds()
                                .takeIf { duration -> duration > 0 } ?: it.durationSeconds,
                        isShuffleEnabled = playbackState.isShuffleEnabled,
                        repeatMode = playbackState.repeatMode,
                    )
                }
            }.launchIn(viewModelScope)

        getDjSettingsUseCase()
            .onEach { settings ->
                updateState { it.copy(isLlmConfigured = settings.isLlmConfigured) }
            }.launchIn(viewModelScope)

        getDjSessionStateUseCase()
            .onEach { state ->
                val active =
                    state is DjSessionState.Active ||
                        state is DjSessionState.Refilling ||
                        state is DjSessionState.Starting
                val message =
                    when (state) {
                        is DjSessionState.Error -> state.message
                        is DjSessionState.Active -> state.statusMessage
                        else -> null
                    }
                updateState { it.copy(isDjActive = active, djStatusMessage = message) }
            }.launchIn(viewModelScope)
    }

    override fun handleEvent(event: NowPlayingEvent) {
        when (event) {
            NowPlayingEvent.OnBackClicked -> Unit
            NowPlayingEvent.OnNextClicked -> viewModelScope.launch { skipToNextTrackUseCase() }
            NowPlayingEvent.OnPlayPauseClicked -> {
                if (uiState.value.isPlaying) {
                    pausePlaybackUseCase()
                } else {
                    playCurrentTrackUseCase()
                }
            }
            NowPlayingEvent.OnPreviousClicked -> viewModelScope.launch { skipToPreviousTrackUseCase() }
            NowPlayingEvent.OnShuffleClicked -> {
                val isEnabled = !uiState.value.isShuffleEnabled
                viewModelScope.launch { setPlaybackShuffleEnabledUseCase(isEnabled) }
            }
            NowPlayingEvent.OnRepeatClicked -> {
                val repeatMode = uiState.value.repeatMode.next()
                viewModelScope.launch { setPlaybackRepeatModeUseCase(repeatMode) }
            }
            NowPlayingEvent.OnStarredClicked -> setCurrentTrackStarred()
            NowPlayingEvent.OnQueueClicked -> Unit
            NowPlayingEvent.OnLyricsClicked -> toggleLyrics()
            is NowPlayingEvent.OnArtistClicked -> Unit
            is NowPlayingEvent.OnSeekChanged -> {
                val positionSeconds = (uiState.value.durationSeconds * event.progress).toInt()
                seekPlaybackUseCase(positionSeconds * MILLIS_PER_SECOND)
                updateState {
                    it.copy(currentPositionSeconds = positionSeconds)
                }
            }
            NowPlayingEvent.OnDjToggleClicked -> toggleDj()
            NowPlayingEvent.OnDjConfigureClicked -> Unit
        }
    }

    private fun toggleDj() {
        viewModelScope.launch {
            if (uiState.value.isDjActive) {
                stopDjSessionUseCase()
            } else {
                val seed = getCurrentTrackUseCase().first() ?: return@launch
                startDjSessionUseCase(seedTrack = seed, vibePrompt = null)
            }
        }
    }

    private fun toggleLyrics() {
        val showLyrics = !uiState.value.isLyricsVisible
        val needsLoad = showLyrics && uiState.value.lyricsStatus == null
        updateState { it.copy(isLyricsVisible = showLyrics) }
        if (needsLoad) {
            loadLyricsForCurrentTrack()
        }
    }

    private fun updateCurrentTrack(currentTrack: Track) {
        val trackChanged = uiState.value.trackId != currentTrack.id
        updateState {
            it.copy(
                trackId = currentTrack.id,
                title = currentTrack.title,
                artist = currentTrack.artist,
                artistId = currentTrack.artistId,
                album = currentTrack.albumName,
                durationSeconds = currentTrack.durationSeconds ?: 0,
                coverArtStatus = currentTrack.coverArtFilePath?.let { filePath -> CoverArtLoadingStatus.Loaded(filePath) },
                isStarred = if (it.trackId == currentTrack.id) it.isStarred else currentTrack.starredAt != null,
                isLyricsVisible = if (trackChanged) false else it.isLyricsVisible,
                lyricsStatus = if (trackChanged) null else it.lyricsStatus,
            )
        }

        if (currentTrack.coverArtFilePath != null) return

        val coverArtId = currentTrack.coverArt ?: return
        val trackId = currentTrack.id
        getAlbumCoverArtUseCase(coverArtId = coverArtId, size = COVER_ART_SIZE, albumId = currentTrack.albumId)
            .onEach { status ->
                updateState { state ->
                    if (state.trackId == trackId) {
                        state.copy(coverArtStatus = status)
                    } else {
                        state
                    }
                }
                if (status is CoverArtLoadingStatus.Error) {
                    logger.w("Unable to load cover art $coverArtId" + ": " + status.throwable.message)
                }
            }
            .launchIn(viewModelScope)
    }

    private fun loadLyricsForCurrentTrack() {
        val trackId = uiState.value.trackId.takeIf { it.isNotBlank() } ?: return
        val title = uiState.value.title
        val artist = uiState.value.artist
        lyricsJob?.cancel()
        updateState { it.copy(lyricsStatus = LyricsLoadingStatus.Loading) }
        lyricsJob =
            viewModelScope.launch {
                runCatching {
                    getTrackLyricsUseCase(trackId = trackId, artist = artist, title = title)
                }.onSuccess { lyrics ->
                    updateState { state ->
                        if (state.trackId != trackId) {
                            state
                        } else {
                            state.copy(
                                lyricsStatus =
                                    if (lyrics == null) {
                                        LyricsLoadingStatus.Empty
                                    } else {
                                        LyricsLoadingStatus.Loaded(lyrics)
                                    },
                            )
                        }
                    }
                }.onFailure { error ->
                    updateState { state ->
                        if (state.trackId != trackId) {
                            state
                        } else {
                            state.copy(lyricsStatus = LyricsLoadingStatus.Error(error))
                        }
                    }
                    logger.w("Unable to load lyrics for $trackId: ${error.message}")
                }
            }
    }

    private fun setCurrentTrackStarred() {
        val trackId = uiState.value.trackId.takeIf { it.isNotBlank() } ?: return
        val isStarred = !uiState.value.isStarred
        updateState { it.copy(isStarred = isStarred) }
        viewModelScope.launch {
            runCatching {
                setTrackStarredUseCase(trackId = trackId, isStarred = isStarred)
            }.onFailure { exception ->
                updateState { state ->
                    if (state.trackId == trackId) state.copy(isStarred = !isStarred) else state
                }
                logger.w("Unable to update starred track $trackId" + ": " + exception.message)
            }
        }
    }

    private companion object {
        const val COVER_ART_SIZE = 900
        const val MILLIS_PER_SECOND = 1_000L
    }
}

private fun Long.toSeconds(): Int = (this / 1_000L).toInt()

private fun RepeatMode.next(): RepeatMode =
    when (this) {
        RepeatMode.Off -> RepeatMode.All
        RepeatMode.All -> RepeatMode.One
        RepeatMode.One -> RepeatMode.Off
    }
