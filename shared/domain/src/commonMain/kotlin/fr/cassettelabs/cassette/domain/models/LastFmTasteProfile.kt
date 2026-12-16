package fr.cassettelabs.cassette.domain.models

data class LastFmTasteProfile(
    val recentTrackLabels: List<String> = emptyList(),
    val topArtists: List<String> = emptyList(),
    val lovedTrackLabels: List<String> = emptyList(),
)
