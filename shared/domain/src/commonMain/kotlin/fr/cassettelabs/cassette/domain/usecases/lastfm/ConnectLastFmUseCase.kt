package fr.cassettelabs.cassette.domain.usecases.lastfm

import fr.cassettelabs.cassette.domain.repositories.LastFmRepository

class ConnectLastFmUseCase(
    private val lastFmRepository: LastFmRepository,
) {
    suspend operator fun invoke(
        username: String,
        apiKey: String,
    ): Result<Unit> = lastFmRepository.connect(username = username, apiKey = apiKey)
}
