package fr.cassettelabs.cassette.data.repositories

import fr.cassettelabs.cassette.core.coroutines.CoroutineDispatchers
import fr.cassettelabs.cassette.data.local.dao.DownloadedTrackDao
import fr.cassettelabs.cassette.data.local.dao.ServerConfigurationDao
import fr.cassettelabs.cassette.data.local.entities.DownloadedTrackEntity
import fr.cassettelabs.cassette.data.remote.download.DownloadedTrackFileStore
import fr.cassettelabs.cassette.data.remote.download.TrackDownloadClient
import fr.cassettelabs.cassette.data.remote.ktor.currentTimeMillis
import fr.cassettelabs.cassette.data.remote.player.DownloadedTrackStore
import fr.cassettelabs.cassette.domain.repositories.DownloadedTracksRepository
import kotlinx.coroutines.withContext

internal class DownloadedTracksRepositoryImpl(
    private val downloadedTrackDao: DownloadedTrackDao,
    private val serverConfigurationDao: ServerConfigurationDao,
    private val trackDownloadClient: TrackDownloadClient,
    private val fileStore: DownloadedTrackFileStore,
    private val coroutineDispatchers: CoroutineDispatchers,
) : DownloadedTracksRepository,
    DownloadedTrackStore {
    override suspend fun downloadTrack(trackId: String) {
        require(trackId.isNotBlank()) { "trackId must not be blank" }
        val trimmedId = trackId.trim()
        val serverId = requireServerConfigurationId()
        val bytes =
            withContext(coroutineDispatchers.io) {
                trackDownloadClient.downloadTrack(trimmedId)
            }
        val path =
            withContext(coroutineDispatchers.io) {
                fileStore.save(trackId = trimmedId, bytes = bytes)
            }
        downloadedTrackDao.upsert(
            DownloadedTrackEntity(
                serverConfigurationId = serverId,
                trackId = trimmedId,
                filePath = path,
                byteSize = bytes.size.toLong(),
                downloadedAt = currentTimeMillis(),
            ),
        )
    }

    override suspend fun localPathOrNull(trackId: String): String? {
        if (trackId.isBlank()) return null
        val serverId = serverConfigurationDao.getServerConfiguration()?.serverConfiguration?.id ?: return null
        val entity = downloadedTrackDao.get(serverConfigurationId = serverId, trackId = trackId.trim()) ?: return null
        if (!fileStore.fileExists(entity.filePath)) {
            downloadedTrackDao.delete(serverConfigurationId = serverId, trackId = entity.trackId)
            return null
        }
        return entity.filePath
    }

    override suspend fun removeDownload(trackId: String) {
        require(trackId.isNotBlank()) { "trackId must not be blank" }
        val serverId = requireServerConfigurationId()
        val entity = downloadedTrackDao.get(serverConfigurationId = serverId, trackId = trackId.trim())
        if (entity != null) {
            fileStore.delete(entity.filePath)
            downloadedTrackDao.delete(serverConfigurationId = serverId, trackId = entity.trackId)
        }
    }

    private suspend fun requireServerConfigurationId(): Long =
        serverConfigurationDao.getServerConfiguration()?.serverConfiguration?.id
            ?: throw IllegalStateException("No server configuration found")
}
