package fr.cassettelabs.cassette.data.remote.dto

import fr.cassettelabs.cassette.domain.models.LyricLine
import fr.cassettelabs.cassette.domain.models.StructuredLyrics
import fr.cassettelabs.cassette.domain.models.TrackLyrics
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class LyricsBySongIdResponseDto(
    @SerialName("subsonic-response")
    val subsonicResponse: LyricsBySongIdSubsonicResponseDto,
)

@Serializable
internal data class LyricsBySongIdSubsonicResponseDto(
    val status: String,
    val lyricsList: LyricsListDto? = null,
)

@Serializable
internal data class LyricsListDto(
    val structuredLyrics: List<StructuredLyricsDto> = emptyList(),
)

@Serializable
internal data class StructuredLyricsDto(
    val displayArtist: String? = null,
    val displayTitle: String? = null,
    val lang: String? = null,
    val offset: Int? = null,
    val synced: Boolean = false,
    val line: List<LyricLineDto> = emptyList(),
) {
    fun toDomain(): StructuredLyrics =
        StructuredLyrics(
            displayArtist = displayArtist?.takeIf { it.isNotBlank() },
            displayTitle = displayTitle?.takeIf { it.isNotBlank() },
            lang = lang?.takeIf { it.isNotBlank() },
            offsetMs = offset ?: 0,
            synced = synced,
            lines = line.map { it.toDomain() }.filter { it.text.isNotBlank() },
        )
}

@Serializable
internal data class LyricLineDto(
    val start: Long? = null,
    val value: String = "",
) {
    fun toDomain(): LyricLine =
        LyricLine(
            startMs = start,
            text = value.trim(),
        )
}

@Serializable
internal data class LyricsResponseDto(
    @SerialName("subsonic-response")
    val subsonicResponse: LyricsSubsonicResponseDto,
)

@Serializable
internal data class LyricsSubsonicResponseDto(
    val status: String,
    val lyrics: PlainLyricsDto? = null,
)

@Serializable
internal data class PlainLyricsDto(
    val artist: String? = null,
    val title: String? = null,
    val value: String? = null,
) {
    fun toDomain(): TrackLyrics? {
        val text = value?.trim().orEmpty()
        if (text.isEmpty()) return null
        return TrackLyrics(
            entries =
                listOf(
                    StructuredLyrics(
                        displayArtist = artist?.takeIf { it.isNotBlank() },
                        displayTitle = title?.takeIf { it.isNotBlank() },
                        lang = null,
                        offsetMs = 0,
                        synced = false,
                        lines =
                            text
                                .lines()
                                .map { it.trimEnd() }
                                .filter { it.isNotBlank() }
                                .map { LyricLine(startMs = null, text = it) },
                    ),
                ),
        )
    }
}

internal fun LyricsListDto.toDomain(): TrackLyrics? {
    val entries =
        structuredLyrics
            .map { it.toDomain() }
            .filter { it.lines.isNotEmpty() }
    return entries.takeIf { it.isNotEmpty() }?.let { TrackLyrics(entries = it) }
}
