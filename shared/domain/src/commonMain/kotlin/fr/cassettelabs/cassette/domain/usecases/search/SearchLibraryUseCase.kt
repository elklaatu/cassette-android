package fr.cassettelabs.cassette.domain.usecases.search

import fr.cassettelabs.cassette.domain.models.SearchResult
import fr.cassettelabs.cassette.domain.repositories.SearchRepository

class SearchLibraryUseCase(
    private val searchRepository: SearchRepository,
) {
    suspend operator fun invoke(
        query: String,
        artistCount: Int = 20,
        albumCount: Int = 20,
        songCount: Int = 20,
    ): SearchResult {
        if (query.isBlank()) return SearchResult()
        return searchRepository.search(
            query = query,
            artistCount = artistCount,
            albumCount = albumCount,
            songCount = songCount,
        )
    }
}
