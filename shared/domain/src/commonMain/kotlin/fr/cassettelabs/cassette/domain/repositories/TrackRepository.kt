package fr.cassettelabs.cassette.domain.repositories

import fr.cassettelabs.cassette.domain.models.Track
import kotlinx.coroutines.flow.Flow

interface TrackRepository {
    suspend fun setTrackStarred(
        trackId: String,
        isStarred: Boolean,
    )

    fun observeAllTracks(): Flow<List<Track>>

    suspend fun refreshTracks()

    suspend fun getAllTracks(): List<Track>
}
