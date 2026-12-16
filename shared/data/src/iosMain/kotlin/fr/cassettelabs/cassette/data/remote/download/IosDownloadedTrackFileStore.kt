package fr.cassettelabs.cassette.data.remote.download

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSHomeDirectory
import platform.Foundation.create
import platform.Foundation.writeToFile

@OptIn(ExperimentalForeignApi::class)
internal class IosDownloadedTrackFileStore : DownloadedTrackFileStore {
    private val downloadsDir: String by lazy {
        val path = NSHomeDirectory() + "/Library/Caches/CassetteDownloads"
        NSFileManager.defaultManager.createDirectoryAtPath(path, true, null, null)
        path
    }

    override suspend fun save(
        trackId: String,
        bytes: ByteArray,
    ): String {
        require(bytes.isNotEmpty()) { "download payload must not be empty" }
        NSFileManager.defaultManager.createDirectoryAtPath(downloadsDir, true, null, null)
        val safeId = trackId.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val filePath = "$downloadsDir/$safeId.bin"
        val data =
            bytes.usePinned { pinned ->
                NSData.create(bytes = pinned.addressOf(0), length = bytes.size.toULong())
            }
        data.writeToFile(filePath, true)
        return filePath
    }

    override fun fileExists(filePath: String): Boolean = NSFileManager.defaultManager.fileExistsAtPath(filePath)

    override fun delete(filePath: String) {
        NSFileManager.defaultManager.removeItemAtPath(filePath, null)
    }
}
