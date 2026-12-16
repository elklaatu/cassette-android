package fr.cassettelabs.cassette.data.remote.player

/**
 * Last.fm-style listen threshold: half the track or four minutes, whichever comes first
 * (never less than 30 seconds). Uses the larger of player position and wall-clock listen time
 * so stream reconnects that reset ExoPlayer position still count.
 */
internal object ScrobbleRules {
    private const val MIN_LISTEN_MS = 30_000L
    private const val MAX_LISTEN_MS = 4 * 60 * 1_000L

    fun shouldSubmit(
        positionMs: Long,
        durationMs: Long,
        playedMs: Long = 0L,
    ): Boolean {
        val listenedMs = maxOf(positionMs, playedMs)
        if (listenedMs < MIN_LISTEN_MS) return false
        if (durationMs <= 0L) return listenedMs >= MIN_LISTEN_MS
        val threshold = minOf(durationMs / 2, MAX_LISTEN_MS).coerceAtLeast(MIN_LISTEN_MS)
        return listenedMs >= threshold
    }
}
