package fr.cassettelabs.cassette.domain.models

data class TrackLyrics(
    val entries: List<StructuredLyrics>,
) {
    val preferred: StructuredLyrics?
        get() =
            entries.firstOrNull { it.synced && it.lines.isNotEmpty() }
                ?: entries.firstOrNull { it.lines.isNotEmpty() }
}

data class StructuredLyrics(
    val displayArtist: String?,
    val displayTitle: String?,
    val lang: String?,
    val offsetMs: Int,
    val synced: Boolean,
    val lines: List<LyricLine>,
) {
    fun activeLineIndex(positionMs: Long): Int {
        if (!synced || lines.isEmpty()) return -1
        val adjusted = positionMs + offsetMs
        var active = -1
        for (index in lines.indices) {
            val start = lines[index].startMs ?: continue
            if (start <= adjusted) {
                active = index
            } else {
                break
            }
        }
        return active
    }
}

data class LyricLine(
    val startMs: Long?,
    val text: String,
)

sealed interface LyricsLoadingStatus {
    data object Loading : LyricsLoadingStatus

    data object Empty : LyricsLoadingStatus

    data class Loaded(
        val lyrics: TrackLyrics,
    ) : LyricsLoadingStatus

    data class Error(
        val throwable: Throwable,
    ) : LyricsLoadingStatus
}
