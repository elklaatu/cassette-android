package fr.cassettelabs.cassette.data.dj

import fr.cassettelabs.cassette.core.coroutines.CoroutineDispatchers
import fr.cassettelabs.cassette.core.logger.Logger
import fr.cassettelabs.cassette.data.remote.lastfm.LastFmClient
import fr.cassettelabs.cassette.data.remote.ktor.currentTimeMillis
import fr.cassettelabs.cassette.data.remote.llm.LlmClient
import fr.cassettelabs.cassette.domain.dj.DjTrackIdFilter
import fr.cassettelabs.cassette.domain.models.DjSessionState
import fr.cassettelabs.cassette.domain.models.DjSettings
import fr.cassettelabs.cassette.domain.models.LastFmTasteProfile
import fr.cassettelabs.cassette.domain.models.PlaybackContext
import fr.cassettelabs.cassette.domain.models.PlaybackContextType
import fr.cassettelabs.cassette.domain.models.Track
import fr.cassettelabs.cassette.domain.repositories.DjSessionRepository
import fr.cassettelabs.cassette.domain.repositories.DjSettingsRepository
import fr.cassettelabs.cassette.domain.repositories.PlaybackRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

internal class DjSessionEngine(
    private val playbackRepository: PlaybackRepository,
    private val djSettingsRepository: DjSettingsRepository,
    private val candidateCatalogBuilder: CandidateCatalogBuilder,
    private val llmClient: LlmClient,
    private val lastFmClient: LastFmClient,
    private val logger: Logger,
    coroutineDispatchers: CoroutineDispatchers,
) : DjSessionRepository {
    private val scope = CoroutineScope(SupervisorJob() + coroutineDispatchers.io)
    private val refillMutex = Mutex()
    private val startMutex = Mutex()

    private val _sessionState = MutableStateFlow<DjSessionState>(DjSessionState.Idle)
    override val sessionState: StateFlow<DjSessionState> = _sessionState

    private var refillJob: Job? = null
    private var sessionId: String? = null
    private var vibePrompt: String? = null
    private var seedTrackId: String? = null
    private var consecutiveFailures = 0
    private var usedFallback = false
    private val playedThisSession = linkedSetOf<String>()

    init {
        // Watch queue size + playback context only. Do not include _sessionState here:
        // refill writes Active/Refilling and would cancel an in-flight collectLatest refill.
        refillJob =
            scope.launch {
                combine(
                    playbackRepository.playbackQueue.map { it.size }.distinctUntilChanged(),
                    playbackRepository.playbackContext.map { it?.type }.distinctUntilChanged(),
                ) { queueSize, contextType ->
                    queueSize to contextType
                }.collect { (queueSize, contextType) ->
                    val state = _sessionState.value
                    val sessionLooksActive =
                        state is DjSessionState.Active ||
                            state is DjSessionState.Refilling ||
                            state is DjSessionState.Starting
                    if (!sessionLooksActive) return@collect

                    if (contextType != null && contextType != PlaybackContextType.Dj) {
                        // User started album/playlist/track play — end DJ session cleanly.
                        stopSession()
                        return@collect
                    }

                    if (contextType != PlaybackContextType.Dj) return@collect
                    if (queueSize >= REFILL_THRESHOLD) return@collect
                    if (state is DjSessionState.Starting) return@collect
                    refillUpcoming()
                }
            }
    }

    override suspend fun startSession(
        seedTrack: Track?,
        vibePrompt: String?,
    ) {
        startMutex.withLock {
            val settings = djSettingsRepository.getSettings()
            if (!settings.isLlmConfigured) {
                _sessionState.value = DjSessionState.Error("Configure an LLM API key in Settings → LLM DJ")
                return
            }

            _sessionState.value = DjSessionState.Starting
            consecutiveFailures = 0
            usedFallback = false
            playedThisSession.clear()

            val newSessionId = "dj-${currentTimeMillis()}-${Random.nextInt(1000, 9999)}"
            sessionId = newSessionId
            this.vibePrompt = vibePrompt?.takeIf { it.isNotBlank() }
            seedTrackId = seedTrack?.id

            try {
                val taste = loadTaste(settings)
                ensureSessionStillStarting(newSessionId)

                val exclude = buildExcludeIds(seedTrack)
                val candidates =
                    candidateCatalogBuilder.buildCandidates(
                        seedTrack = seedTrack,
                        excludeIds = exclude,
                        tasteProfile = taste,
                    )
                ensureSessionStillStarting(newSessionId)

                val picked =
                    pickTracks(
                        settings = settings,
                        candidates = candidates,
                        currentTrack = seedTrack,
                        taste = taste,
                        pickCount = INITIAL_PICK_COUNT,
                    )
                ensureSessionStillStarting(newSessionId)

                val seed = seedTrack ?: picked.firstOrNull()
                if (seed == null) {
                    if (sessionId == newSessionId) {
                        _sessionState.value = DjSessionState.Error("No tracks available to start DJ")
                    }
                    return
                }

                val upcoming = picked.filter { it.id != seed.id }
                playbackRepository.play(
                    currentTrack = seed,
                    contextTracks = emptyList(),
                    context = PlaybackContext(type = PlaybackContextType.Dj, id = newSessionId),
                )
                ensureSessionStillStarting(newSessionId)

                if (upcoming.isNotEmpty()) {
                    playbackRepository.enqueueUpcoming(upcoming)
                }

                playedThisSession += seed.id
                upcoming.forEach { playedThisSession += it.id }

                if (sessionId != newSessionId) return
                _sessionState.value =
                    DjSessionState.Active(
                        sessionId = newSessionId,
                        vibePrompt = this.vibePrompt,
                        seedTrackId = seed.id,
                    )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: SessionAbortedException) {
                // stopSession() won the race — leave Stopped/Idle as set by stop.
                logger.w("DJ start aborted: ${exception.message}")
            } catch (exception: Exception) {
                if (sessionId == newSessionId) {
                    logger.w("Unable to start DJ session: ${exception.message}")
                    _sessionState.value = DjSessionState.Error(exception.message ?: "Unable to start DJ")
                }
            }
        }
    }

    override suspend fun stopSession() {
        sessionId = null
        vibePrompt = null
        seedTrackId = null
        consecutiveFailures = 0
        usedFallback = false
        playedThisSession.clear()
        _sessionState.value = DjSessionState.Stopped
    }

    override suspend fun testLlmConnection(): Result<Unit> =
        runCatching {
            llmClient.testConnection(djSettingsRepository.getSettings())
        }

    override suspend fun testLastFmConnection(): Result<Unit> =
        runCatching {
            lastFmClient.testConnection(djSettingsRepository.getSettings())
        }

    private suspend fun refillUpcoming() {
        refillMutex.withLock {
            val currentState = _sessionState.value
            val activeSessionId =
                when (currentState) {
                    is DjSessionState.Active -> currentState.sessionId
                    is DjSessionState.Refilling -> currentState.sessionId
                    else -> return
                }
            if (activeSessionId != sessionId) return
            if (playbackRepository.playbackContext.first()?.type != PlaybackContextType.Dj) return
            if (playbackRepository.upcomingCount() >= REFILL_THRESHOLD) return

            _sessionState.value =
                DjSessionState.Refilling(
                    sessionId = activeSessionId,
                    vibePrompt = vibePrompt,
                    seedTrackId = seedTrackId,
                )

            val settings = djSettingsRepository.getSettings()
            try {
                val currentTrack = playbackRepository.currentTrack.first()
                val queue = playbackRepository.playbackQueue.first()
                val exclude = buildExcludeIds(currentTrack) + queue.map { it.id }
                val taste = loadTaste(settings)
                if (activeSessionId != sessionId) return

                val candidates =
                    candidateCatalogBuilder.buildCandidates(
                        seedTrack = currentTrack,
                        excludeIds = exclude,
                        tasteProfile = taste,
                    )
                if (activeSessionId != sessionId) return

                val picked =
                    pickTracks(
                        settings = settings,
                        candidates = candidates,
                        currentTrack = currentTrack,
                        taste = taste,
                        pickCount = REFILL_PICK_COUNT,
                    )
                if (activeSessionId != sessionId) return

                if (picked.isNotEmpty()) {
                    playbackRepository.enqueueUpcoming(picked)
                    picked.forEach { playedThisSession += it.id }
                }
                consecutiveFailures = 0
                if (activeSessionId != sessionId) return
                _sessionState.value =
                    DjSessionState.Active(
                        sessionId = activeSessionId,
                        vibePrompt = vibePrompt,
                        seedTrackId = seedTrackId,
                    )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                if (activeSessionId != sessionId) return
                consecutiveFailures += 1
                logger.w("DJ refill failed ($consecutiveFailures): ${exception.message}")
                if (!usedFallback) {
                    usedFallback = true
                    val queue = playbackRepository.playbackQueue.first()
                    val currentTrack = playbackRepository.currentTrack.first()
                    val fallback =
                        candidateCatalogBuilder.getRandomFallback(
                            excludeIds = buildExcludeIds(currentTrack) + queue.map { it.id },
                            count = REFILL_PICK_COUNT,
                        )
                    if (fallback.isNotEmpty() && activeSessionId == sessionId) {
                        playbackRepository.enqueueUpcoming(fallback)
                        fallback.forEach { playedThisSession += it.id }
                    }
                    if (activeSessionId != sessionId) return
                    _sessionState.value =
                        DjSessionState.Active(
                            sessionId = activeSessionId,
                            vibePrompt = vibePrompt,
                            seedTrackId = seedTrackId,
                            statusMessage = "LLM refill failed; using random songs once",
                        )
                } else if (consecutiveFailures >= MAX_FAILURES) {
                    _sessionState.value =
                        DjSessionState.Error(
                            message = exception.message ?: "DJ refill failed repeatedly",
                            sessionId = activeSessionId,
                        )
                } else {
                    _sessionState.value =
                        DjSessionState.Active(
                            sessionId = activeSessionId,
                            vibePrompt = vibePrompt,
                            seedTrackId = seedTrackId,
                            statusMessage = exception.message,
                        )
                }
            }
        }
    }

    private fun ensureSessionStillStarting(expectedSessionId: String) {
        if (sessionId != expectedSessionId) {
            throw SessionAbortedException("DJ session $expectedSessionId was stopped")
        }
    }

    private suspend fun pickTracks(
        settings: DjSettings,
        candidates: List<Track>,
        currentTrack: Track?,
        taste: LastFmTasteProfile?,
        pickCount: Int,
    ): List<Track> {
        if (candidates.isEmpty()) return emptyList()
        val response =
            llmClient.pickTrackIds(
                settings = settings,
                candidates = candidates,
                currentTrack = currentTrack,
                recentTracks = emptyList(),
                vibePrompt = vibePrompt,
                tasteProfile = taste,
                pickCount = pickCount,
            )
        return DjTrackIdFilter.filterValidTracks(
            requestedIds = response.trackIds,
            candidates = candidates,
            pickCount = pickCount,
        )
    }

    private suspend fun loadTaste(settings: DjSettings): LastFmTasteProfile? {
        if (!settings.isLastFmConfigured) return null
        return runCatching { lastFmClient.fetchTasteProfile(settings) }
            .onFailure { logger.w("Unable to load Last.fm taste: ${it.message}") }
            .getOrNull()
    }

    private fun buildExcludeIds(seedTrack: Track?): Set<String> =
        buildSet {
            addAll(playedThisSession)
            seedTrack?.id?.let(::add)
        }

    private class SessionAbortedException(
        message: String,
    ) : Exception(message)

    private companion object {
        const val REFILL_THRESHOLD = 3
        const val INITIAL_PICK_COUNT = 8
        const val REFILL_PICK_COUNT = 5
        const val MAX_FAILURES = 3
    }
}
