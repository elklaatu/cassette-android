package fr.cassettelabs.cassette.data.repositories

import fr.cassettelabs.cassette.data.remote.lastfm.LastFmClient
import fr.cassettelabs.cassette.domain.models.DjSettings
import fr.cassettelabs.cassette.domain.models.LastFmPeriod
import fr.cassettelabs.cassette.domain.models.LastFmStats
import fr.cassettelabs.cassette.domain.models.LastFmWrapped
import fr.cassettelabs.cassette.domain.repositories.DjSettingsRepository
import fr.cassettelabs.cassette.domain.repositories.LastFmRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class LastFmRepositoryImpl(
    private val djSettingsRepository: DjSettingsRepository,
    private val lastFmClient: LastFmClient,
) : LastFmRepository {
    override val isConfigured: Flow<Boolean> =
        djSettingsRepository.settings.map { it.hasLastFmCredentials }

    override suspend fun hasCredentials(): Boolean =
        djSettingsRepository.getSettings().hasLastFmCredentials

    override suspend fun getUsername(): String? =
        djSettingsRepository.getSettings().lastFmUsername.takeIf { it.isNotBlank() }

    override suspend fun connect(
        username: String,
        apiKey: String,
    ): Result<Unit> =
        runCatching {
            val trimmedUsername = username.trim()
            val trimmedApiKey = apiKey.trim()
            require(trimmedUsername.isNotBlank()) { "Last.fm username is required" }
            require(trimmedApiKey.isNotBlank()) { "Last.fm API key is required" }

            val current = djSettingsRepository.getSettings()
            val candidate =
                current.copy(
                    lastFmUsername = trimmedUsername,
                    lastFmApiKey = trimmedApiKey,
                    lastFmEnabled = true,
                )
            lastFmClient.testConnection(candidate)
            djSettingsRepository.saveSettings(candidate)
        }

    override suspend fun disconnect() {
        val current = djSettingsRepository.getSettings()
        djSettingsRepository.saveSettings(
            current.copy(
                lastFmUsername = "",
                lastFmApiKey = "",
                lastFmEnabled = false,
            ),
        )
    }

    override suspend fun getStats(period: LastFmPeriod): Result<LastFmStats> =
        runCatching {
            val settings = requireCredentials()
            LastFmStats(
                user = lastFmClient.fetchUserInfo(settings),
                period = period,
                topArtists = lastFmClient.fetchTopArtists(settings, period = period),
                topTracks = lastFmClient.fetchTopTracks(settings, period = period),
                topAlbums = lastFmClient.fetchTopAlbums(settings, period = period),
                recentTracks = lastFmClient.fetchRecentTracks(settings),
            )
        }

    override suspend fun getWrapped(): Result<LastFmWrapped> =
        runCatching {
            val settings = requireCredentials()
            val period = LastFmPeriod.TwelveMonth
            LastFmWrapped(
                user = lastFmClient.fetchUserInfo(settings),
                topArtists = lastFmClient.fetchTopArtists(settings, period = period, limit = 5),
                topTracks = lastFmClient.fetchTopTracks(settings, period = period, limit = 5),
                topAlbums = lastFmClient.fetchTopAlbums(settings, period = period, limit = 5),
            )
        }

    private suspend fun requireCredentials(): DjSettings {
        val settings = djSettingsRepository.getSettings()
        require(settings.hasLastFmCredentials) { "Last.fm is not connected" }
        return settings
    }
}
