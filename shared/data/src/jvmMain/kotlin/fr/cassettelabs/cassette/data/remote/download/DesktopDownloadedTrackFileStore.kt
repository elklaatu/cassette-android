package fr.cassettelabs.cassette.data.remote.download

import java.io.File

internal class DesktopDownloadedTrackFileStore : DownloadedTrackFileStore {
    private val downloadsDir =
        File(System.getProperty("user.home"), ".cassette/downloads").also { it.mkdirs() }

    override suspend fun save(
        trackId: String,
        bytes: ByteArray,
    ): String {
        require(bytes.isNotEmpty()) { "download payload must not be empty" }
        val safeId = trackId.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val target = File(downloadsDir, "$safeId.bin")
        target.writeBytes(bytes)
        return target.absolutePath
    }

    override fun fileExists(filePath: String): Boolean {
        val file = File(filePath)
        return file.exists() && file.length() > 0L
    }

    override fun delete(filePath: String) {
        File(filePath).delete()
    }
}
