package fr.cassettelabs.cassette.data.remote.llm

import fr.cassettelabs.cassette.domain.models.DjSettings
import fr.cassettelabs.cassette.domain.models.LastFmTasteProfile
import fr.cassettelabs.cassette.domain.models.Track
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json

internal class LlmClient(
    private val httpClient: HttpClient,
) {
    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    suspend fun testConnection(settings: DjSettings) {
        require(settings.isLlmConfigured) { "LLM settings are incomplete" }
        val response =
            httpClient.get("${settings.llmBaseUrl.trimEnd('/')}/models") {
                bearerAuth(settings.llmApiKey)
            }
        if (!response.status.isSuccess()) {
            val body = runCatching { response.bodyAsText() }.getOrNull().orEmpty()
            throw IllegalStateException("LLM connection failed (${response.status.value}): $body")
        }
    }

    suspend fun pickTrackIds(
        settings: DjSettings,
        candidates: List<Track>,
        currentTrack: Track?,
        recentTracks: List<Track>,
        vibePrompt: String?,
        tasteProfile: LastFmTasteProfile?,
        pickCount: Int,
    ): LlmDjPickResponse {
        require(settings.isLlmConfigured) { "LLM settings are incomplete" }
        require(candidates.isNotEmpty()) { "No candidate tracks available" }

        val candidateBlock =
            candidates.joinToString(separator = "\n") { track ->
                "${track.id} | ${track.title} — ${track.artist.orEmpty()} — ${track.albumName.orEmpty()}"
            }
        val systemPrompt =
            """
            You are a DJ for a self-hosted music library.
            Pick the next songs only from the provided candidate list.
            Return JSON with keys track_ids (array of string ids from the list) and reason (short string).
            Never invent ids. Prefer variety and good transitions.
            """.trimIndent()

        val userPrompt =
            buildString {
                appendLine("Pick up to $pickCount track ids.")
                vibePrompt?.takeIf { it.isNotBlank() }?.let {
                    appendLine("Vibe: $it")
                }
                currentTrack?.let {
                    appendLine("Now playing: ${it.title} — ${it.artist.orEmpty()} (${it.albumName.orEmpty()})")
                }
                if (recentTracks.isNotEmpty()) {
                    appendLine("Recently played:")
                    recentTracks.take(8).forEach { track ->
                        appendLine("- ${track.title} — ${track.artist.orEmpty()}")
                    }
                }
                tasteProfile?.let { profile ->
                    if (profile.topArtists.isNotEmpty()) {
                        appendLine("Last.fm top artists: ${profile.topArtists.take(10).joinToString()}")
                    }
                    if (profile.recentTrackLabels.isNotEmpty()) {
                        appendLine("Last.fm recent: ${profile.recentTrackLabels.take(8).joinToString()}")
                    }
                    if (profile.lovedTrackLabels.isNotEmpty()) {
                        appendLine("Last.fm loved: ${profile.lovedTrackLabels.take(8).joinToString()}")
                    }
                }
                appendLine("Candidates (id | title — artist — album):")
                append(candidateBlock)
            }

        val response =
            httpClient.post("${settings.llmBaseUrl.trimEnd('/')}/chat/completions") {
                bearerAuth(settings.llmApiKey)
                contentType(ContentType.Application.Json)
                setBody(
                    ChatCompletionRequest(
                        model = settings.llmModel,
                        messages =
                            listOf(
                                ChatMessage(role = "system", content = systemPrompt),
                                ChatMessage(role = "user", content = userPrompt),
                            ),
                    ),
                )
            }

        val bodyText = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("LLM pick failed (${response.status.value}): $bodyText")
        }

        val completion = json.decodeFromString<ChatCompletionResponse>(bodyText)
        completion.error?.message?.let { throw IllegalStateException(it) }
        val content =
            completion.choices.firstOrNull()?.message?.content
                ?: throw IllegalStateException("LLM returned no content")

        val cleaned = content.trim().removeSurrounding("```json").removeSurrounding("```").trim()
        return json.decodeFromString<LlmDjPickResponse>(cleaned)
    }
}
