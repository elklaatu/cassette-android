package fr.cassettelabs.cassette.data.remote.datasources

import fr.cassettelabs.cassette.data.local.dao.ServerConfigurationDao
import fr.cassettelabs.cassette.data.remote.dto.SearchResponseDto
import fr.cassettelabs.cassette.domain.models.SearchResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

internal class SearchRemoteDataSourceImpl(
    private val serverConfigurationDao: ServerConfigurationDao,
    private val httpClient: HttpClient,
) {
    suspend fun search(
        query: String,
        artistCount: Int,
        albumCount: Int,
        songCount: Int,
    ): SearchResult {
        val configuration =
            serverConfigurationDao.getServerConfiguration()
                ?: throw IllegalStateException("No server configuration found")
        val server = configuration.serverConfiguration

        val response =
            httpClient
                .get("${server.serverUrl.trimEnd('/')}/rest/search3.view") {
                    parameter("query", query)
                    parameter("artistCount", artistCount)
                    parameter("albumCount", albumCount)
                    parameter("songCount", songCount)
                    parameter("f", "json")
                }.body<SearchResponseDto>()

        val subsonicResponse = response.subsonicResponse
        if (subsonicResponse.status != "ok") {
            throw IllegalStateException("Subsonic search3 failed")
        }

        val result = subsonicResponse.searchResult3
        return SearchResult(
            artists = result?.artist.orEmpty().map { it.toDomain() },
            albums = result?.album.orEmpty().map { it.toDomain() },
            songs = result?.song.orEmpty().map { it.toDomain() },
        )
    }
}
