package fr.cassettelabs.cassette.data.remote.download

/**
 * Platform file IO for completed Subsonic `download.view` payloads.
 */
internal interface DownloadedTrackFileStore {
    suspend fun save(
        trackId: String,
        bytes: ByteArray,
    ): String

    fun fileExists(filePath: String): Boolean

    fun delete(filePath: String)
}
