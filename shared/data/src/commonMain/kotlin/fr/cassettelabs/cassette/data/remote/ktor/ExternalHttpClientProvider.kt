package fr.cassettelabs.cassette.data.remote.ktor

import fr.cassettelabs.cassette.core.logger.Logger
import fr.cassettelabs.cassette.data.remote.ktor.plugins.LoggerPluginProvider
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

internal class ExternalHttpClientProvider(
    private val applicationLogger: Logger,
    private val loggerPluginProvider: LoggerPluginProvider,
) {
    fun getClient(): HttpClient =
        HttpClient(ktorClientEngineFactory()) {
            expectSuccess = false

            install(loggerPluginProvider.getPlugin()) {
                logger = applicationLogger
                sanitizeParameter { it.equals("api_key", ignoreCase = true) }
                sanitizeParameter { it.equals("apiKey", ignoreCase = true) }
                sanitizeHeader { it.equals("Authorization", ignoreCase = true) }
            }
            install(ContentNegotiation) {
                json(
                    Json {
                        ignoreUnknownKeys = true
                        isLenient = true
                        explicitNulls = false
                    },
                )
            }
        }
}
