package fr.cassettelabs.cassette.data.remote.datasources

import fr.cassettelabs.cassette.data.local.dao.ServerConfigurationDao
import fr.cassettelabs.cassette.data.remote.dto.AlbumListResponseDto
import fr.cassettelabs.cassette.data.remote.dto.LyricsBySongIdResponseDto
import fr.cassettelabs.cassette.data.remote.dto.LyricsResponseDto
import fr.cassettelabs.cassette.data.remote.dto.PingResponseDto
import fr.cassettelabs.cassette.data.remote.dto.toDomain
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.domain.models.TrackLyrics
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.http.isSuccess

internal class TrackRemoteDataSourceImpl(
    private val serverConfigurationDao: ServerConfigurationDao,
    private val httpClient: HttpClient,
    private val searchRemoteDataSource: SearchRemoteDataSourceImpl,
) {
    suspend fun getAllTracks(size: Int = ALL_TRACKS_SIZE): List<Track> =
        searchRemoteDataSource
            .search(
                query = "*",
                artistCount = 0,
                albumCount = 0,
                songCount = size,
            ).songs

    suspend fun setTrackStarred(
        trackId: String,
        isStarred: Boolean,
    ) {
        val configuration =
            serverConfigurationDao.getServerConfiguration()
                ?: throw IllegalStateException("No server configuration found")
        val server = configuration.serverConfiguration
        val endpoint = if (isStarred) "star" else "unstar"

        val response =
            httpClient
                .get("${server.serverUrl.trimEnd('/')}/rest/$endpoint.view") {
                    parameter("id", trackId)
                    parameter("f", "json")
                }.body<AlbumListResponseDto>()

        val subsonicResponse = response.subsonicResponse
        if (subsonicResponse.status != "ok") {
            throw IllegalStateException("Subsonic $endpoint failed")
        }
    }

    /**
     * Subsonic [scrobble](https://opensubsonic.netlify.app/docs/endpoints/scrobble/).
     * `submission=false` is now-playing; `true` counts as a listen (Navidrome forwards to Last.fm).
     */
    suspend fun scrobble(
        trackId: String,
        submission: Boolean,
        timeMs: Long? = null,
    ) {
        val configuration =
            serverConfigurationDao.getServerConfiguration()
                ?: throw IllegalStateException("No server configuration found")
        val server = configuration.serverConfiguration

        val response =
            httpClient
                .get("${server.serverUrl.trimEnd('/')}/rest/scrobble.view") {
                    parameter("id", trackId)
                    // Explicit strings — some Subsonic servers are picky about bool encoding.
                    parameter("submission", if (submission) "true" else "false")
                    if (timeMs != null) {
                        parameter("time", timeMs)
                    }
                    parameter("f", "json")
                }.body<PingResponseDto>()

        val subsonicResponse = response.subsonicResponse
        if (subsonicResponse.status != "ok") {
            throw IllegalStateException("Subsonic scrobble failed")
        }
    }

    /**
     * Subsonic [download](https://opensubsonic.netlify.app/docs/endpoints/download/).
     * Returns raw audio bytes (not JSON).
     */
    suspend fun downloadTrack(trackId: String): ByteArray {
        val configuration =
            serverConfigurationDao.getServerConfiguration()
                ?: throw IllegalStateException("No server configuration found")
        val server = configuration.serverConfiguration

        val response =
            httpClient.get("${server.serverUrl.trimEnd('/')}/rest/download.view") {
                parameter("id", trackId)
            }
        if (!response.status.isSuccess()) {
            throw IllegalStateException("Subsonic download failed (${response.status})")
        }
        val bytes = response.body<ByteArray>()
        if (bytes.isEmpty()) {
            throw IllegalStateException("Subsonic download returned empty payload")
        }
        return bytes
    }

    /**
     * OpenSubsonic [getLyricsBySongId](https://opensubsonic.netlify.app/docs/endpoints/getlyricsbysongid/).
     * Prefer this over legacy [getLyrics] — supports synced lines keyed by track id.
     */
    suspend fun getLyricsBySongId(trackId: String): TrackLyrics? {
        val configuration =
            serverConfigurationDao.getServerConfiguration()
                ?: throw IllegalStateException("No server configuration found")
        val server = configuration.serverConfiguration

        val response =
            httpClient
                .get("${server.serverUrl.trimEnd('/')}/rest/getLyricsBySongId.view") {
                    parameter("id", trackId)
                    parameter("f", "json")
                }.body<LyricsBySongIdResponseDto>()

        val subsonicResponse = response.subsonicResponse
        if (subsonicResponse.status != "ok") {
            throw IllegalStateException("Subsonic getLyricsBySongId failed")
        }
        return subsonicResponse.lyricsList?.toDomain()
    }

    /**
     * Legacy Subsonic [getLyrics](https://opensubsonic.netlify.app/docs/endpoints/getlyrics/).
     * Plain text only; used when `getLyricsBySongId` is unavailable.
     */
    suspend fun getLyrics(
        artist: String?,
        title: String,
    ): TrackLyrics? {
        val configuration =
            serverConfigurationDao.getServerConfiguration()
                ?: throw IllegalStateException("No server configuration found")
        val server = configuration.serverConfiguration

        val response =
            httpClient
                .get("${server.serverUrl.trimEnd('/')}/rest/getLyrics.view") {
                    if (!artist.isNullOrBlank()) {
                        parameter("artist", artist)
                    }
                    parameter("title", title)
                    parameter("f", "json")
                }.body<LyricsResponseDto>()

        val subsonicResponse = response.subsonicResponse
        if (subsonicResponse.status != "ok") {
            throw IllegalStateException("Subsonic getLyrics failed")
        }
        return subsonicResponse.lyrics?.toDomain()
    }

    private companion object {
        const val ALL_TRACKS_SIZE = 500
    }
}
