package fr.cassettelabs.cassette.domain.models

import kotlin.test.Test
import kotlin.test.assertEquals

class StructuredLyricsTest {
    @Test
    fun activeLineIndex_usesStartTimesAndOffset() {
        val lyrics =
            StructuredLyrics(
                displayArtist = null,
                displayTitle = null,
                lang = "eng",
                offsetMs = -100,
                synced = true,
                lines =
                    listOf(
                        LyricLine(startMs = 0, text = "one"),
                        LyricLine(startMs = 2_000, text = "two"),
                        LyricLine(startMs = 3_001, text = "three"),
                    ),
            )

        assertEquals(-1, lyrics.activeLineIndex(positionMs = 0))
        assertEquals(0, lyrics.activeLineIndex(positionMs = 100))
        assertEquals(1, lyrics.activeLineIndex(positionMs = 2_200))
        assertEquals(2, lyrics.activeLineIndex(positionMs = 4_000))
    }

    @Test
    fun preferred_prefersSyncedEntry() {
        val lyrics =
            TrackLyrics(
                entries =
                    listOf(
                        StructuredLyrics(
                            displayArtist = null,
                            displayTitle = null,
                            lang = "und",
                            offsetMs = 0,
                            synced = false,
                            lines = listOf(LyricLine(null, "plain")),
                        ),
                        StructuredLyrics(
                            displayArtist = null,
                            displayTitle = null,
                            lang = "eng",
                            offsetMs = 0,
                            synced = true,
                            lines = listOf(LyricLine(0, "synced")),
                        ),
                    ),
            )

        assertEquals(true, lyrics.preferred?.synced)
        assertEquals("synced", lyrics.preferred?.lines?.first()?.text)
    }
}
