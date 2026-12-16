package fr.cassettelabs.cassette.presentation.artistList

import cassette.shared.presentation.generated.resources.Res
import cassette.shared.presentation.generated.resources.artist_list_empty_description
import cassette.shared.presentation.generated.resources.artist_list_empty_title
import cassette.shared.presentation.generated.resources.artist_list_loading_artists
import cassette.shared.presentation.generated.resources.artist_list_title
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
import fr.cassettelabs.cassette.domain.models.Artist
import fr.cassettelabs.cassette.presentation.artistList.core.ArtistListItem
import fr.cassettelabs.cassette.presentation.core.AppearingEffect
import fr.cassettelabs.cassette.presentation.core.CassetteTopAppBar
import fr.cassettelabs.cassette.presentation.core.LoadingMessage
import fr.cassettelabs.cassette.presentation.core.theme.CassetteTheme
import fr.cassettelabs.cassette.presentation.home.core.HomeMessage
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun ArtistListScreen(
    contentPadding: PaddingValues = PaddingValues(),
    uiState: ArtistListUiState,
    onEvent: (ArtistListEvent) -> Unit,
) {
    AppearingEffect {
        onEvent(ArtistListEvent.OnAppearing)
    }

    val pullToRefreshState = rememberPullToRefreshState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CassetteTopAppBar(
                title = Res.string.artist_list_title,
                onBackClicked = { onEvent(ArtistListEvent.OnBackClicked) },
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            state = pullToRefreshState,
            modifier = Modifier.padding(top = innerPadding.calculateTopPadding()),
            isRefreshing = uiState.isPullToRefreshIndicatorVisible && uiState.isRefreshing,
            onRefresh = { onEvent(ArtistListEvent.OnRefresh) },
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
                        message = Res.string.artist_list_loading_artists,
                    )
                }
            } else if (uiState.artists.isEmpty()) {
                HomeMessage(
                    title = stringResource(Res.string.artist_list_empty_title),
                    description = stringResource(Res.string.artist_list_empty_description),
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
                        items = uiState.artists,
                        key = { artist -> artist.id },
                    ) { artist ->
                        LaunchedEffect(artist.id) {
                            if (artist.coverArtFilePath.isNullOrBlank()) {
                                onEvent(ArtistListEvent.OnArtistCoverArtAppeared(artist.id))
                            }
                        }

                        val coverArtStatus = uiState.artistCoverArtStatuses[artist.id]
                        ArtistListItem(
                            artist = artist,
                            coverArtStatus = coverArtStatus,
                            onClick = { onEvent(ArtistListEvent.OnArtistClicked(artist.id)) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
@PreviewLightDark
private fun ArtistListScreenPreview() {
    CassetteTheme {
        ArtistListScreen(
            uiState =
                ArtistListUiState(
                    isLoading = false,
                    artists =
                        listOf(
                            Artist(id = "1", name = "Daft Punk", albumCount = 4),
                            Artist(id = "2", name = "Radiohead", albumCount = 9),
                        ),
                ),
            onEvent = {},
        )
    }
}

@Composable
@PreviewLightDark
private fun ArtistListScreenLoadingPreview() {
    CassetteTheme {
        ArtistListScreen(
            uiState = ArtistListUiState(isLoading = true),
            onEvent = {},
        )
    }
}
