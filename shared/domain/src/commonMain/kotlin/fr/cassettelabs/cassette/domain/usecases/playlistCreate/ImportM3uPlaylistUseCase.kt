package fr.cassettelabs.cassette.domain.usecases.playlistCreate

import fr.cassettelabs.cassette.domain.m3u.M3uPlaylistParser
import fr.cassettelabs.cassette.domain.m3u.M3uTrackEntry
import fr.cassettelabs.cassette.domain.models.M3uImportResult
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.domain.repositories.PlaylistRepository
import fr.cassettelabs.cassette.domain.repositories.SearchRepository

class ImportM3uPlaylistUseCase(
    private val searchRepository: SearchRepository,
    private val playlistRepository: PlaylistRepository,
) {
    suspend operator fun invoke(
        name: String,
        m3uContent: String,
    ): M3uImportResult {
        require(name.isNotBlank()) { "Playlist name must not be blank" }

        val entries = M3uPlaylistParser.parse(m3uContent)
        require(entries.isNotEmpty()) { "M3U playlist contains no tracks" }

        val matchedTrackIds = linkedSetOf<String>()
        var unmatchedCount = 0

        entries.forEach { entry ->
            val match = findMatchingTrack(entry)
            if (match != null) {
                matchedTrackIds += match.id
            } else {
                unmatchedCount += 1
            }
        }

        val playlist =
            playlistRepository.createPlaylist(
                name = name.trim(),
                trackIds = matchedTrackIds.toList(),
            )

        return M3uImportResult(
            playlist = playlist,
            matchedCount = matchedTrackIds.size,
            unmatchedCount = unmatchedCount,
            totalCount = entries.size,
        )
    }

    private suspend fun findMatchingTrack(entry: M3uTrackEntry): Track? {
        val queries =
            buildList {
                val artist = entry.artist?.trim().orEmpty()
                val title = entry.title.trim()
                if (artist.isNotEmpty() && title.isNotEmpty()) {
                    add("$artist $title")
                }
                if (title.isNotEmpty()) {
                    add(title)
                }
            }.distinct()

        queries.forEach { query ->
            val songs =
                searchRepository
                    .search(
                        query = query,
                        artistCount = 0,
                        albumCount = 0,
                        songCount = 5,
                    ).songs
            val match =
                songs.firstOrNull { song ->
                    titlesMatch(song.title, entry.title) &&
                        (entry.artist.isNullOrBlank() || artistsMatch(song.artist, entry.artist))
                } ?: songs.firstOrNull()
            if (match != null) return match
        }
        return null
    }

    private fun titlesMatch(
        left: String,
        right: String,
    ): Boolean = normalize(left) == normalize(right)

    private fun artistsMatch(
        left: String?,
        right: String?,
    ): Boolean {
        if (left.isNullOrBlank() || right.isNullOrBlank()) return true
        return normalize(left) == normalize(right)
    }

    private fun normalize(value: String): String =
        value
            .trim()
            .lowercase()
            .replace(Regex("""\s+"""), " ")
}
