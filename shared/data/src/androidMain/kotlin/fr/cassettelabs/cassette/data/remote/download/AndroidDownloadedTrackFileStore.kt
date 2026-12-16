package fr.cassettelabs.cassette.data.remote.download

import java.io.File

internal class AndroidDownloadedTrackFileStore(
    private val downloadsDir: File,
) : DownloadedTrackFileStore {
    init {
        downloadsDir.mkdirs()
    }

    override suspend fun save(
        trackId: String,
        bytes: ByteArray,
    ): String {
        require(bytes.isNotEmpty()) { "download payload must not be empty" }
        val safeId = trackId.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val target = File(downloadsDir, "$safeId.bin")
        val temporary = File(downloadsDir, "${target.name}.tmp")
        temporary.writeBytes(bytes)
        if (!temporary.renameTo(target)) {
            temporary.copyTo(target, overwrite = true)
            temporary.delete()
        }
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
