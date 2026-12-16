package fr.cassettelabs.cassette.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class SearchResponseDto(
    @SerialName("subsonic-response")
    val subsonicResponse: SearchSubsonicResponseDto,
)

@Serializable
internal data class SearchSubsonicResponseDto(
    val status: String,
    val searchResult3: SearchResult3Dto? = null,
)

@Serializable
internal data class SearchResult3Dto(
    val artist: List<ArtistDto> = emptyList(),
    val album: List<AlbumDto> = emptyList(),
    val song: List<SongDto> = emptyList(),
)
