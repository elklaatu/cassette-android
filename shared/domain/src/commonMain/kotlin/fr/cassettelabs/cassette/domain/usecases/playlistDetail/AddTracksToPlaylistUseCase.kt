package fr.cassettelabs.cassette.domain.usecases.playlistDetail

import fr.cassettelabs.cassette.domain.repositories.PlaylistRepository

class AddTracksToPlaylistUseCase(
    private val playlistRepository: PlaylistRepository,
) {
    suspend operator fun invoke(
        playlistId: String,
        trackIds: List<String>,
    ) {
        require(playlistId.isNotBlank()) { "playlistId must not be blank" }
        val songIds = trackIds.map { it.trim() }.filter { it.isNotEmpty() }
        require(songIds.isNotEmpty()) { "trackIds must not be empty" }
        playlistRepository.addTracksToPlaylist(playlistId = playlistId, trackIds = songIds)
    }
}
