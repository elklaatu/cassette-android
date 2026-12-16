package fr.cassettelabs.cassette.presentation.search

import cassette.shared.presentation.generated.resources.Res
import cassette.shared.presentation.generated.resources.search_albums_section
import cassette.shared.presentation.generated.resources.search_artists_section
import cassette.shared.presentation.generated.resources.search_empty_description
import cassette.shared.presentation.generated.resources.search_empty_title
import cassette.shared.presentation.generated.resources.search_error_description
import cassette.shared.presentation.generated.resources.search_error_title
import cassette.shared.presentation.generated.resources.search_hint
import cassette.shared.presentation.generated.resources.search_idle_description
import cassette.shared.presentation.generated.resources.search_idle_title
import cassette.shared.presentation.generated.resources.search_loading
import cassette.shared.presentation.generated.resources.search_songs_section
import cassette.shared.presentation.generated.resources.search_title
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import fr.cassettelabs.cassette.domain.models.Album
import fr.cassettelabs.cassette.domain.models.Artist
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.presentation.artistList.core.ArtistListItem
import fr.cassettelabs.cassette.presentation.core.AppearingEffect
import fr.cassettelabs.cassette.presentation.core.CassetteTopAppBar
import fr.cassettelabs.cassette.presentation.core.LoadingMessage
import fr.cassettelabs.cassette.presentation.core.theme.CassetteTheme
import fr.cassettelabs.cassette.presentation.home.core.AlbumRow
import fr.cassettelabs.cassette.presentation.home.core.HomeMessage
import fr.cassettelabs.cassette.presentation.playlistDetail.core.PlaylistDetailTrackItem
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SearchScreen(
    contentPadding: PaddingValues = PaddingValues(),
    uiState: SearchUiState,
    onEvent: (SearchEvent) -> Unit,
) {
    AppearingEffect {
        onEvent(SearchEvent.OnAppearing)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CassetteTopAppBar(
                title = Res.string.search_title,
                onBackClicked = { onEvent(SearchEvent.OnBackClicked) },
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()),
        ) {
            OutlinedTextField(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .padding(bottom = 12.dp),
                value = uiState.query,
                onValueChange = { onEvent(SearchEvent.OnQueryChanged(it)) },
                singleLine = true,
                placeholder = {
                    Text(text = stringResource(Res.string.search_hint))
                },
            )

            when {
                uiState.isSearching -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        LoadingMessage(message = Res.string.search_loading)
                    }
                }

                uiState.errorMessage != null -> {
                    HomeMessage(
                        title = stringResource(Res.string.search_error_title),
                        description = stringResource(Res.string.search_error_description),
                    )
                }

                uiState.query.isBlank() -> {
                    HomeMessage(
                        title = stringResource(Res.string.search_idle_title),
                        description = stringResource(Res.string.search_idle_description),
                    )
                }

                uiState.isEmptyResult -> {
                    HomeMessage(
                        title = stringResource(Res.string.search_empty_title),
                        description = stringResource(Res.string.search_empty_description),
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding =
                            contentPadding.plus(
                                PaddingValues(
                                    top = 8.dp,
                                    bottom = innerPadding.calculateBottomPadding() + 16.dp,
                                    start = 12.dp,
                                    end = 12.dp,
                                ),
                            ),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (uiState.artists.isNotEmpty()) {
                            item {
                                SearchSectionHeader(title = stringResource(Res.string.search_artists_section))
                            }
                            items(
                                items = uiState.artists,
                                key = { artist -> "artist-${artist.id}" },
                            ) { artist ->
                                LaunchedEffect(artist.id) {
                                    if (artist.coverArtFilePath.isNullOrBlank()) {
                                        onEvent(SearchEvent.OnArtistCoverArtAppeared(artist.id))
                                    }
                                }
                                ArtistListItem(
                                    artist = artist,
                                    coverArtStatus = uiState.artistCoverArtStatuses[artist.id],
                                    onClick = { onEvent(SearchEvent.OnArtistClicked(artist.id)) },
                                )
                            }
                        }

                        if (uiState.albums.isNotEmpty()) {
                            item {
                                SearchSectionHeader(title = stringResource(Res.string.search_albums_section))
                            }
                            items(
                                items = uiState.albums,
                                key = { album -> "album-${album.id}" },
                            ) { album ->
                                LaunchedEffect(album.id) {
                                    if (album.coverArtFilePath.isNullOrBlank()) {
                                        onEvent(SearchEvent.OnAlbumCoverArtAppeared(album.id))
                                    }
                                }
                                val coverArtStatus = uiState.albumCoverArtStatuses[album.id]
                                AlbumRow(
                                    album = album,
                                    coverArtStatus = coverArtStatus,
                                    onClick = { onEvent(SearchEvent.OnAlbumClicked(album.id)) },
                                )
                            }
                        }

                        if (uiState.tracks.isNotEmpty()) {
                            item {
                                SearchSectionHeader(title = stringResource(Res.string.search_songs_section))
                            }
                            items(
                                items = uiState.tracks,
                                key = { track -> "track-${track.id}" },
                            ) { track ->
                                LaunchedEffect(track.id) {
                                    if (track.coverArtFilePath.isNullOrBlank()) {
                                        onEvent(SearchEvent.OnTrackCoverArtAppeared(track.id))
                                    }
                                }
                                PlaylistDetailTrackItem(
                                    track = track,
                                    coverArtStatus = uiState.trackCoverArtStatuses[track.id],
                                    onClick = { onEvent(SearchEvent.OnTrackClicked(track.id)) },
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
private fun SearchSectionHeader(title: String) {
    Text(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 4.dp),
        text = title,
        color = MaterialTheme.colorScheme.onBackground,
        style = MaterialTheme.typography.titleMedium,
    )
}

@Composable
@PreviewLightDark
private fun SearchScreenPreview() {
    CassetteTheme {
        SearchScreen(
            uiState =
                SearchUiState(
                    query = "daft",
                    hasSearched = true,
                    artists = listOf(Artist(id = "1", name = "Daft Punk", albumCount = 4)),
                    albums =
                        listOf(
                            Album(
                                id = "1",
                                name = "Discovery",
                                artist = "Daft Punk",
                                coverArt = null,
                                coverArtFilePath = null,
                                created = null,
                                seedColor = null,
                            ),
                        ),
                    tracks =
                        listOf(
                            Track(
                                id = "1",
                                title = "One More Time",
                                artist = "Daft Punk",
                                trackNumber = 1,
                                durationSeconds = 320,
                            ),
                        ),
                ),
            onEvent = {},
        )
    }
}
