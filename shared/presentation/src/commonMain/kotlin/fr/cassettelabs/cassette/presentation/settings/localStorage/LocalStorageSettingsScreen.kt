package fr.cassettelabs.cassette.presentation.settings.localStorage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cassette.shared.presentation.generated.resources.Res
import cassette.shared.presentation.generated.resources.settings_local_storage_clear_cache_description
import cassette.shared.presentation.generated.resources.settings_local_storage_clear_cache_error
import cassette.shared.presentation.generated.resources.settings_local_storage_clear_cache_success
import cassette.shared.presentation.generated.resources.settings_local_storage_clear_cache_title
import cassette.shared.presentation.generated.resources.settings_local_storage_clearing
import cassette.shared.presentation.generated.resources.settings_local_storage_title
import fr.cassettelabs.cassette.presentation.core.CassetteTopAppBar
import fr.cassettelabs.cassette.presentation.core.theme.CassetteTheme
import fr.cassettelabs.cassette.presentation.settings.core.SettingsGenericItem
import fr.cassettelabs.cassette.presentation.settings.core.SettingsItemGroup
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LocalStorageSettingsScreen(
    contentPadding: PaddingValues = PaddingValues(),
    uiState: LocalStorageSettingsUiState,
    onEvent: (LocalStorageSettingsEvent) -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val successMessage = stringResource(Res.string.settings_local_storage_clear_cache_success)
    val errorMessage = stringResource(Res.string.settings_local_storage_clear_cache_error)

    LaunchedEffect(uiState.clearSucceeded, uiState.clearError) {
        when {
            uiState.clearSucceeded -> {
                snackbarHostState.showSnackbar(successMessage)
                onEvent(LocalStorageSettingsEvent.OnClearResultConsumed)
            }
            uiState.clearError -> {
                snackbarHostState.showSnackbar(errorMessage)
                onEvent(LocalStorageSettingsEvent.OnClearResultConsumed)
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CassetteTopAppBar(
                title = Res.string.settings_local_storage_title,
                onBackClicked = { onEvent(LocalStorageSettingsEvent.OnBackClicked) },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            contentPadding =
                contentPadding
                    .plus(PaddingValues(vertical = 20.dp, horizontal = 16.dp))
                    .plus(innerPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                SettingsItemGroup {
                    SettingsGenericItem(
                        title =
                            if (uiState.isClearing) {
                                stringResource(Res.string.settings_local_storage_clearing)
                            } else {
                                stringResource(Res.string.settings_local_storage_clear_cache_title)
                            },
                        description = stringResource(Res.string.settings_local_storage_clear_cache_description),
                        titleColor = MaterialTheme.colorScheme.error,
                        onClick = {
                            if (!uiState.isClearing) {
                                onEvent(LocalStorageSettingsEvent.OnClearLibraryCacheClicked)
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
@Preview
private fun LocalStorageSettingsScreenPreview() {
    CassetteTheme {
        LocalStorageSettingsScreen(
            uiState = LocalStorageSettingsUiState(),
            onEvent = {},
        )
    }
}
