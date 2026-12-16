package fr.cassettelabs.cassette.domain.models

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DjSettingsTest {
    @Test
    fun isLlmConfigured_requiresBaseUrlApiKeyAndModel() {
        assertFalse(DjSettings().isLlmConfigured)
        assertTrue(
            DjSettings(
                llmBaseUrl = "https://api.openai.com/v1",
                llmApiKey = "sk-test",
                llmModel = "gpt-4o-mini",
            ).isLlmConfigured,
        )
        assertFalse(
            DjSettings(
                llmBaseUrl = "https://api.openai.com/v1",
                llmApiKey = "",
                llmModel = "gpt-4o-mini",
            ).isLlmConfigured,
        )
    }

    @Test
    fun isLastFmConfigured_requiresEnabledUsernameAndApiKey() {
        assertFalse(
            DjSettings(
                lastFmEnabled = true,
                lastFmUsername = "user",
                lastFmApiKey = "",
            ).isLastFmConfigured,
        )
        assertTrue(
            DjSettings(
                lastFmEnabled = true,
                lastFmUsername = "user",
                lastFmApiKey = "key",
            ).isLastFmConfigured,
        )
        assertFalse(
            DjSettings(
                lastFmEnabled = false,
                lastFmUsername = "user",
                lastFmApiKey = "key",
            ).isLastFmConfigured,
        )
    }

    @Test
    fun hasLastFmCredentials_ignoresEnabledFlag() {
        assertTrue(
            DjSettings(
                lastFmEnabled = false,
                lastFmUsername = "user",
                lastFmApiKey = "key",
            ).hasLastFmCredentials,
        )
        assertFalse(
            DjSettings(
                lastFmEnabled = true,
                lastFmUsername = "user",
                lastFmApiKey = "",
            ).hasLastFmCredentials,
        )
    }
}
