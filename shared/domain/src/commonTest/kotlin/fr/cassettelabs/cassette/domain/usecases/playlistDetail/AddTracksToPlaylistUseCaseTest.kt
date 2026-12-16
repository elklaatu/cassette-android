package fr.cassettelabs.cassette.domain.usecases.playlistDetail

import fr.cassettelabs.cassette.domain.models.CoverArtLoadingStatus
import fr.cassettelabs.cassette.domain.models.Playlist
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.domain.repositories.PlaylistRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AddTracksToPlaylistUseCaseTest {
    @Test
    fun invoke_rejectsBlankPlaylistId() {
        runBlocking {
            val useCase = AddTracksToPlaylistUseCase(FakePlaylistRepository())
            assertFailsWith<IllegalArgumentException> {
                useCase(playlistId = "  ", trackIds = listOf("t1"))
            }
            Unit
        }
    }

    @Test
    fun invoke_rejectsEmptyTrackIds() {
        runBlocking {
            val useCase = AddTracksToPlaylistUseCase(FakePlaylistRepository())
            assertFailsWith<IllegalArgumentException> {
                useCase(playlistId = "p1", trackIds = listOf(" ", ""))
            }
            Unit
        }
    }

    @Test
    fun invoke_forwardsTrimmedTrackIds() {
        runBlocking {
            val repository = FakePlaylistRepository()
            val useCase = AddTracksToPlaylistUseCase(repository)

            useCase(playlistId = "p1", trackIds = listOf(" t1 ", "", "t2"))

            assertEquals("p1", repository.lastPlaylistId)
            assertEquals(listOf("t1", "t2"), repository.lastTrackIds)
        }
    }

    private class FakePlaylistRepository : PlaylistRepository {
        var lastPlaylistId: String? = null
        var lastTrackIds: List<String>? = null

        override fun getAllPlaylists(): Flow<List<Playlist>> = emptyFlow()

        override suspend fun getPlaylist(playlistId: String): Playlist = error("unused")

        override suspend fun getPlaylistTracks(playlistId: String): List<Track> = emptyList()

        override suspend fun refreshPlaylists() = Unit

        override fun getPlaylistCoverArt(
            coverArtId: String,
            size: Int?,
            playlistId: String?,
        ): Flow<CoverArtLoadingStatus> = emptyFlow()

        override suspend fun createPlaylist(
            name: String,
            trackIds: List<String>,
        ): Playlist = error("unused")

        override suspend fun addTracksToPlaylist(
            playlistId: String,
            trackIds: List<String>,
        ) {
            lastPlaylistId = playlistId
            lastTrackIds = trackIds
        }

        override suspend fun deletePlaylist(playlistId: String) = Unit
    }
}
