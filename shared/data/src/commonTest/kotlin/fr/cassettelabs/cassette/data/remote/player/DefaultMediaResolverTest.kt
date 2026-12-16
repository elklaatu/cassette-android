package fr.cassettelabs.cassette.data.remote.player

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertFailsWith
import kotlinx.coroutines.runBlocking

class DefaultMediaResolverTest {
    @Test
    fun prefersDownloadedOverCacheAndStream() {
        runBlocking {
            val resolver =
                DefaultMediaResolver(
                    downloadedTrackStore = FakePathStore("/downloads/track-1.mp3"),
                    streamCacheStore = FakePathStore("/cache/track-1.mp3"),
                    streamUrlBuilder = FakeStreamUrlBuilder(),
                )

            val media = resolver.resolve("track-1")

            val local = assertIs<ResolvedMedia.Local>(media)
            assertEquals("/downloads/track-1.mp3", local.path)
            assertEquals(MediaOrigin.Downloaded, local.origin)
        }
    }

    @Test
    fun prefersCacheWhenDownloadMissing() {
        runBlocking {
            val resolver =
                DefaultMediaResolver(
                    downloadedTrackStore = FakePathStore(null),
                    streamCacheStore = FakePathStore("/cache/track-2.mp3"),
                    streamUrlBuilder = FakeStreamUrlBuilder(),
                )

            val media = resolver.resolve("track-2")

            val local = assertIs<ResolvedMedia.Local>(media)
            assertEquals("/cache/track-2.mp3", local.path)
            assertEquals(MediaOrigin.Cache, local.origin)
        }
    }

    @Test
    fun fallsBackToStreamWhenLocalMissing() {
        runBlocking {
            val resolver =
                DefaultMediaResolver(
                    downloadedTrackStore = FakePathStore(null),
                    streamCacheStore = FakePathStore(null),
                    streamUrlBuilder = FakeStreamUrlBuilder(url = "https://example.test/rest/stream.view?id=track-3"),
                )

            val media = resolver.resolve("track-3")

            val remote = assertIs<ResolvedMedia.Remote>(media)
            assertEquals("https://example.test/rest/stream.view?id=track-3", remote.url)
            assertEquals(mapOf("X-Test" to "1"), remote.headers)
        }
    }

    @Test
    fun rejectsBlankTrackId() {
        runBlocking {
            val resolver =
                DefaultMediaResolver(
                    downloadedTrackStore = FakePathStore(null),
                    streamCacheStore = FakePathStore(null),
                    streamUrlBuilder = FakeStreamUrlBuilder(),
                )

            assertFailsWith<IllegalArgumentException> {
                resolver.resolve("  ")
            }
            Unit
        }
    }

    private class FakePathStore(
        private val path: String?,
    ) : DownloadedTrackStore,
        StreamCacheStore {
        override suspend fun localPathOrNull(trackId: String): String? = path
    }

    private class FakeStreamUrlBuilder(
        private val url: String = "https://example.test/rest/stream.view",
    ) : StreamUrlBuilder {
        override suspend fun build(trackId: String): ResolvedMedia.Remote =
            ResolvedMedia.Remote(
                url = url,
                headers = mapOf("X-Test" to "1"),
            )
    }
}
