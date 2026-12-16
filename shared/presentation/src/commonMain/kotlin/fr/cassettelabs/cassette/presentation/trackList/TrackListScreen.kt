package fr.cassettelabs.cassette.presentation.trackList

import cassette.shared.presentation.generated.resources.Res
import cassette.shared.presentation.generated.resources.track_list_empty_description
import cassette.shared.presentation.generated.resources.track_list_empty_title
import cassette.shared.presentation.generated.resources.track_list_loading_tracks
import cassette.shared.presentation.generated.resources.track_list_title
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.presentation.core.AppearingEffect
import fr.cassettelabs.cassette.presentation.core.CassetteTopAppBar
import fr.cassettelabs.cassette.presentation.core.LoadingMessage
import fr.cassettelabs.cassette.presentation.core.theme.CassetteTheme
import fr.cassettelabs.cassette.presentation.home.core.HomeMessage
import fr.cassettelabs.cassette.presentation.playlistDetail.core.PlaylistDetailTrackItem
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TrackListScreen(
    contentPadding: PaddingValues = PaddingValues(),
    uiState: TrackListUiState,
    onEvent: (TrackListEvent) -> Unit,
) {
    AppearingEffect {
        onEvent(TrackListEvent.OnAppearing)
    }

    val pullToRefreshState = rememberPullToRefreshState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CassetteTopAppBar(
                title = Res.string.track_list_title,
                onBackClicked = { onEvent(TrackListEvent.OnBackClicked) },
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            state = pullToRefreshState,
            modifier = Modifier.padding(top = innerPadding.calculateTopPadding()),
            isRefreshing = uiState.isPullToRefreshIndicatorVisible && uiState.isRefreshing,
            onRefresh = { onEvent(TrackListEvent.OnRefresh) },
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    modifier = Modifier.align(Alignment.TopCenter),
                    isRefreshing = uiState.isPullToRefreshIndicatorVisible && uiState.isRefreshing,
                    state = pullToRefreshState,
                )
            },
        ) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingMessage(
                        message = Res.string.track_list_loading_tracks,
                    )
                }
            } else if (uiState.tracks.isEmpty()) {
                HomeMessage(
                    title = stringResource(Res.string.track_list_empty_title),
                    description = stringResource(Res.string.track_list_empty_description),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding =
                        contentPadding.plus(
                            PaddingValues(
                                top = 16.dp,
                                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                                start = 12.dp,
                                end = 12.dp,
                            ),
                        ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        AnimatedVisibility(uiState.isRefreshing) {
                            LinearWavyProgressIndicator(
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }

                    items(
                        items = uiState.tracks,
                        key = { track -> track.id },
                    ) { track ->
                        LaunchedEffect(track.id) {
                            if (track.coverArtFilePath.isNullOrBlank()) {
                                onEvent(TrackListEvent.OnTrackCoverArtAppeared(track.id))
                            }
                        }

                        PlaylistDetailTrackItem(
                            track = track,
                            coverArtStatus = uiState.trackCoverArtStatuses[track.id],
                            onClick = { onEvent(TrackListEvent.OnTrackClicked(track.id)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
@PreviewLightDark
private fun TrackListScreenPreview() {
    CassetteTheme {
        TrackListScreen(
            uiState =
                TrackListUiState(
                    isLoading = false,
                    tracks =
                        listOf(
                            Track(
                                id = "1",
                                title = "One More Time",
                                artist = "Daft Punk",
                                trackNumber = 1,
                                durationSeconds = 320,
                            ),
                            Track(
                                id = "2",
                                title = "Digital Love",
                                artist = "Daft Punk",
                                trackNumber = 2,
                                durationSeconds = 301,
                            ),
                        ),
                ),
            onEvent = {},
        )
    }
}

@Composable
@PreviewLightDark
private fun TrackListScreenLoadingPreview() {
    CassetteTheme {
        TrackListScreen(
            uiState = TrackListUiState(isLoading = true),
            onEvent = {},
        )
    }
}
