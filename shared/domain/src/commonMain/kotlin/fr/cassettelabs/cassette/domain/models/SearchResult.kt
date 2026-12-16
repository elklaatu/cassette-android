package fr.cassettelabs.cassette.domain.models

data class SearchResult(
    val artists: List<Artist> = emptyList(),
    val albums: List<Album> = emptyList(),
    val songs: List<Track> = emptyList(),
)
