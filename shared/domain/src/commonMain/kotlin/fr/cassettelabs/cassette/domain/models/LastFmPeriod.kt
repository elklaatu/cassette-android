package fr.cassettelabs.cassette.domain.models

enum class LastFmPeriod(
    val apiValue: String,
) {
    SevenDay("7day"),
    OneMonth("1month"),
    ThreeMonth("3month"),
    TwelveMonth("12month"),
    Overall("overall"),
}
