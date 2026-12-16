package fr.cassettelabs.cassette.presentation.playlistList

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cassette.shared.presentation.generated.resources.Res
import cassette.shared.presentation.generated.resources.playlist_list_create_playlist
import cassette.shared.presentation.generated.resources.playlist_list_empty_description
import cassette.shared.presentation.generated.resources.playlist_list_empty_title
import cassette.shared.presentation.generated.resources.playlist_list_import_dismiss
import cassette.shared.presentation.generated.resources.playlist_list_import_error_message
import cassette.shared.presentation.generated.resources.playlist_list_import_error_title
import cassette.shared.presentation.generated.resources.playlist_list_import_invalid_file
import cassette.shared.presentation.generated.resources.playlist_list_import_playlist
import cassette.shared.presentation.generated.resources.playlist_list_import_read_error
import cassette.shared.presentation.generated.resources.playlist_list_import_success_message
import cassette.shared.presentation.generated.resources.playlist_list_import_success_title
import cassette.shared.presentation.generated.resources.playlist_list_import_unsupported
import cassette.shared.presentation.generated.resources.playlist_list_importing
import cassette.shared.presentation.generated.resources.playlist_list_loading_playlists
import cassette.shared.presentation.generated.resources.playlist_list_title
import fr.cassettelabs.cassette.domain.models.Playlist
import fr.cassettelabs.cassette.presentation.core.AppearingEffect
import fr.cassettelabs.cassette.presentation.core.CassetteTopAppBar
import fr.cassettelabs.cassette.presentation.core.LoadingMessage
import fr.cassettelabs.cassette.presentation.core.theme.CassetteTheme
import fr.cassettelabs.cassette.presentation.home.core.HomeMessage
import fr.cassettelabs.cassette.presentation.playlistList.core.PlaylistListItem
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PlaylistListScreen(
    contentPadding: PaddingValues = PaddingValues(),
    uiState: PlaylistListUiState,
    onEvent: (PlaylistListEvent) -> Unit,
) {
    AppearingEffect {
        onEvent(PlaylistListEvent.OnAppearing)
    }

    val launchM3uPicker =
        rememberM3uPlaylistFilePicker(
            onFilePicked = { fileName, content ->
                onEvent(PlaylistListEvent.OnM3uFileSelected(fileName = fileName, content = content))
            },
            onInvalidFile = { onEvent(PlaylistListEvent.OnImportInvalidFile) },
            onReadError = { onEvent(PlaylistListEvent.OnImportReadError) },
            onUnsupported = { onEvent(PlaylistListEvent.OnImportUnsupported) },
        )

    val pullToRefreshState = rememberPullToRefreshState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CassetteTopAppBar(
                title = Res.string.playlist_list_title,
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            state = pullToRefreshState,
            modifier = Modifier.padding(top = innerPadding.calculateTopPadding()),
            isRefreshing = uiState.isPullToRefreshIndicatorVisible && uiState.isRefreshing,
            onRefresh = { onEvent(PlaylistListEvent.OnRefresh) },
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
                        message = Res.string.playlist_list_loading_playlists,
                    )
                }
            } else {
                if (uiState.playlists.isEmpty()) {
                    HomeMessage(
                        title = stringResource(Res.string.playlist_list_empty_title),
                        description = stringResource(Res.string.playlist_list_empty_description),
                    )
                } else {
                    LazyVerticalGrid(
                        modifier = Modifier.fillMaxSize(),
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        contentPadding =
                            contentPadding.plus(
                                PaddingValues(
                                    top = 16.dp,
                                    bottom = innerPadding.calculateBottomPadding() + 16.dp,
                                ),
                            ),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        item(
                            span = { GridItemSpan(maxLineSpan) },
                        ) {
                            AnimatedVisibility(uiState.isRefreshing) {
                                LinearWavyProgressIndicator(
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }

                        items(
                            items = uiState.playlists,
                            key = { playlist -> playlist.id },
                        ) { playlist ->
                            LaunchedEffect(playlist.id) {
                                if (playlist.coverArtFilePath.isNullOrBlank()) {
                                    onEvent(PlaylistListEvent.OnPlaylistCoverArtAppeared(playlist.id))
                                }
                            }

                            PlaylistListItem(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                playlist = playlist,
                                coverArtStatus = uiState.playlistCoverArtStatuses[playlist.id],
                                onClick = { onEvent(PlaylistListEvent.OnPlaylistClicked(playlist.id)) },
                            )
                        }
                    }
                }

                Column(
                    modifier =
                        Modifier
                            .align(Alignment.BottomEnd)
                            .padding(contentPadding)
                            .padding(end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    SmallFloatingActionButton(
                        onClick = {
                            if (!uiState.isImporting) {
                                onEvent(PlaylistListEvent.OnImportPlaylistClicked)
                                launchM3uPicker()
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = stringResource(Res.string.playlist_list_import_playlist),
                        )
                    }

                    FloatingActionButton(
                        onClick = { onEvent(PlaylistListEvent.OnCreatePlaylistClicked) },
                        shape = MaterialShapes.Cookie7Sided.toShape(),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(Res.string.playlist_list_create_playlist),
                        )
                    }
                }
            }

            if (uiState.isImporting) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = stringResource(Res.string.playlist_list_importing),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
            }
        }
    }

    val importSummary = uiState.importSummary
    if (importSummary != null) {
        AlertDialog(
            onDismissRequest = { onEvent(PlaylistListEvent.OnImportResultConsumed) },
            title = { Text(stringResource(Res.string.playlist_list_import_success_title)) },
            text = {
                Text(
                    stringResource(
                        Res.string.playlist_list_import_success_message,
                        importSummary.playlistName,
                        importSummary.matchedCount,
                        importSummary.totalCount,
                        importSummary.unmatchedCount,
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = { onEvent(PlaylistListEvent.OnImportResultConsumed) }) {
                    Text(stringResource(Res.string.playlist_list_import_dismiss))
                }
            },
        )
    }

    val importError = uiState.importError
    if (importError != null) {
        val errorMessage =
            when (importError) {
                PlaylistImportError.Generic -> stringResource(Res.string.playlist_list_import_error_message)
                PlaylistImportError.InvalidFile -> stringResource(Res.string.playlist_list_import_invalid_file)
                PlaylistImportError.ReadFailed -> stringResource(Res.string.playlist_list_import_read_error)
                PlaylistImportError.Unsupported -> stringResource(Res.string.playlist_list_import_unsupported)
            }
        AlertDialog(
            onDismissRequest = { onEvent(PlaylistListEvent.OnImportResultConsumed) },
            title = { Text(stringResource(Res.string.playlist_list_import_error_title)) },
            text = { Text(errorMessage) },
            confirmButton = {
                TextButton(onClick = { onEvent(PlaylistListEvent.OnImportResultConsumed) }) {
                    Text(stringResource(Res.string.playlist_list_import_dismiss))
                }
            },
        )
    }
}

@Composable
@Preview
private fun PlaylistListScreenPreview() {
    CassetteTheme {
        PlaylistListScreen(
            uiState =
                PlaylistListUiState(
                    isLoading = false,
                    playlists =
                        listOf(
                            Playlist(
                                id = "1",
                                name = "Workout Mix",
                                trackCount = 42,
                                coverArt = null,
                                coverArtFilePath = null,
                                created = null,
                                seedColor = null,
                            ),
                            Playlist(
                                id = "2",
                                name = "Chill Vibes",
                                trackCount = 18,
                                coverArt = null,
                                coverArtFilePath = null,
                                created = null,
                                seedColor = null,
                            ),
                        ),
                ),
            onEvent = {},
        )
    }
}
