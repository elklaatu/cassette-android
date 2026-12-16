package fr.cassettelabs.cassette.domain.models

import kotlin.test.Test
import kotlin.test.assertEquals

class LastFmPeriodTest {
    @Test
    fun apiValues_matchLastFmPeriods() {
        assertEquals("7day", LastFmPeriod.SevenDay.apiValue)
        assertEquals("1month", LastFmPeriod.OneMonth.apiValue)
        assertEquals("3month", LastFmPeriod.ThreeMonth.apiValue)
        assertEquals("12month", LastFmPeriod.TwelveMonth.apiValue)
        assertEquals("overall", LastFmPeriod.Overall.apiValue)
    }
}
