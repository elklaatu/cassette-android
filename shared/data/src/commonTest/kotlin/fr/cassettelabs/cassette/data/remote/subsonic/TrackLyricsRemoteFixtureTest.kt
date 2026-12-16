package fr.cassettelabs.cassette.data.remote.subsonic

import fr.cassettelabs.cassette.data.remote.datasources.SearchRemoteDataSourceImpl
import fr.cassettelabs.cassette.data.remote.datasources.TrackRemoteDataSourceImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class TrackLyricsRemoteFixtureTest {
    @Test
    fun getLyricsBySongId_mapsSyncedStructuredLyrics() =
        runBlocking {
            val dao = FakeServerConfigurationDao()
            val client =
                createSubsonicMockHttpClient(
                    mapOf("getLyricsBySongId.view" to SubsonicFixtures.getLyricsBySongIdOk),
                )
            val search = SearchRemoteDataSourceImpl(dao, client)
            val tracks = TrackRemoteDataSourceImpl(dao, client, search)

            val lyrics = tracks.getLyricsBySongId("tr1")
            assertNotNull(lyrics)
            val entry = lyrics.entries.single()
            assertTrue(entry.synced)
            assertEquals("Fixture Song", entry.displayTitle)
            assertEquals(2, entry.lines.size)
            assertEquals(0L, entry.lines[0].startMs)
            assertEquals("Line one", entry.lines[0].text)
            assertEquals(1500L, entry.lines[1].startMs)
            client.close()
        }
}
