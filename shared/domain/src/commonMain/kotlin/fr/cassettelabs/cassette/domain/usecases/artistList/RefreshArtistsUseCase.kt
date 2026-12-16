package fr.cassettelabs.cassette.domain.usecases.artistList

import fr.cassettelabs.cassette.domain.repositories.AlbumRepository

class RefreshArtistsUseCase(
    private val albumRepository: AlbumRepository,
) {
    suspend operator fun invoke() {
        albumRepository.refreshArtists()
    }
}
