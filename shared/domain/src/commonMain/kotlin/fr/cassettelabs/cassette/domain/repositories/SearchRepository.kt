package fr.cassettelabs.cassette.domain.repositories

import fr.cassettelabs.cassette.domain.models.SearchResult

interface SearchRepository {
    suspend fun search(
        query: String,
        artistCount: Int = 20,
        albumCount: Int = 20,
        songCount: Int = 20,
    ): SearchResult
}
