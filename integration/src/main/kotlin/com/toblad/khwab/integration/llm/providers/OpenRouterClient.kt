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
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.Closeable

/**
 * OpenRouter implementation of [LLMClient].
 *
 * Uses the OpenAI-compatible Chat Completions endpoint:
 *   POST https://openrouter.ai/api/v1/chat/completions
 */
class OpenRouterClient(
    private val config: OpenRouterConfig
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
        val httpResponse = http.post("${config.baseUrl}/v1/chat/completions") {
            contentType(ContentType.Application.Json)
            header(HttpHeaders.Authorization, "Bearer ${config.apiKey}")
            header("HTTP-Referer", "https://github.com/bhushan2328/khwab")
            header("X-Title", "Khwab")
            setBody(
                ChatRequest(
                    model = config.model,
                    messages = listOf(
                        Message(role = "user", content = request.prompt)
                    ),
                    maxTokens = request.maxTokens,
                    temperature = request.temperature
                )
            )
        }

        if (!httpResponse.status.isSuccess()) {
            val errorBody = httpResponse.bodyAsText()
            throw OpenRouterApiException(httpResponse.status.value, errorBody)
        }

        val response = httpResponse.body<ChatResponse>()

        val text = response.choices
            .firstOrNull()
            ?.message
            ?.content
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: return null

        return LLMResponse(
            text = text,
            model = response.model ?: config.model,
            success = true
        )
    }

    override fun close() {
        http.close()
    }
}
