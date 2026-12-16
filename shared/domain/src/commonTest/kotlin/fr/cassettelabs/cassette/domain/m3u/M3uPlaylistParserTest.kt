package fr.cassettelabs.cassette.domain.m3u

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class M3uPlaylistParserTest {
    @Test
    fun parse_extInfArtistTitleAndBarePaths() {
        val content =
            """
            #EXTM3U
            #EXTINF:214,Daft Punk - One More Time
            /Music/Daft Punk/Discovery/01 One More Time.mp3
            #EXTINF:237,Digital Love
            /Music/Daft Punk/Discovery/03 Digital Love.mp3
            # comment ignored
            C:\Tunes\Radiohead\In Rainbows\15 Step.flac
            """.trimIndent()

        val entries = M3uPlaylistParser.parse(content)

        assertEquals(3, entries.size)

        assertEquals("/Music/Daft Punk/Discovery/01 One More Time.mp3", entries[0].path)
        assertEquals("Daft Punk", entries[0].artist)
        assertEquals("One More Time", entries[0].title)
        assertEquals(214, entries[0].durationSeconds)

        assertEquals("/Music/Daft Punk/Discovery/03 Digital Love.mp3", entries[1].path)
        assertNull(entries[1].artist)
        assertEquals("Digital Love", entries[1].title)
        assertEquals(237, entries[1].durationSeconds)

        assertEquals("C:\\Tunes\\Radiohead\\In Rainbows\\15 Step.flac", entries[2].path)
        assertNull(entries[2].artist)
        assertEquals("15 Step", entries[2].title)
        assertNull(entries[2].durationSeconds)
    }

    @Test
    fun parse_skipsEmptyAndDirectiveOnlyPlaylists() {
        val entries = M3uPlaylistParser.parse("#EXTM3U\n\n#EXT-X-VERSION:3\n")
        assertTrue(entries.isEmpty())
    }

    @Test
    fun parse_usesFileNameWhenExtInfHasNoTitle() {
        val content =
            """
            #EXTINF:120,
            /library/songs/Nightcall.mp3
            """.trimIndent()

        val entries = M3uPlaylistParser.parse(content)
        assertEquals(1, entries.size)
        assertEquals("Nightcall", entries[0].title)
        assertEquals(120, entries[0].durationSeconds)
    }
}
