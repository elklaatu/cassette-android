package fr.cassettelabs.cassette.presentation.stats

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import cassette.shared.presentation.generated.resources.Res
import cassette.shared.presentation.generated.resources.stats_configure
import cassette.shared.presentation.generated.resources.stats_empty_description
import cassette.shared.presentation.generated.resources.stats_empty_title
import cassette.shared.presentation.generated.resources.stats_period_12month
import cassette.shared.presentation.generated.resources.stats_period_1month
import cassette.shared.presentation.generated.resources.stats_period_3month
import cassette.shared.presentation.generated.resources.stats_period_7day
import cassette.shared.presentation.generated.resources.stats_period_overall
import cassette.shared.presentation.generated.resources.stats_plays
import cassette.shared.presentation.generated.resources.stats_recent_title
import cassette.shared.presentation.generated.resources.stats_scrobbles
import cassette.shared.presentation.generated.resources.stats_title
import cassette.shared.presentation.generated.resources.stats_top_albums
import cassette.shared.presentation.generated.resources.stats_top_artists
import cassette.shared.presentation.generated.resources.stats_top_tracks
import cassette.shared.presentation.generated.resources.stats_wrapped_subtitle
import cassette.shared.presentation.generated.resources.stats_wrapped_title
import fr.cassettelabs.cassette.domain.models.LastFmChartAlbum
import fr.cassettelabs.cassette.domain.models.LastFmChartArtist
import fr.cassettelabs.cassette.domain.models.LastFmChartTrack
import fr.cassettelabs.cassette.domain.models.LastFmPeriod
import fr.cassettelabs.cassette.domain.models.LastFmRecentTrack
import fr.cassettelabs.cassette.domain.models.LastFmUserInfo
import fr.cassettelabs.cassette.presentation.core.CassetteTopAppBar
import fr.cassettelabs.cassette.presentation.core.theme.CassetteTheme
import fr.cassettelabs.cassette.presentation.stats.core.StatsRankedRow
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun StatsScreen(
    contentPadding: PaddingValues = PaddingValues(),
    uiState: StatsUiState,
    onEvent: (StatsEvent) -> Unit,
) {
    LaunchedEffect(Unit) {
        onEvent(StatsEvent.OnAppearing)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CassetteTopAppBar(
                title = Res.string.stats_title,
                onBackClicked = { onEvent(StatsEvent.OnBackClicked) },
            )
        },
    ) { innerPadding ->
        when {
            uiState.showEmptyCredentials -> {
                EmptyCredentials(
                    contentPadding = contentPadding.plus(innerPadding),
                    onConfigure = { onEvent(StatsEvent.OnConfigureClicked) },
                )
            }
            uiState.isLoading -> {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(contentPadding.plus(innerPadding)),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            else -> {
                val pullToRefreshState = rememberPullToRefreshState()
                PullToRefreshBox(
                    state = pullToRefreshState,
                    isRefreshing = uiState.isRefreshing,
                    onRefresh = { onEvent(StatsEvent.OnRefresh) },
                    modifier = Modifier.fillMaxSize(),
                    indicator = {
                        PullToRefreshDefaults.LoadingIndicator(
                            modifier = Modifier.align(Alignment.TopCenter),
                            isRefreshing = uiState.isRefreshing,
                            state = pullToRefreshState,
                        )
                    },
                ) {
                    LazyColumn(
                        contentPadding =
                            contentPadding
                                .plus(innerPadding)
                                .plus(PaddingValues(vertical = 16.dp, horizontal = 16.dp)),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        uiState.errorMessage?.let { message ->
                            item {
                                Text(
                                    text = message,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }

                        uiState.user?.let { user ->
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = user.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onBackground,
                                    )
                                    Text(
                                        text = stringResource(Res.string.stats_scrobbles, user.playCount),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        item {
                            PeriodChips(
                                selected = uiState.selectedPeriod,
                                onSelected = { onEvent(StatsEvent.OnPeriodSelected(it)) },
                            )
                        }

                        item {
                            SectionTitle(stringResource(Res.string.stats_top_artists))
                        }
                        items(uiState.topArtists, key = { "artist-${it.rank}-${it.name}" }) { artist ->
                            StatsRankedRow(
                                rank = artist.rank,
                                title = artist.name,
                                subtitle = null,
                                meta = stringResource(Res.string.stats_plays, artist.playCount),
                            )
                        }

                        item {
                            SectionTitle(stringResource(Res.string.stats_top_tracks))
                        }
                        items(uiState.topTracks, key = { "track-${it.rank}-${it.name}-${it.artist}" }) { track ->
                            StatsRankedRow(
                                rank = track.rank,
                                title = track.name,
                                subtitle = track.artist,
                                meta = stringResource(Res.string.stats_plays, track.playCount),
                            )
                        }

                        item {
                            SectionTitle(stringResource(Res.string.stats_top_albums))
                        }
                        items(uiState.topAlbums, key = { "album-${it.rank}-${it.name}-${it.artist}" }) { album ->
                            StatsRankedRow(
                                rank = album.rank,
                                title = album.name,
                                subtitle = album.artist,
                                meta = stringResource(Res.string.stats_plays, album.playCount),
                            )
                        }

                        item {
                            SectionTitle(stringResource(Res.string.stats_recent_title))
                        }
                        itemsIndexed(
                            uiState.recentTracks,
                            key = { index, track ->
                                "recent-$index-${track.name}-${track.artist}-${track.listenedAtUnix}-${track.isNowPlaying}"
                            },
                        ) { index, track ->
                            StatsRankedRow(
                                rank = index + 1,
                                title = track.name,
                                subtitle = listOfNotNull(track.artist, track.album).joinToString(" · "),
                                meta = if (track.isNowPlaying) "♪" else "",
                            )
                        }

                        if (uiState.wrappedArtists.isNotEmpty() ||
                            uiState.wrappedTracks.isNotEmpty() ||
                            uiState.wrappedAlbums.isNotEmpty()
                        ) {
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    SectionTitle(stringResource(Res.string.stats_wrapped_title))
                                    Text(
                                        text = stringResource(Res.string.stats_wrapped_subtitle),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            items(uiState.wrappedArtists, key = { "wrapped-artist-${it.rank}-${it.name}" }) { artist ->
                                StatsRankedRow(
                                    rank = artist.rank,
                                    title = artist.name,
                                    subtitle = null,
                                    meta = stringResource(Res.string.stats_plays, artist.playCount),
                                )
                            }
                            items(uiState.wrappedTracks, key = { "wrapped-track-${it.rank}-${it.name}" }) { track ->
                                StatsRankedRow(
                                    rank = track.rank,
                                    title = track.name,
                                    subtitle = track.artist,
                                    meta = stringResource(Res.string.stats_plays, track.playCount),
                                )
                            }
                            items(uiState.wrappedAlbums, key = { "wrapped-album-${it.rank}-${it.name}" }) { album ->
                                StatsRankedRow(
                                    rank = album.rank,
                                    title = album.name,
                                    subtitle = album.artist,
                                    meta = stringResource(Res.string.stats_plays, album.playCount),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyCredentials(
    contentPadding: PaddingValues,
    onConfigure: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.stats_empty_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(Res.string.stats_empty_description),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(onClick = onConfigure) {
            Text(stringResource(Res.string.stats_configure))
        }
    }
}

@Composable
private fun PeriodChips(
    selected: LastFmPeriod,
    onSelected: (LastFmPeriod) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PeriodChip(LastFmPeriod.SevenDay, Res.string.stats_period_7day, selected, onSelected)
        PeriodChip(LastFmPeriod.OneMonth, Res.string.stats_period_1month, selected, onSelected)
        PeriodChip(LastFmPeriod.ThreeMonth, Res.string.stats_period_3month, selected, onSelected)
        PeriodChip(LastFmPeriod.TwelveMonth, Res.string.stats_period_12month, selected, onSelected)
        PeriodChip(LastFmPeriod.Overall, Res.string.stats_period_overall, selected, onSelected)
    }
}

@Composable
private fun PeriodChip(
    period: LastFmPeriod,
    label: org.jetbrains.compose.resources.StringResource,
    selected: LastFmPeriod,
    onSelected: (LastFmPeriod) -> Unit,
) {
    FilterChip(
        selected = selected == period,
        onClick = { onSelected(period) },
        label = { Text(stringResource(label)) },
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 8.dp),
    )
}

@Composable
@PreviewLightDark
private fun StatsScreenPreview() {
    CassetteTheme {
        StatsScreen(
            uiState =
                StatsUiState(
                    isConfigured = true,
                    user = LastFmUserInfo(name = "cassette", playCount = 42_000),
                    topArtists =
                        listOf(
                            LastFmChartArtist(name = "Radiohead", playCount = 1200, rank = 1),
                            LastFmChartArtist(name = "Daft Punk", playCount = 980, rank = 2),
                        ),
                    topTracks =
                        listOf(
                            LastFmChartTrack(name = "Weird Fishes", artist = "Radiohead", playCount = 80, rank = 1),
                        ),
                    topAlbums =
                        listOf(
                            LastFmChartAlbum(name = "Discovery", artist = "Daft Punk", playCount = 200, rank = 1),
                        ),
                    recentTracks =
                        listOf(
                            LastFmRecentTrack(name = "One More Time", artist = "Daft Punk", isNowPlaying = true),
                        ),
                    wrappedArtists = listOf(LastFmChartArtist(name = "Radiohead", playCount = 5000, rank = 1)),
                ),
            onEvent = {},
        )
    }
}
