package fr.cassettelabs.cassette.data.remote.subsonic

import fr.cassettelabs.cassette.data.remote.datasources.SearchRemoteDataSourceImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlinx.coroutines.runBlocking

class SearchRemoteDataSourceFixtureTest {
    @Test
    fun search_mapsFixtureArtistsAlbumsSongs() =
        runBlocking {
            val dao = FakeServerConfigurationDao()
            val client =
                createSubsonicMockHttpClient(
                    mapOf("search3.view" to SubsonicFixtures.search3Ok),
                )
            val dataSource = SearchRemoteDataSourceImpl(dao, client)

            val result =
                dataSource.search(
                    query = "fixture",
                    artistCount = 20,
                    albumCount = 20,
                    songCount = 20,
                )

            assertEquals(1, result.artists.size)
            assertEquals("Fixture Artist", result.artists.single().name)
            assertEquals(1, result.albums.size)
            assertEquals("Fixture Album", result.albums.single().name)
            assertEquals(1, result.songs.size)
            assertEquals("Fixture Song", result.songs.single().title)
            client.close()
        }

    @Test
    fun search_throwsWhenSubsonicStatusFailed() =
        runBlocking {
            val dao = FakeServerConfigurationDao()
            val client =
                createSubsonicMockHttpClient(
                    mapOf("search3.view" to SubsonicFixtures.failed),
                )
            val dataSource = SearchRemoteDataSourceImpl(dao, client)

            assertFailsWith<IllegalStateException> {
                dataSource.search(
                    query = "x",
                    artistCount = 1,
                    albumCount = 1,
                    songCount = 1,
                )
            }
            client.close()
        }
}
