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
    val playcount: String? = null,
    val registered: LastFmRegistered? = null,
)

@Serializable
internal data class LastFmRegistered(
    val unixtime: String? = null,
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
internal data class LastFmTopTracksResponse(
    val toptracks: LastFmTopTracks? = null,
    val error: Int? = null,
    val message: String? = null,
)

@Serializable
internal data class LastFmTopTracks(
    val track: List<LastFmTopTrack> = emptyList(),
)

@Serializable
internal data class LastFmTopAlbumsResponse(
    val topalbums: LastFmTopAlbums? = null,
    val error: Int? = null,
    val message: String? = null,
)

@Serializable
internal data class LastFmTopAlbums(
    val album: List<LastFmTopAlbum> = emptyList(),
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
    val album: LastFmAlbumName? = null,
    val date: LastFmDate? = null,
    @SerialName("@attr")
    val attr: LastFmTrackAttr? = null,
)

@Serializable
internal data class LastFmTopTrack(
    val name: String? = null,
    val playcount: String? = null,
    val artist: LastFmArtistName? = null,
    @SerialName("@attr")
    val attr: LastFmRankAttr? = null,
)

@Serializable
internal data class LastFmTopAlbum(
    val name: String? = null,
    val playcount: String? = null,
    val artist: LastFmArtistName? = null,
    @SerialName("@attr")
    val attr: LastFmRankAttr? = null,
)

@Serializable
internal data class LastFmArtist(
    val name: String? = null,
    val playcount: String? = null,
    @SerialName("@attr")
    val attr: LastFmRankAttr? = null,
)

@Serializable
internal data class LastFmArtistName(
    @SerialName("#text")
    val text: String? = null,
    val name: String? = null,
) {
    fun resolved(): String? = text?.takeIf { it.isNotBlank() } ?: name?.takeIf { it.isNotBlank() }
}

@Serializable
internal data class LastFmAlbumName(
    @SerialName("#text")
    val text: String? = null,
    val name: String? = null,
) {
    fun resolved(): String? = text?.takeIf { it.isNotBlank() } ?: name?.takeIf { it.isNotBlank() }
}

@Serializable
internal data class LastFmDate(
    val uts: String? = null,
)

@Serializable
internal data class LastFmTrackAttr(
    val nowplaying: String? = null,
)

@Serializable
internal data class LastFmRankAttr(
    val rank: String? = null,
)
