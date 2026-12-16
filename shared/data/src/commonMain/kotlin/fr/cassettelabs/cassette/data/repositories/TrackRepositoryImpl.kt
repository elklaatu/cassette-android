package fr.cassettelabs.cassette.data.repositories

import fr.cassettelabs.cassette.data.local.dao.TrackDao
import fr.cassettelabs.cassette.data.local.entities.TrackEntity
import fr.cassettelabs.cassette.data.remote.datasources.TrackRemoteDataSourceImpl
import fr.cassettelabs.cassette.data.remote.ktor.currentTimeMillis
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.domain.repositories.TrackRepository
import kotlinx.coroutines.flow.Flow

internal class TrackRepositoryImpl(
    private val trackRemoteDataSource: TrackRemoteDataSourceImpl,
    private val trackDao: TrackDao,
) : TrackRepository {
    override suspend fun setTrackStarred(
        trackId: String,
        isStarred: Boolean,
    ) {
        trackRemoteDataSource.setTrackStarred(trackId = trackId, isStarred = isStarred)
        trackDao.updateStarredAt(
            trackId = trackId,
            starredAt = currentTimeMillis().toString().takeIf { isStarred },
        )
    }

    override fun observeAllTracks(): Flow<List<Track>> =
        trackDao.observeAllTracks(COVER_ART_SIZE)

    override suspend fun refreshTracks() {
        val remoteTracks = trackRemoteDataSource.getAllTracks()
        trackDao.insertTracks(remoteTracks.map { track -> track.toEntity() })
    }

    override suspend fun getAllTracks(): List<Track> =
        trackDao.getAllTracks(COVER_ART_SIZE)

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
        const val COVER_ART_SIZE = 900
    }
}
