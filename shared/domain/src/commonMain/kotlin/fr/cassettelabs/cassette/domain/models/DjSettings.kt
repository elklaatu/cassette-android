package fr.cassettelabs.cassette.domain.models

data class DjSettings(
    val llmBaseUrl: String = DEFAULT_LLM_BASE_URL,
    val llmApiKey: String = "",
    val llmModel: String = DEFAULT_LLM_MODEL,
    val lastFmUsername: String = "",
    val lastFmApiKey: String = "",
    val lastFmEnabled: Boolean = false,
) {
    val isLlmConfigured: Boolean
        get() = llmBaseUrl.isNotBlank() && llmApiKey.isNotBlank() && llmModel.isNotBlank()

    val hasLastFmCredentials: Boolean
        get() = lastFmUsername.isNotBlank() && lastFmApiKey.isNotBlank()

    val isLastFmConfigured: Boolean
        get() = lastFmEnabled && hasLastFmCredentials

    companion object {
        const val DEFAULT_LLM_BASE_URL = "https://api.openai.com/v1"
        const val DEFAULT_LLM_MODEL = "gpt-4o-mini"
    }
}
