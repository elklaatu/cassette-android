package fr.cassettelabs.cassette.data.remote.lastfm

import fr.cassettelabs.cassette.domain.models.DjSettings
import fr.cassettelabs.cassette.domain.models.LastFmChartAlbum
import fr.cassettelabs.cassette.domain.models.LastFmChartArtist
import fr.cassettelabs.cassette.domain.models.LastFmChartTrack
import fr.cassettelabs.cassette.domain.models.LastFmPeriod
import fr.cassettelabs.cassette.domain.models.LastFmRecentTrack
import fr.cassettelabs.cassette.domain.models.LastFmTasteProfile
import fr.cassettelabs.cassette.domain.models.LastFmUserInfo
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
        require(settings.hasLastFmCredentials) { "Last.fm settings are incomplete" }
        fetchUserInfo(settings)
    }

    suspend fun fetchUserInfo(settings: DjSettings): LastFmUserInfo {
        require(settings.hasLastFmCredentials) { "Last.fm settings are incomplete" }
        val parsed =
            request<LastFmUserInfoResponse>(settings) {
                parameter("method", "user.getInfo")
            }
        val user = parsed.user ?: throw IllegalStateException("Last.fm user not found")
        val name = user.name?.takeIf { it.isNotBlank() } ?: throw IllegalStateException("Last.fm user not found")
        return LastFmUserInfo(
            name = name,
            playCount = user.playcount.toLongOrZero(),
            registeredUnix = user.registered?.unixtime?.toLongOrNull(),
        )
    }

    suspend fun fetchTasteProfile(settings: DjSettings): LastFmTasteProfile {
        require(settings.isLastFmConfigured) { "Last.fm settings are incomplete" }
        val recent = fetchRecentLabels(settings)
        val topArtists = fetchTopArtistNames(settings, period = LastFmPeriod.TwelveMonth, limit = 20)
        val loved = fetchLovedLabels(settings)
        return LastFmTasteProfile(
            recentTrackLabels = recent,
            topArtists = topArtists,
            lovedTrackLabels = loved,
        )
    }

    suspend fun fetchTopArtists(
        settings: DjSettings,
        period: LastFmPeriod,
        limit: Int = DEFAULT_CHART_LIMIT,
    ): List<LastFmChartArtist> {
        require(settings.hasLastFmCredentials) { "Last.fm settings are incomplete" }
        val parsed =
            request<LastFmTopArtistsResponse>(settings) {
                parameter("method", "user.getTopArtists")
                parameter("period", period.apiValue)
                parameter("limit", limit)
            }
        return parsed.topartists?.artist.orEmpty().mapIndexedNotNull { index, artist ->
            val name = artist.name?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
            LastFmChartArtist(
                name = name,
                playCount = artist.playcount.toLongOrZero(),
                rank = artist.attr?.rank?.toIntOrNull() ?: (index + 1),
            )
        }
    }

    suspend fun fetchTopTracks(
        settings: DjSettings,
        period: LastFmPeriod,
        limit: Int = DEFAULT_CHART_LIMIT,
    ): List<LastFmChartTrack> {
        require(settings.hasLastFmCredentials) { "Last.fm settings are incomplete" }
        val parsed =
            request<LastFmTopTracksResponse>(settings) {
                parameter("method", "user.getTopTracks")
                parameter("period", period.apiValue)
                parameter("limit", limit)
            }
        return parsed.toptracks?.track.orEmpty().mapIndexedNotNull { index, track ->
            val name = track.name?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
            LastFmChartTrack(
                name = name,
                artist = track.artist?.resolved().orEmpty(),
                playCount = track.playcount.toLongOrZero(),
                rank = track.attr?.rank?.toIntOrNull() ?: (index + 1),
            )
        }
    }

    suspend fun fetchTopAlbums(
        settings: DjSettings,
        period: LastFmPeriod,
        limit: Int = DEFAULT_CHART_LIMIT,
    ): List<LastFmChartAlbum> {
        require(settings.hasLastFmCredentials) { "Last.fm settings are incomplete" }
        val parsed =
            request<LastFmTopAlbumsResponse>(settings) {
                parameter("method", "user.getTopAlbums")
                parameter("period", period.apiValue)
                parameter("limit", limit)
            }
        return parsed.topalbums?.album.orEmpty().mapIndexedNotNull { index, album ->
            val name = album.name?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
            LastFmChartAlbum(
                name = name,
                artist = album.artist?.resolved().orEmpty(),
                playCount = album.playcount.toLongOrZero(),
                rank = album.attr?.rank?.toIntOrNull() ?: (index + 1),
            )
        }
    }

    suspend fun fetchRecentTracks(
        settings: DjSettings,
        limit: Int = DEFAULT_RECENT_LIMIT,
    ): List<LastFmRecentTrack> {
        require(settings.hasLastFmCredentials) { "Last.fm settings are incomplete" }
        val parsed =
            request<LastFmRecentTracksResponse>(settings) {
                parameter("method", "user.getRecentTracks")
                parameter("limit", limit)
            }
        return parsed.recenttracks?.track.orEmpty().mapNotNull { track ->
            val name = track.name?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            LastFmRecentTrack(
                name = name,
                artist = track.artist?.resolved().orEmpty(),
                album = track.album?.resolved(),
                listenedAtUnix = track.date?.uts?.toLongOrNull(),
                isNowPlaying = track.attr?.nowplaying.equals("true", ignoreCase = true),
            )
        }
    }

    private suspend fun fetchRecentLabels(settings: DjSettings): List<String> =
        fetchRecentTracks(settings, limit = 20).map { track ->
            if (track.artist.isBlank()) track.name else "${track.name} — ${track.artist}"
        }

    private suspend fun fetchTopArtistNames(
        settings: DjSettings,
        period: LastFmPeriod,
        limit: Int,
    ): List<String> = fetchTopArtists(settings, period = period, limit = limit).map { it.name }

    private suspend fun fetchLovedLabels(settings: DjSettings): List<String> {
        val parsed =
            request<LastFmLovedTracksResponse>(settings) {
                parameter("method", "user.getLovedTracks")
                parameter("limit", 20)
            }
        return parsed.lovedtracks?.track.orEmpty().mapNotNull { track ->
            val artist = track.artist?.resolved().orEmpty()
            val name = track.name?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            if (artist.isBlank()) name else "$name — $artist"
        }
    }

    private suspend inline fun <reified T> request(
        settings: DjSettings,
        crossinline configure: io.ktor.client.request.HttpRequestBuilder.() -> Unit,
    ): T {
        val response =
            httpClient.get(API_URL) {
                parameter("user", settings.lastFmUsername)
                parameter("api_key", settings.lastFmApiKey)
                parameter("format", "json")
                configure()
            }
        val body = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Last.fm request failed (${response.status.value}): $body")
        }
        val decoded = json.decodeFromString<T>(body)
        val errorMessage = lastFmErrorMessage(decoded as Any)
        if (errorMessage != null) {
            throw IllegalStateException(errorMessage)
        }
        return decoded
    }

    private fun lastFmErrorMessage(decoded: Any): String? =
        when (decoded) {
            is LastFmUserInfoResponse -> decoded.error?.let { decoded.message ?: "Last.fm error $it" }
            is LastFmRecentTracksResponse -> decoded.error?.let { decoded.message ?: "Last.fm error $it" }
            is LastFmTopArtistsResponse -> decoded.error?.let { decoded.message ?: "Last.fm error $it" }
            is LastFmTopTracksResponse -> decoded.error?.let { decoded.message ?: "Last.fm error $it" }
            is LastFmTopAlbumsResponse -> decoded.error?.let { decoded.message ?: "Last.fm error $it" }
            is LastFmLovedTracksResponse -> decoded.error?.let { decoded.message ?: "Last.fm error $it" }
            else -> null
        }

    private fun String?.toLongOrZero(): Long = this?.toLongOrNull() ?: 0L

    private companion object {
        const val API_URL = "https://ws.audioscrobbler.com/2.0/"
        const val DEFAULT_CHART_LIMIT = 10
        const val DEFAULT_RECENT_LIMIT = 20
    }
}
