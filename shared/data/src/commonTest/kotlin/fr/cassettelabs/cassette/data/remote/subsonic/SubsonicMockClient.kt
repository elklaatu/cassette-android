package fr.cassettelabs.cassette.data.remote.subsonic

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Builds an [HttpClient] that serves Subsonic JSON fixtures by REST path suffix.
 *
 * @param responses map of path fragment (e.g. `search3.view`) to raw JSON body
 */
internal fun createSubsonicMockHttpClient(
    responses: Map<String, String>,
    unmatchedStatus: HttpStatusCode = HttpStatusCode.NotFound,
): HttpClient {
    val engine =
        MockEngine { request ->
            val path = request.url.encodedPath
            val body =
                responses.entries
                    .firstOrNull { (key, _) -> path.endsWith(key) || path.contains("/$key") }
                    ?.value
            if (body == null) {
                respond(
                    content = """{"error":"unmatched fixture path: $path"}""",
                    status = unmatchedStatus,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            } else {
                respond(
                    content = body,
                    status = HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType, "application/json"),
                )
            }
        }

    return HttpClient(engine) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                },
            )
        }
    }
}
