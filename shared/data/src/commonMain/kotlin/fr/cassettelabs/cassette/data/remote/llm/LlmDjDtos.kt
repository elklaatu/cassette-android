package fr.cassettelabs.cassette.data.remote.llm

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
internal data class ChatCompletionRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.7,
    @SerialName("response_format")
    val responseFormat: ResponseFormat? = ResponseFormat(type = "json_object"),
)

@Serializable
internal data class ChatMessage(
    val role: String,
    val content: String,
)

@Serializable
internal data class ResponseFormat(
    val type: String,
)

@Serializable
internal data class ChatCompletionResponse(
    val choices: List<ChatChoice> = emptyList(),
    val error: ChatError? = null,
)

@Serializable
internal data class ChatChoice(
    val message: ChatMessageContent? = null,
)

@Serializable
internal data class ChatMessageContent(
    val content: String? = null,
)

@Serializable
internal data class ChatError(
    val message: String? = null,
)

@Serializable
internal data class LlmDjPickResponse(
    @SerialName("track_ids")
    val trackIds: List<String> = emptyList(),
    val reason: String? = null,
)

@Serializable
internal data class ModelsListResponse(
    val data: List<JsonElement> = emptyList(),
    val error: ChatError? = null,
)
