package fr.cassettelabs.cassette.domain.m3u

/**
 * Parses M3U / M3U8 playlist text into track entries.
 *
 * Supports `#EXTINF` metadata (`duration,Artist - Title` or `duration,Title`)
 * and bare path/URL lines without metadata.
 */
object M3uPlaylistParser {
    private val ExtInfRegex =
        Regex("""^#EXTINF:(-?\d+(?:\.\d+)?)\s*(?:,\s*(.*))?$""", RegexOption.IGNORE_CASE)

    fun parse(content: String): List<M3uTrackEntry> {
        val entries = mutableListOf<M3uTrackEntry>()
        var pendingArtist: String? = null
        var pendingTitle: String? = null
        var pendingDurationSeconds: Int? = null

        content.lineSequence().forEach { rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEach

            when {
                line.startsWith("#EXTINF", ignoreCase = true) -> {
                    val match = ExtInfRegex.matchEntire(line)
                    if (match != null) {
                        pendingDurationSeconds = match.groupValues[1].toDoubleOrNull()?.toInt()
                        val info = match.groupValues.getOrNull(2)?.trim().orEmpty()
                        val (artist, title) = splitArtistTitle(info)
                        pendingArtist = artist
                        pendingTitle = title
                    } else {
                        pendingArtist = null
                        pendingTitle = null
                        pendingDurationSeconds = null
                    }
                }
                line.startsWith("#") -> {
                    // Other directives (#EXTM3U, #EXT-X-*, comments) — ignore.
                }
                else -> {
                    val path = line
                    val titleFromPath = pendingTitle ?: fileNameWithoutExtension(path)
                    entries +=
                        M3uTrackEntry(
                            path = path,
                            title = titleFromPath,
                            artist = pendingArtist,
                            durationSeconds = pendingDurationSeconds,
                        )
                    pendingArtist = null
                    pendingTitle = null
                    pendingDurationSeconds = null
                }
            }
        }

        return entries
    }

    private fun splitArtistTitle(info: String): Pair<String?, String?> {
        if (info.isBlank()) return null to null
        val separatorIndex = info.indexOf(" - ")
        return if (separatorIndex >= 0) {
            val artist = info.substring(0, separatorIndex).trim().ifBlank { null }
            val title = info.substring(separatorIndex + 3).trim().ifBlank { null }
            artist to title
        } else {
            null to info.trim().ifBlank { null }
        }
    }

    private fun fileNameWithoutExtension(path: String): String {
        val fileName =
            path
                .substringAfterLast('/')
                .substringAfterLast('\\')
                .ifBlank { path }
        return fileName.substringBeforeLast('.').ifBlank { fileName }
    }
}

data class M3uTrackEntry(
    val path: String,
    val title: String,
    val artist: String? = null,
    val durationSeconds: Int? = null,
)
