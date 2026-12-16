package fr.cassettelabs.cassette.domain.usecases.playback

import fr.cassettelabs.cassette.domain.models.PlaybackContext
import fr.cassettelabs.cassette.domain.models.PlaybackContextType
import fr.cassettelabs.cassette.domain.models.PlaybackState
import fr.cassettelabs.cassette.domain.models.RepeatMode
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.domain.repositories.PlaybackRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class PlayDjSessionUseCaseTest {
    @Test
    fun invoke_startsDjContextAndEnqueuesUpcoming() =
        runBlocking {
            val repository = FakePlaybackRepository()
            val useCase = PlayDjSessionUseCase(repository)
            val seed = track("seed")
            val upcoming = listOf(track("a"), track("b"))

            useCase(seedTrack = seed, upcomingTracks = upcoming, sessionId = "dj-1")

            assertEquals(seed.id, repository.lastPlay?.first?.id)
            assertEquals(PlaybackContextType.Dj, repository.lastPlay?.third?.type)
            assertEquals("dj-1", repository.lastPlay?.third?.id)
            assertEquals(listOf("a", "b"), repository.enqueued.map { it.id })
        }

    private fun track(id: String): Track =
        Track(
            id = id,
            title = id,
            artist = "Artist",
            trackNumber = null,
            durationSeconds = 100,
        )

    private class FakePlaybackRepository : PlaybackRepository {
        var lastPlay: Triple<Track, List<Track>, PlaybackContext?>? = null
        val enqueued = mutableListOf<Track>()

        override val currentTrack: Flow<Track?> = MutableStateFlow(null)
        override val playbackState: Flow<PlaybackState> = MutableStateFlow(PlaybackState())
        override val playbackQueue: Flow<List<Track>> = MutableStateFlow(emptyList())
        override val playbackContext: Flow<PlaybackContext?> = MutableStateFlow(null)

        override suspend fun play(
            currentTrack: Track,
            contextTracks: List<Track>,
            context: PlaybackContext?,
        ) {
            lastPlay = Triple(currentTrack, contextTracks, context)
        }

        override fun play() = Unit

        override fun pause() = Unit

        override fun seekTo(positionMs: Long) = Unit

        override suspend fun skipToNext() = Unit

        override suspend fun skipToPrevious() = Unit

        override suspend fun setShuffleEnabled(isEnabled: Boolean) = Unit

        override suspend fun setRepeatMode(repeatMode: RepeatMode) = Unit

        override suspend fun reorderPlaybackQueue(
            fromIndex: Int,
            toIndex: Int,
        ) = Unit

        override suspend fun enqueueUpcoming(tracks: List<Track>) {
            enqueued += tracks
        }

        override suspend fun clearUpcoming() = Unit

        override fun upcomingCount(): Int = enqueued.size
    }
}
