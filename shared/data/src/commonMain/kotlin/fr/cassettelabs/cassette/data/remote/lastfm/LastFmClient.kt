package fr.cassettelabs.cassette.data.remote.lastfm

import fr.cassettelabs.cassette.domain.models.DjSettings
import fr.cassettelabs.cassette.domain.models.LastFmTasteProfile
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json

internal class LastFmClient(
    private val httpClient: HttpClient,
) {
    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    suspend fun testConnection(settings: DjSettings) {
        require(settings.isLastFmConfigured) { "Last.fm settings are incomplete" }
        val response =
            httpClient.get(API_URL) {
                parameter("method", "user.getInfo")
                parameter("user", settings.lastFmUsername)
                parameter("api_key", settings.lastFmApiKey)
                parameter("format", "json")
            }
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Last.fm connection failed (${response.status.value}): $body")
        }
        val parsed = json.decodeFromString<LastFmUserInfoResponse>(body)
        if (parsed.error != null) {
            throw IllegalStateException(parsed.message ?: "Last.fm error ${parsed.error}")
        }
        if (parsed.user?.name.isNullOrBlank()) {
            throw IllegalStateException("Last.fm user not found")
        }
    }

    suspend fun fetchTasteProfile(settings: DjSettings): LastFmTasteProfile {
        require(settings.isLastFmConfigured) { "Last.fm settings are incomplete" }
        val recent = fetchRecent(settings)
        val topArtists = fetchTopArtists(settings)
        val loved = fetchLoved(settings)
        return LastFmTasteProfile(
            recentTrackLabels = recent,
            topArtists = topArtists,
            lovedTrackLabels = loved,
        )
    }

    private suspend fun fetchRecent(settings: DjSettings): List<String> {
        val response =
            httpClient.get(API_URL) {
                parameter("method", "user.getRecentTracks")
                parameter("user", settings.lastFmUsername)
                parameter("api_key", settings.lastFmApiKey)
                parameter("limit", 20)
                parameter("format", "json")
            }
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) return emptyList()
        val parsed = json.decodeFromString<LastFmRecentTracksResponse>(body)
        if (parsed.error != null) return emptyList()
        return parsed.recenttracks?.track.orEmpty().mapNotNull { track ->
            val artist = track.artist?.resolved().orEmpty()
            val name = track.name?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            if (artist.isBlank()) name else "$name — $artist"
        }
    }

    private suspend fun fetchTopArtists(settings: DjSettings): List<String> {
        val response =
            httpClient.get(API_URL) {
                parameter("method", "user.getTopArtists")
                parameter("user", settings.lastFmUsername)
                parameter("api_key", settings.lastFmApiKey)
                parameter("limit", 20)
                parameter("period", "6month")
                parameter("format", "json")
            }
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) return emptyList()
        val parsed = json.decodeFromString<LastFmTopArtistsResponse>(body)
        if (parsed.error != null) return emptyList()
        return parsed.topartists?.artist.orEmpty().mapNotNull { it.name?.takeIf(String::isNotBlank) }
    }

    private suspend fun fetchLoved(settings: DjSettings): List<String> {
        val response =
            httpClient.get(API_URL) {
                parameter("method", "user.getLovedTracks")
                parameter("user", settings.lastFmUsername)
                parameter("api_key", settings.lastFmApiKey)
                parameter("limit", 20)
                parameter("format", "json")
            }
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) return emptyList()
        val parsed = json.decodeFromString<LastFmLovedTracksResponse>(body)
        if (parsed.error != null) return emptyList()
        return parsed.lovedtracks?.track.orEmpty().mapNotNull { track ->
            val artist = track.artist?.resolved().orEmpty()
            val name = track.name?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            if (artist.isBlank()) name else "$name — $artist"
        }
    }

    private companion object {
        const val API_URL = "https://ws.audioscrobbler.com/2.0/"
    }
}
