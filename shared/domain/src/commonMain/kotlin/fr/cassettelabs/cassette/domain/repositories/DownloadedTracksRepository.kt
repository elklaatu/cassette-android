package fr.cassettelabs.cassette.domain.repositories

/**
 * Offline track downloads (Subsonic `download.view` artifacts on disk).
 */
interface DownloadedTracksRepository {
    suspend fun downloadTrack(trackId: String)

    suspend fun localPathOrNull(trackId: String): String?

    suspend fun removeDownload(trackId: String)
}
