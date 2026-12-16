package fr.cassettelabs.cassette.data.remote.subsonic

import fr.cassettelabs.cassette.core.coroutines.CoroutineDispatchers
import fr.cassettelabs.cassette.data.remote.coverart.CoverArtProcessor
import fr.cassettelabs.cassette.data.remote.datasources.AlbumRemoteDataSourceImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking

class ArtistsRemoteFixtureTest {
    @Test
    fun getAllArtists_mapsFixtureIndex() =
        runBlocking {
            val dao = FakeServerConfigurationDao()
            val client =
                createSubsonicMockHttpClient(
                    mapOf("getArtists.view" to SubsonicFixtures.getArtistsOk),
                )
            val dataSource =
                AlbumRemoteDataSourceImpl(
                    serverConfigurationDao = dao,
                    httpClient = client,
                    coverArtProcessor = NoOpCoverArtProcessor,
                    coroutineDispatchers = TestDispatchers,
                )

            val artists = dataSource.getAllArtists()
            assertEquals(1, artists.size)
            assertEquals("ar1", artists.single().id)
            assertEquals("Fixture Artist", artists.single().name)
            client.close()
        }

    private object NoOpCoverArtProcessor : CoverArtProcessor {
        override suspend fun saveCoverArt(
            bytes: ByteArray,
            cacheKey: String,
        ): String = cacheKey

        override fun extractSeedColor(filePath: String): Int? = null

        override fun fileExists(filePath: String): Boolean = false

        override fun clearCache() = Unit
    }

    private object TestDispatchers : CoroutineDispatchers {
        override val mainImmediate: CoroutineDispatcher = Dispatchers.Unconfined
        override val io: CoroutineDispatcher = Dispatchers.Unconfined
    }
}
