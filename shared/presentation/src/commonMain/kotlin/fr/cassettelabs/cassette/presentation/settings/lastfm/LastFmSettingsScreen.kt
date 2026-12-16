package fr.cassettelabs.cassette.presentation.settings.lastfm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.plus
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cassette.shared.presentation.generated.resources.Res
import cassette.shared.presentation.generated.resources.lastfm_settings_api_key_hint
import cassette.shared.presentation.generated.resources.lastfm_settings_api_key_label
import cassette.shared.presentation.generated.resources.lastfm_settings_connect
import cassette.shared.presentation.generated.resources.lastfm_settings_disconnect
import cassette.shared.presentation.generated.resources.lastfm_settings_helper
import cassette.shared.presentation.generated.resources.lastfm_settings_title
import cassette.shared.presentation.generated.resources.lastfm_settings_username_label
import fr.cassettelabs.cassette.presentation.core.CassetteTopAppBar
import fr.cassettelabs.cassette.presentation.core.theme.CassetteTheme
import fr.cassettelabs.cassette.presentation.settings.core.SettingsItemGroup
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun LastFmSettingsScreen(
    contentPadding: PaddingValues = PaddingValues(),
    uiState: LastFmSettingsUiState,
    onEvent: (LastFmSettingsEvent) -> Unit,
) {
    LaunchedEffect(Unit) {
        onEvent(LastFmSettingsEvent.OnAppearing)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CassetteTopAppBar(
                title = Res.string.lastfm_settings_title,
                onBackClicked = { onEvent(LastFmSettingsEvent.OnBackClicked) },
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
                Text(
                    text = stringResource(Res.string.lastfm_settings_helper),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            uiState.errorMessage?.let { message ->
                item {
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            uiState.statusMessage?.let { message ->
                item {
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            item {
                SettingsItemGroup {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = uiState.username,
                            onValueChange = { onEvent(LastFmSettingsEvent.OnUsernameChanged(it)) },
                            label = { Text(stringResource(Res.string.lastfm_settings_username_label)) },
                            singleLine = true,
                        )
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = uiState.apiKey,
                            onValueChange = { onEvent(LastFmSettingsEvent.OnApiKeyChanged(it)) },
                            label = { Text(stringResource(Res.string.lastfm_settings_api_key_label)) },
                            placeholder =
                                if (uiState.apiKeyConfigured) {
                                    { Text(stringResource(Res.string.lastfm_settings_api_key_hint)) }
                                } else {
                                    null
                                },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                        )
                    }
                }
            }

            item {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState.canConnect,
                    onClick = { onEvent(LastFmSettingsEvent.OnConnectClicked) },
                ) {
                    Text(stringResource(Res.string.lastfm_settings_connect))
                }
            }

            if (uiState.isConnected) {
                item {
                    OutlinedButton(
                        modifier = Modifier.fillMaxWidth(),
                        enabled = uiState.canDisconnect,
                        onClick = { onEvent(LastFmSettingsEvent.OnDisconnectClicked) },
                    ) {
                        Text(stringResource(Res.string.lastfm_settings_disconnect))
                    }
                }
            }
        }
    }
}

@Composable
@Preview
private fun LastFmSettingsScreenPreview() {
    CassetteTheme {
        LastFmSettingsScreen(
            uiState = LastFmSettingsUiState(username = "cassette", apiKeyConfigured = true, isConnected = true),
            onEvent = {},
        )
    }
}
