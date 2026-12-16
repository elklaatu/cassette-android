package fr.cassettelabs.cassette.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "downloaded_tracks",
    primaryKeys = ["serverConfigurationId", "trackId"],
    foreignKeys = [
        ForeignKey(
            entity = ServerConfigurationEntity::class,
            parentColumns = ["id"],
            childColumns = ["serverConfigurationId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("serverConfigurationId"), Index("trackId")],
)
internal data class DownloadedTrackEntity(
    val serverConfigurationId: Long,
    val trackId: String,
    val filePath: String,
    val byteSize: Long,
    val downloadedAt: Long,
)
