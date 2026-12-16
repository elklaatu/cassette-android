package fr.cassettelabs.cassette.presentation.settings.dj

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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cassette.shared.presentation.generated.resources.Res
import cassette.shared.presentation.generated.resources.dj_settings_lastfm_api_key_label
import cassette.shared.presentation.generated.resources.dj_settings_lastfm_enabled_label
import cassette.shared.presentation.generated.resources.dj_settings_lastfm_section_title
import cassette.shared.presentation.generated.resources.dj_settings_lastfm_username_label
import cassette.shared.presentation.generated.resources.dj_settings_llm_api_key_hint
import cassette.shared.presentation.generated.resources.dj_settings_llm_api_key_label
import cassette.shared.presentation.generated.resources.dj_settings_llm_base_url_label
import cassette.shared.presentation.generated.resources.dj_settings_llm_model_label
import cassette.shared.presentation.generated.resources.dj_settings_llm_section_title
import cassette.shared.presentation.generated.resources.dj_settings_save
import cassette.shared.presentation.generated.resources.dj_settings_test_lastfm
import cassette.shared.presentation.generated.resources.dj_settings_test_llm
import cassette.shared.presentation.generated.resources.dj_settings_title
import fr.cassettelabs.cassette.presentation.core.CassetteTopAppBar
import fr.cassettelabs.cassette.presentation.core.theme.CassetteTheme
import fr.cassettelabs.cassette.presentation.settings.core.SettingsItemGroup
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun DjSettingsScreen(
    contentPadding: PaddingValues = PaddingValues(),
    uiState: DjSettingsUiState,
    onEvent: (DjSettingsEvent) -> Unit,
) {
    LaunchedEffect(Unit) {
        onEvent(DjSettingsEvent.OnAppearing)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CassetteTopAppBar(
                title = Res.string.dj_settings_title,
                onBackClicked = { onEvent(DjSettingsEvent.OnBackClicked) },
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
                Text(
                    text = stringResource(Res.string.dj_settings_llm_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            item {
                SettingsItemGroup {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = uiState.llmBaseUrl,
                            onValueChange = { onEvent(DjSettingsEvent.OnLlmBaseUrlChanged(it)) },
                            label = { Text(stringResource(Res.string.dj_settings_llm_base_url_label)) },
                            singleLine = true,
                        )
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = uiState.llmApiKey,
                            onValueChange = { onEvent(DjSettingsEvent.OnLlmApiKeyChanged(it)) },
                            label = { Text(stringResource(Res.string.dj_settings_llm_api_key_label)) },
                            placeholder = {
                                if (uiState.llmApiKeyConfigured) {
                                    Text(stringResource(Res.string.dj_settings_llm_api_key_hint))
                                }
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                        )
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = uiState.llmModel,
                            onValueChange = { onEvent(DjSettingsEvent.OnLlmModelChanged(it)) },
                            label = { Text(stringResource(Res.string.dj_settings_llm_model_label)) },
                            singleLine = true,
                        )
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            enabled = uiState.canTestLlm,
                            onClick = { onEvent(DjSettingsEvent.OnTestLlmClicked) },
                        ) {
                            Text(stringResource(Res.string.dj_settings_test_llm))
                        }
                    }
                }
            }

            item {
                Text(
                    text = stringResource(Res.string.dj_settings_lastfm_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            item {
                SettingsItemGroup {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(Res.string.dj_settings_lastfm_enabled_label),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Switch(
                                checked = uiState.lastFmEnabled,
                                onCheckedChange = { onEvent(DjSettingsEvent.OnLastFmEnabledChanged(it)) },
                            )
                        }
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = uiState.lastFmUsername,
                            onValueChange = { onEvent(DjSettingsEvent.OnLastFmUsernameChanged(it)) },
                            label = { Text(stringResource(Res.string.dj_settings_lastfm_username_label)) },
                            enabled = uiState.lastFmEnabled,
                            singleLine = true,
                        )
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = uiState.lastFmApiKey,
                            onValueChange = { onEvent(DjSettingsEvent.OnLastFmApiKeyChanged(it)) },
                            label = { Text(stringResource(Res.string.dj_settings_lastfm_api_key_label)) },
                            placeholder = {
                                if (uiState.lastFmApiKeyConfigured) {
                                    Text(stringResource(Res.string.dj_settings_llm_api_key_hint))
                                }
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            enabled = uiState.lastFmEnabled,
                            singleLine = true,
                        )
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            enabled = uiState.canTestLastFm,
                            onClick = { onEvent(DjSettingsEvent.OnTestLastFmClicked) },
                        ) {
                            Text(stringResource(Res.string.dj_settings_test_lastfm))
                        }
                    }
                }
            }

            item {
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled = uiState.canSave && !uiState.isSaving,
                    onClick = { onEvent(DjSettingsEvent.OnSaveClicked) },
                ) {
                    Text(stringResource(Res.string.dj_settings_save))
                }
            }
        }
    }
}

@Composable
@Preview
private fun DjSettingsScreenPreview() {
    CassetteTheme {
        DjSettingsScreen(
            uiState =
                DjSettingsUiState(
                    llmBaseUrl = "https://api.openai.com/v1",
                    llmModel = "gpt-4o-mini",
                ),
            onEvent = {},
        )
    }
}
