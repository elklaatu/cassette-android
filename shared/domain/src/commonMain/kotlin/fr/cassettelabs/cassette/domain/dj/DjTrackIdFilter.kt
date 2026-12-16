package fr.cassettelabs.cassette.domain.dj

import fr.cassettelabs.cassette.domain.models.Track

object DjTrackIdFilter {
    fun filterValidTracks(
        requestedIds: List<String>,
        candidates: List<Track>,
        pickCount: Int,
    ): List<Track> {
        if (candidates.isEmpty() || pickCount <= 0) return emptyList()
        val byId = candidates.associateBy { it.id }
        val validIds = requestedIds.filter { it in byId }.distinct()
        if (validIds.isEmpty()) {
            return candidates.take(pickCount)
        }
        return validIds.mapNotNull { byId[it] }.take(pickCount)
    }
}
