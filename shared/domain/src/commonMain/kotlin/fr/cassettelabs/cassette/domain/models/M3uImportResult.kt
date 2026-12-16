package fr.cassettelabs.cassette.domain.models

data class M3uImportResult(
    val playlist: Playlist,
    val matchedCount: Int,
    val unmatchedCount: Int,
    val totalCount: Int,
)
