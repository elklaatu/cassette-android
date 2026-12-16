package fr.cassettelabs.cassette.data.remote.datasources

import fr.cassettelabs.cassette.data.local.dao.ServerConfigurationDao
import fr.cassettelabs.cassette.data.remote.dto.AlbumListResponseDto
import fr.cassettelabs.cassette.data.remote.dto.PingResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class TrackRemoteDataSourceImpl(
    private val serverConfigurationDao: ServerConfigurationDao,
    private val httpClient: HttpClient,
) {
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
}
