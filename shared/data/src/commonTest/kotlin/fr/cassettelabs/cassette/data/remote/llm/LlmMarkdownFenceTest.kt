package fr.cassettelabs.cassette.data.remote.llm

import kotlin.test.Test
import kotlin.test.assertEquals

class LlmMarkdownFenceTest {
    @Test
    fun stripMarkdownJsonFence_handlesJsonLanguageFence() {
        val raw =
            """
            ```json
            {"track_ids":["a","b"],"reason":"ok"}
            ```
            """.trimIndent()
        assertEquals(
            """{"track_ids":["a","b"],"reason":"ok"}""",
            LlmClient.stripMarkdownJsonFence(raw),
        )
    }

    @Test
    fun stripMarkdownJsonFence_handlesBareFence() {
        val raw =
            """
            ```
            {"track_ids":["a"]}
            ```
            """.trimIndent()
        assertEquals(
            """{"track_ids":["a"]}""",
            LlmClient.stripMarkdownJsonFence(raw),
        )
    }

    @Test
    fun stripMarkdownJsonFence_leavesPlainJson() {
        val raw = """{"track_ids":["a"],"reason":"plain"}"""
        assertEquals(raw, LlmClient.stripMarkdownJsonFence(raw))
    }
}
