package fr.cassettelabs.cassette.data.repositories

import fr.cassettelabs.cassette.core.logger.Logger
import fr.cassettelabs.cassette.data.remote.datasources.TrackRemoteDataSourceImpl
import fr.cassettelabs.cassette.domain.models.TrackLyrics
import fr.cassettelabs.cassette.domain.repositories.LyricsRepository

internal class LyricsRepositoryImpl(
    private val trackRemoteDataSource: TrackRemoteDataSourceImpl,
    private val logger: Logger,
) : LyricsRepository {
    override suspend fun getLyricsForTrack(
        trackId: String,
        artist: String?,
        title: String,
    ): TrackLyrics? {
        val bySongId =
            runCatching { trackRemoteDataSource.getLyricsBySongId(trackId) }
                .onFailure { error ->
                    logger.w("getLyricsBySongId failed for $trackId: ${error.message}")
                }.getOrNull()

        if (bySongId != null) return bySongId

        return runCatching {
            trackRemoteDataSource.getLyrics(artist = artist, title = title)
        }.onFailure { error ->
            logger.w("getLyrics failed for $title: ${error.message}")
            throw error
        }.getOrNull()
    }
}
