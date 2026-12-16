package fr.cassettelabs.cassette.data.remote.player

/**
 * Resolves what [PlayerEngine] should play for a track.
 *
 * Priority (offline prep): completed download → short-lived stream cache → live Subsonic stream.
 * Downloads are backed by [fr.cassettelabs.cassette.data.repositories.DownloadedTracksRepositoryImpl];
 * stream-cache remains noop until a dedicated cache ticket.
 */
internal interface MediaResolver {
    suspend fun resolve(trackId: String): ResolvedMedia
}

internal sealed interface ResolvedMedia {
    /** Local absolute path (or `file://` URI) playable without network. */
    data class Local(
        val path: String,
        val origin: MediaOrigin,
    ) : ResolvedMedia

    data class Remote(
        val url: String,
        val headers: Map<String, String>,
    ) : ResolvedMedia
}

internal enum class MediaOrigin {
    Downloaded,
    Cache,
    Stream,
}

/**
 * Completed offline downloads (Subsonic `download.view` artifacts).
 */
internal interface DownloadedTrackStore {
    suspend fun localPathOrNull(trackId: String): String?
}

/**
 * Transient stream/transcode cache on disk. Empty until a later cache ticket.
 */
internal interface StreamCacheStore {
    suspend fun localPathOrNull(trackId: String): String?
}

/**
 * Builds authenticated Subsonic `stream.view` URLs (+ custom headers).
 */
internal fun interface StreamUrlBuilder {
    suspend fun build(trackId: String): ResolvedMedia.Remote
}

internal class NoopDownloadedTrackStore : DownloadedTrackStore {
    override suspend fun localPathOrNull(trackId: String): String? = null
}

internal class NoopStreamCacheStore : StreamCacheStore {
    override suspend fun localPathOrNull(trackId: String): String? = null
}

/**
 * Default resolver: download → cache → stream.
 */
internal class DefaultMediaResolver(
    private val downloadedTrackStore: DownloadedTrackStore,
    private val streamCacheStore: StreamCacheStore,
    private val streamUrlBuilder: StreamUrlBuilder,
) : MediaResolver {
    override suspend fun resolve(trackId: String): ResolvedMedia {
        require(trackId.isNotBlank()) { "trackId must not be blank" }

        downloadedTrackStore.localPathOrNull(trackId)?.let { path ->
            return ResolvedMedia.Local(path = path, origin = MediaOrigin.Downloaded)
        }
        streamCacheStore.localPathOrNull(trackId)?.let { path ->
            return ResolvedMedia.Local(path = path, origin = MediaOrigin.Cache)
        }
        return streamUrlBuilder.build(trackId)
    }
}
