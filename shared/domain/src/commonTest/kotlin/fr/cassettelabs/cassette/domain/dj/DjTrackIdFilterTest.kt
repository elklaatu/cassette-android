package fr.cassettelabs.cassette.domain.dj

import fr.cassettelabs.cassette.domain.models.Track
import kotlin.test.Test
import kotlin.test.assertEquals

class DjTrackIdFilterTest {
    @Test
    fun filterValidTracks_keepsOnlyCandidateIdsInOrder() {
        val candidates =
            listOf(
                track("1", "One"),
                track("2", "Two"),
                track("3", "Three"),
            )

        val result =
            DjTrackIdFilter.filterValidTracks(
                requestedIds = listOf("3", "missing", "1", "3"),
                candidates = candidates,
                pickCount = 5,
            )

        assertEquals(listOf("3", "1"), result.map { it.id })
    }

    @Test
    fun filterValidTracks_fallsBackToCandidatesWhenNoValidIds() {
        val candidates =
            listOf(
                track("1", "One"),
                track("2", "Two"),
                track("3", "Three"),
            )

        val result =
            DjTrackIdFilter.filterValidTracks(
                requestedIds = listOf("x", "y"),
                candidates = candidates,
                pickCount = 2,
            )

        assertEquals(listOf("1", "2"), result.map { it.id })
    }

    @Test
    fun filterValidTracks_respectsPickCount() {
        val candidates = listOf(track("1", "One"), track("2", "Two"), track("3", "Three"))
        val result =
            DjTrackIdFilter.filterValidTracks(
                requestedIds = listOf("1", "2", "3"),
                candidates = candidates,
                pickCount = 1,
            )
        assertEquals(listOf("1"), result.map { it.id })
    }

    private fun track(
        id: String,
        title: String,
    ): Track =
        Track(
            id = id,
            title = title,
            artist = "Artist",
            trackNumber = null,
            durationSeconds = 120,
        )
}
