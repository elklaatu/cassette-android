package fr.cassettelabs.cassette.domain.usecases.download

import fr.cassettelabs.cassette.domain.repositories.DownloadedTracksRepository

class DownloadTrackUseCase(
    private val downloadedTracksRepository: DownloadedTracksRepository,
) {
    suspend operator fun invoke(trackId: String) {
        require(trackId.isNotBlank()) { "trackId must not be blank" }
        downloadedTracksRepository.downloadTrack(trackId.trim())
    }
}
