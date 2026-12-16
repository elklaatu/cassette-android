package fr.cassettelabs.cassette.domain.models

sealed interface DjSessionState {
    data object Idle : DjSessionState

    data object Starting : DjSessionState

    data class Active(
        val sessionId: String,
        val vibePrompt: String?,
        val seedTrackId: String?,
        val statusMessage: String? = null,
    ) : DjSessionState

    data class Refilling(
        val sessionId: String,
        val vibePrompt: String?,
        val seedTrackId: String?,
    ) : DjSessionState

    data class Error(
        val message: String,
        val sessionId: String? = null,
    ) : DjSessionState

    data object Stopped : DjSessionState
}
