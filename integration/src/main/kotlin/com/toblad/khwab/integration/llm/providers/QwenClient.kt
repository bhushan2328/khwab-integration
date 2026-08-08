package com.toblad.khwab.integration.llm.providers

import com.toblad.khwab.integration.llm.LLMClient
import com.toblad.khwab.integration.llm.LLMRequest
import com.toblad.khwab.integration.llm.LLMResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.Closeable

/**
 * Qwen (Alibaba DashScope) implementation of [LLMClient].
 *
 * Uses the OpenAI-compatible Chat Completions endpoint:
 *   POST https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions
 *
 * No API key is required from the user — the key is embedded at build time.
 * Free tier: 1 million tokens/month with no credit card.
 */
class QwenClient(
    private val config: QwenConfig
) : LLMClient, Closeable {

    private val http = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                encodeDefaults = true
            })
        }
    }

    // ── Request / Response DTOs ───────────────────────────────────────────────

    @Serializable
    private data class ChatRequest(
        val model: String,
        val messages: List<Message>,
        @SerialName("max_tokens") val maxTokens: Int,
        val temperature: Double
    )

    @Serializable
    private data class Message(
        val role: String,
        val content: String
    )

    @Serializable
    private data class ChatResponse(
        val id: String? = null,
        val model: String? = null,
        val choices: List<Choice> = emptyList()
    )

    @Serializable
    private data class Choice(
        val index: Int = 0,
        val message: Message? = null,
        @SerialName("finish_reason") val finishReason: String? = null
    )

    // ── LLMClient ─────────────────────────────────────────────────────────────

    override suspend fun generate(request: LLMRequest): LLMResponse? {
        return try {
            val response = http.post(
                "${config.baseUrl}/v1/chat/completions"
            ) {
                contentType(ContentType.Application.Json)
                header(HttpHeaders.Authorization, "Bearer ${config.apiKey}")
                setBody(
                    ChatRequest(
                        model       = request.model,
                        messages    = listOf(
                            Message(role = "system", content = "You are Khwab, a helpful AI assistant. Answer concisely and accurately."),
                            Message(role = "user",   content = request.prompt)
                        ),
                        maxTokens   = request.maxTokens,
                        temperature = request.temperature
                    )
                )
            }.body<ChatResponse>()

            val text = response.choices
                .firstOrNull()
                ?.message
                ?.content
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: return null

            LLMResponse(
                text    = text,
                model   = response.model ?: request.model,
                success = true
            )

        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun close() {
        http.close()
    }
}
