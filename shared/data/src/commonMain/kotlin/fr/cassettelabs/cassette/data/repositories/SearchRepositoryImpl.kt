package fr.cassettelabs.cassette.data.repositories

import fr.cassettelabs.cassette.data.remote.datasources.SearchRemoteDataSourceImpl
import fr.cassettelabs.cassette.domain.models.SearchResult
import fr.cassettelabs.cassette.domain.repositories.SearchRepository

internal class SearchRepositoryImpl(
    private val searchRemoteDataSource: SearchRemoteDataSourceImpl,
) : SearchRepository {
    override suspend fun search(
        query: String,
        artistCount: Int,
        albumCount: Int,
        songCount: Int,
    ): SearchResult {
        if (query.isBlank()) {
            return SearchResult()
        }
        return searchRemoteDataSource.search(
            query = query.trim(),
            artistCount = artistCount,
            albumCount = albumCount,
            songCount = songCount,
        )
    }
}
