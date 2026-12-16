package fr.cassettelabs.cassette.data.dj

import fr.cassettelabs.cassette.data.local.dao.TrackDao
import fr.cassettelabs.cassette.data.local.entities.TrackEntity
import fr.cassettelabs.cassette.data.remote.datasources.AlbumRemoteDataSourceImpl
import fr.cassettelabs.cassette.domain.models.LastFmTasteProfile
import fr.cassettelabs.cassette.domain.models.Track

internal class CandidateCatalogBuilder(
    private val albumRemoteDataSource: AlbumRemoteDataSourceImpl,
    private val trackDao: TrackDao,
) {
    suspend fun buildCandidates(
        seedTrack: Track?,
        excludeIds: Set<String>,
        tasteProfile: LastFmTasteProfile?,
        targetSize: Int = DEFAULT_CANDIDATE_COUNT,
    ): List<Track> {
        val byId = linkedMapOf<String, Track>()

        fun addAll(tracks: List<Track>) {
            tracks.forEach { track ->
                if (track.id !in excludeIds && track.id !in byId) {
                    byId[track.id] = track
                }
            }
        }

        runCatching { albumRemoteDataSource.getStarredLibrary().tracks }
            .getOrDefault(emptyList())
            .also(::addAll)

        seedTrack?.artist?.takeIf { it.isNotBlank() }?.let { artist ->
            runCatching { albumRemoteDataSource.searchSongs(query = artist, songCount = 40) }
                .getOrDefault(emptyList())
                .also(::addAll)
        }

        tasteProfile?.topArtists?.take(8)?.forEach { artist ->
            if (byId.size >= targetSize) return@forEach
            runCatching { albumRemoteDataSource.searchSongs(query = artist, songCount = 15) }
                .getOrDefault(emptyList())
                .also(::addAll)
        }

        val cached = trackDao.getAllTracks(COVER_ART_SIZE)
        addAll(cached.shuffled().take(targetSize))

        while (byId.size < targetSize) {
            val needed = (targetSize - byId.size).coerceAtLeast(20)
            val random =
                runCatching { albumRemoteDataSource.getRandomSongs(size = needed.coerceAtMost(100)) }
                    .getOrDefault(emptyList())
            if (random.isEmpty()) break
            val before = byId.size
            addAll(random)
            if (byId.size == before) break
        }

        val candidates = byId.values.toList().shuffled().take(targetSize)
        if (candidates.isNotEmpty()) {
            trackDao.insertTracks(candidates.map { it.toEntity() })
        }
        return candidates
    }

    suspend fun getRandomFallback(
        excludeIds: Set<String>,
        count: Int,
    ): List<Track> {
        val random =
            runCatching { albumRemoteDataSource.getRandomSongs(size = (count * 3).coerceAtMost(100)) }
                .getOrDefault(emptyList())
                .filter { it.id !in excludeIds }
                .distinctBy { it.id }
                .take(count)
        if (random.isNotEmpty()) {
            trackDao.insertTracks(random.map { it.toEntity() })
        }
        return random
    }

    private fun Track.toEntity(): TrackEntity =
        TrackEntity(
            id = id,
            title = title,
            artist = artist,
            artistId = artistId,
            durationSeconds = durationSeconds,
            albumName = albumName,
            coverArt = coverArt,
            starredAt = starredAt,
        )

    private companion object {
        const val DEFAULT_CANDIDATE_COUNT = 120
        const val COVER_ART_SIZE = 900
    }
}
