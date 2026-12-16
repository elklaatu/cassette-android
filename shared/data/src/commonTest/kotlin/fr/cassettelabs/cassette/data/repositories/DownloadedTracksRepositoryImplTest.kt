package fr.cassettelabs.cassette.data.repositories

import fr.cassettelabs.cassette.core.coroutines.CoroutineDispatchers
import fr.cassettelabs.cassette.data.local.dao.DownloadedTrackDao
import fr.cassettelabs.cassette.data.local.entities.DownloadedTrackEntity
import fr.cassettelabs.cassette.data.remote.download.DownloadedTrackFileStore
import fr.cassettelabs.cassette.data.remote.download.TrackDownloadClient
import fr.cassettelabs.cassette.data.remote.player.DefaultMediaResolver
import fr.cassettelabs.cassette.data.remote.player.MediaOrigin
import fr.cassettelabs.cassette.data.remote.player.NoopStreamCacheStore
import fr.cassettelabs.cassette.data.remote.player.ResolvedMedia
import fr.cassettelabs.cassette.data.remote.player.StreamUrlBuilder
import fr.cassettelabs.cassette.data.remote.subsonic.FakeServerConfigurationDao
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

class DownloadedTracksRepositoryImplTest {
    @Test
    fun downloadPersistsAndMediaResolverReturnsLocalWithoutNetwork() {
        runBlocking {
            val dao = FakeDownloadedTrackDao()
            val files = FakeDownloadedTrackFileStore()
            val serverDao = FakeServerConfigurationDao()
            val repository =
                DownloadedTracksRepositoryImpl(
                    downloadedTrackDao = dao,
                    serverConfigurationDao = serverDao,
                    trackDownloadClient = TrackDownloadClient { byteArrayOf(9, 8, 7, 6) },
                    fileStore = files,
                    coroutineDispatchers = testDispatchers(),
                )

            repository.downloadTrack("track-1")

            val path = repository.localPathOrNull("track-1")
            assertEquals("/fake/track-1.bin", path)

            val resolver =
                DefaultMediaResolver(
                    downloadedTrackStore = repository,
                    streamCacheStore = NoopStreamCacheStore(),
                    streamUrlBuilder =
                        StreamUrlBuilder {
                            ResolvedMedia.Remote(url = "https://example.test/stream", headers = emptyMap())
                        },
                )
            val media = resolver.resolve("track-1")
            val local = assertIs<ResolvedMedia.Local>(media)
            assertEquals("/fake/track-1.bin", local.path)
            assertEquals(MediaOrigin.Downloaded, local.origin)
        }
    }

    @Test
    fun missingFileFallsBackToStreamAndClearsRow() {
        runBlocking {
            val dao = FakeDownloadedTrackDao()
            val files = FakeDownloadedTrackFileStore(existing = false)
            val serverDao = FakeServerConfigurationDao()
            val serverId = serverDao.getServerConfiguration()!!.serverConfiguration.id
            dao.upsert(
                DownloadedTrackEntity(
                    serverConfigurationId = serverId,
                    trackId = "track-2",
                    filePath = "/missing/track-2.bin",
                    byteSize = 4,
                    downloadedAt = 1L,
                ),
            )
            val repository =
                DownloadedTracksRepositoryImpl(
                    downloadedTrackDao = dao,
                    serverConfigurationDao = serverDao,
                    trackDownloadClient = TrackDownloadClient { error("network should not be used") },
                    fileStore = files,
                    coroutineDispatchers = testDispatchers(),
                )

            assertNull(repository.localPathOrNull("track-2"))
            assertNull(dao.get(serverId, "track-2"))

            val resolver =
                DefaultMediaResolver(
                    downloadedTrackStore = repository,
                    streamCacheStore = NoopStreamCacheStore(),
                    streamUrlBuilder =
                        StreamUrlBuilder {
                            ResolvedMedia.Remote(url = "https://example.test/stream", headers = emptyMap())
                        },
                )
            val media = resolver.resolve("track-2")
            val remote = assertIs<ResolvedMedia.Remote>(media)
            assertEquals("https://example.test/stream", remote.url)
        }
    }

    private fun testDispatchers(): CoroutineDispatchers =
        object : CoroutineDispatchers {
            override val mainImmediate = Dispatchers.Unconfined
            override val io = Dispatchers.Unconfined
        }

    private class FakeDownloadedTrackDao : DownloadedTrackDao {
        private val rows = MutableStateFlow<List<DownloadedTrackEntity>>(emptyList())

        override suspend fun upsert(download: DownloadedTrackEntity) {
            rows.value =
                rows.value
                    .filterNot {
                        it.serverConfigurationId == download.serverConfigurationId && it.trackId == download.trackId
                    } + download
        }

        override suspend fun get(
            serverConfigurationId: Long,
            trackId: String,
        ): DownloadedTrackEntity? =
            rows.value.firstOrNull {
                it.serverConfigurationId == serverConfigurationId && it.trackId == trackId
            }

        override fun observeAll(serverConfigurationId: Long): Flow<List<DownloadedTrackEntity>> =
            rows.map { list -> list.filter { it.serverConfigurationId == serverConfigurationId } }

        override suspend fun delete(
            serverConfigurationId: Long,
            trackId: String,
        ) {
            rows.value =
                rows.value.filterNot {
                    it.serverConfigurationId == serverConfigurationId && it.trackId == trackId
                }
        }

        override suspend fun deleteAll() {
            rows.value = emptyList()
        }
    }

    private class FakeDownloadedTrackFileStore(
        private val existing: Boolean = true,
    ) : DownloadedTrackFileStore {
        private val saved = mutableMapOf<String, ByteArray>()

        override suspend fun save(
            trackId: String,
            bytes: ByteArray,
        ): String {
            val path = "/fake/$trackId.bin"
            saved[path] = bytes
            return path
        }

        override fun fileExists(filePath: String): Boolean = existing && saved.containsKey(filePath)

        override fun delete(filePath: String) {
            saved.remove(filePath)
        }
    }
}
