package fr.cassettelabs.cassette.data.remote.download

/**
 * Fetches raw audio bytes for a track (Subsonic `download.view`).
 */
internal fun interface TrackDownloadClient {
    suspend fun downloadTrack(trackId: String): ByteArray
}
