package fr.cassettelabs.cassette.data.remote.lastfm

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class LastFmUserInfoResponse(
    val user: LastFmUser? = null,
    val error: Int? = null,
    val message: String? = null,
)

@Serializable
internal data class LastFmUser(
    val name: String? = null,
)

@Serializable
internal data class LastFmRecentTracksResponse(
    val recenttracks: LastFmRecentTracks? = null,
    val error: Int? = null,
    val message: String? = null,
)

@Serializable
internal data class LastFmRecentTracks(
    val track: List<LastFmTrack> = emptyList(),
)

@Serializable
internal data class LastFmTopArtistsResponse(
    val topartists: LastFmTopArtists? = null,
    val error: Int? = null,
    val message: String? = null,
)

@Serializable
internal data class LastFmTopArtists(
    val artist: List<LastFmArtist> = emptyList(),
)

@Serializable
internal data class LastFmLovedTracksResponse(
    val lovedtracks: LastFmLovedTracks? = null,
    val error: Int? = null,
    val message: String? = null,
)

@Serializable
internal data class LastFmLovedTracks(
    val track: List<LastFmTrack> = emptyList(),
)

@Serializable
internal data class LastFmTrack(
    val name: String? = null,
    val artist: LastFmArtistName? = null,
)

@Serializable
internal data class LastFmArtist(
    val name: String? = null,
)

@Serializable
internal data class LastFmArtistName(
    @SerialName("#text")
    val text: String? = null,
    val name: String? = null,
) {
    fun resolved(): String? = text?.takeIf { it.isNotBlank() } ?: name?.takeIf { it.isNotBlank() }
}
