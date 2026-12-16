package fr.cassettelabs.cassette.presentation.stats

import androidx.lifecycle.viewModelScope
import fr.cassettelabs.cassette.core.logger.Logger
import fr.cassettelabs.cassette.domain.models.LastFmPeriod
import fr.cassettelabs.cassette.domain.usecases.lastfm.GetLastFmConfigurationUseCase
import fr.cassettelabs.cassette.domain.usecases.lastfm.GetLastFmStatsUseCase
import fr.cassettelabs.cassette.domain.usecases.lastfm.GetLastFmWrappedUseCase
import fr.cassettelabs.cassette.presentation.core.mvi.BaseViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

internal class StatsViewModel(
    private val getLastFmConfigurationUseCase: GetLastFmConfigurationUseCase,
    private val getLastFmStatsUseCase: GetLastFmStatsUseCase,
    private val getLastFmWrappedUseCase: GetLastFmWrappedUseCase,
    logger: Logger,
) : BaseViewModel<StatsUiState, StatsEvent>(
        viewModelName = "StatsViewModel",
        logger = logger,
        initialState = StatsUiState(),
    ) {
    init {
        getLastFmConfigurationUseCase()
            .onEach { configured ->
                val wasConfigured = uiState.value.isConfigured
                updateState { it.copy(isConfigured = configured) }
                if (configured && !wasConfigured) {
                    loadAll(isRefresh = false)
                }
                if (!configured) {
                    updateState {
                        it.copy(
                            user = null,
                            topArtists = emptyList(),
                            topTracks = emptyList(),
                            topAlbums = emptyList(),
                            recentTracks = emptyList(),
                            wrappedArtists = emptyList(),
                            wrappedTracks = emptyList(),
                            wrappedAlbums = emptyList(),
                            errorMessage = null,
                            isLoading = false,
                            isRefreshing = false,
                        )
                    }
                }
            }.launchIn(viewModelScope)
    }

    override fun handleEvent(event: StatsEvent) {
        when (event) {
            StatsEvent.OnAppearing -> {
                if (uiState.value.isConfigured && uiState.value.user == null && !uiState.value.isLoading) {
                    loadAll(isRefresh = false)
                }
            }
            StatsEvent.OnBackClicked -> Unit
            StatsEvent.OnConfigureClicked -> Unit
            StatsEvent.OnRefresh -> loadAll(isRefresh = true)
            is StatsEvent.OnPeriodSelected -> {
                if (event.period == uiState.value.selectedPeriod) return
                updateState { it.copy(selectedPeriod = event.period) }
                loadStats(isRefresh = false)
            }
        }
    }

    private fun loadAll(isRefresh: Boolean) {
        if (!uiState.value.isConfigured) return
        viewModelScope.launch {
            updateState {
                it.copy(
                    isLoading = !isRefresh && it.user == null,
                    isRefreshing = isRefresh,
                    errorMessage = null,
                )
            }
            val period = uiState.value.selectedPeriod
            val statsResult = getLastFmStatsUseCase(period)
            val wrappedResult = getLastFmWrappedUseCase()
            val stats = statsResult.getOrNull()
            val wrapped = wrappedResult.getOrNull()
            val error =
                statsResult.exceptionOrNull()?.message
                    ?: wrappedResult.exceptionOrNull()?.message
            updateState {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    user = stats?.user ?: wrapped?.user,
                    topArtists = stats?.topArtists.orEmpty(),
                    topTracks = stats?.topTracks.orEmpty(),
                    topAlbums = stats?.topAlbums.orEmpty(),
                    recentTracks = stats?.recentTracks.orEmpty(),
                    wrappedArtists = wrapped?.topArtists.orEmpty(),
                    wrappedTracks = wrapped?.topTracks.orEmpty(),
                    wrappedAlbums = wrapped?.topAlbums.orEmpty(),
                    errorMessage = if (stats == null && wrapped == null) error else null,
                )
            }
        }
    }

    private fun loadStats(isRefresh: Boolean) {
        if (!uiState.value.isConfigured) return
        viewModelScope.launch {
            updateState {
                it.copy(
                    isLoading = !isRefresh && it.user == null,
                    isRefreshing = isRefresh,
                    errorMessage = null,
                )
            }
            val result = getLastFmStatsUseCase(uiState.value.selectedPeriod)
            updateState {
                val stats = result.getOrNull()
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    user = stats?.user ?: it.user,
                    topArtists = stats?.topArtists.orEmpty(),
                    topTracks = stats?.topTracks.orEmpty(),
                    topAlbums = stats?.topAlbums.orEmpty(),
                    recentTracks = stats?.recentTracks.orEmpty(),
                    errorMessage = result.exceptionOrNull()?.message,
                )
            }
        }
    }
}
