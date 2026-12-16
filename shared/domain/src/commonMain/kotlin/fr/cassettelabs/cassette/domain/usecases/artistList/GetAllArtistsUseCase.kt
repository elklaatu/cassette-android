package fr.cassettelabs.cassette.domain.usecases.artistList

import fr.cassettelabs.cassette.domain.models.Artist
import fr.cassettelabs.cassette.domain.repositories.AlbumRepository
import kotlinx.coroutines.flow.Flow

class GetAllArtistsUseCase(
    private val albumRepository: AlbumRepository,
) {
    operator fun invoke(): Flow<List<Artist>> = albumRepository.getAllArtists()
}
