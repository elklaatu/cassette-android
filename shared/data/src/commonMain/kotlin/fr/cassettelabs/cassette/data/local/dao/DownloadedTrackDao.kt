package fr.cassettelabs.cassette.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import fr.cassettelabs.cassette.data.local.entities.DownloadedTrackEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface DownloadedTrackDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(download: DownloadedTrackEntity)

    @Query(
        """
        SELECT * FROM downloaded_tracks
        WHERE serverConfigurationId = :serverConfigurationId AND trackId = :trackId
        LIMIT 1
        """,
    )
    suspend fun get(
        serverConfigurationId: Long,
        trackId: String,
    ): DownloadedTrackEntity?

    @Query(
        """
        SELECT * FROM downloaded_tracks
        WHERE serverConfigurationId = :serverConfigurationId
        ORDER BY downloadedAt DESC
        """,
    )
    fun observeAll(serverConfigurationId: Long): Flow<List<DownloadedTrackEntity>>

    @Query(
        """
        DELETE FROM downloaded_tracks
        WHERE serverConfigurationId = :serverConfigurationId AND trackId = :trackId
        """,
    )
    suspend fun delete(
        serverConfigurationId: Long,
        trackId: String,
    )

    @Query("DELETE FROM downloaded_tracks")
    suspend fun deleteAll()
}
