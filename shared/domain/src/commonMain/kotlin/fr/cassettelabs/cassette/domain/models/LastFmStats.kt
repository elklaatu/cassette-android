package fr.cassettelabs.cassette.domain.models

data class LastFmUserInfo(
    val name: String,
    val playCount: Long,
    val registeredUnix: Long? = null,
)

data class LastFmChartArtist(
    val name: String,
    val playCount: Long,
    val rank: Int,
)

data class LastFmChartTrack(
    val name: String,
    val artist: String,
    val playCount: Long,
    val rank: Int,
)

data class LastFmChartAlbum(
    val name: String,
    val artist: String,
    val playCount: Long,
    val rank: Int,
)

data class LastFmRecentTrack(
    val name: String,
    val artist: String,
    val album: String? = null,
    val listenedAtUnix: Long? = null,
    val isNowPlaying: Boolean = false,
)

data class LastFmStats(
    val user: LastFmUserInfo,
    val period: LastFmPeriod,
    val topArtists: List<LastFmChartArtist>,
    val topTracks: List<LastFmChartTrack>,
    val topAlbums: List<LastFmChartAlbum>,
    val recentTracks: List<LastFmRecentTrack>,
)

data class LastFmWrapped(
    val user: LastFmUserInfo,
    val topArtists: List<LastFmChartArtist>,
    val topTracks: List<LastFmChartTrack>,
    val topAlbums: List<LastFmChartAlbum>,
)
