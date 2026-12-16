package fr.cassettelabs.cassette.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class ArtistsResponseDto(
    @SerialName("subsonic-response")
    val subsonicResponse: ArtistsSubsonicResponseDto,
)

@Serializable
internal data class ArtistsSubsonicResponseDto(
    val status: String,
    val artists: ArtistsDto? = null,
)

@Serializable
internal data class ArtistsDto(
    val index: List<ArtistIndexDto> = emptyList(),
)

@Serializable
internal data class ArtistIndexDto(
    val name: String = "",
    val artist: List<ArtistDto> = emptyList(),
)
