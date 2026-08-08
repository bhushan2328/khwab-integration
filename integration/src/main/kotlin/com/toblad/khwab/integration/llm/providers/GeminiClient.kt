package com.toblad.khwab.integration.llm.providers

import com.toblad.khwab.integration.llm.LLMClient
import com.toblad.khwab.integration.llm.LLMRequest
import com.toblad.khwab.integration.llm.LLMResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.Closeable

/**
 * Google Gemini implementation of [LLMClient].
 *
 * Calls:
 *   POST https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={apiKey}
 *
 * On HTTP error, throws [GeminiApiException] so [FallbackLLMClient] can decide whether to fall back.
 */
class GeminiClient(
    private val config: GeminiConfig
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
    private data class GenerateContentRequest(
        val contents: List<Content>,
        @SerialName("systemInstruction") val systemInstruction: Content? = null,
        @SerialName("generationConfig") val generationConfig: GenerationConfig? = null
    )

    @Serializable
    private data class GenerationConfig(
        @SerialName("maxOutputTokens") val maxOutputTokens: Int = 1024,
        val temperature: Double = 0.4
    )

    @Serializable
    private data class Content(
        val parts: List<Part>,
        val role: String? = null
    )

    @Serializable
    private data class Part(
        val text: String
    )

    @Serializable
    private data class GenerateContentResponse(
        val candidates: List<Candidate> = emptyList()
    )

    @Serializable
    private data class Candidate(
        val content: CandidateContent? = null,
        @SerialName("finishReason") val finishReason: String? = null
    )

    @Serializable
    private data class CandidateContent(
        val parts: List<Part> = emptyList()
    )

    // ── LLMClient ─────────────────────────────────────────────────────────────

    override suspend fun generate(request: LLMRequest): LLMResponse? {
        val url = "${config.baseUrl}/v1beta/models/${config.model}:generateContent?key=${config.apiKey}"

        val httpResponse = http.post(url) {
            contentType(ContentType.Application.Json)
            setBody(
                GenerateContentRequest(
                    contents = listOf(
                        Content(
                            parts = listOf(Part(text = request.prompt)),
                            role = "user"
                        )
                    ),
                    generationConfig = GenerationConfig(
                        maxOutputTokens = maxOf(request.maxTokens, 1024),
                        temperature = request.temperature
                    )
                )
            )
        }

        if (!httpResponse.status.isSuccess()) {
            val errorBody = httpResponse.bodyAsText()
            throw GeminiApiException(httpResponse.status.value, errorBody)
        }

        val response = httpResponse.body<GenerateContentResponse>()

        val text = response.candidates
            .firstOrNull()
            ?.content
            ?.parts
            ?.firstOrNull()
            ?.text
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: return null

        return LLMResponse(
            text = text,
            model = config.model,
            success = true
        )
    }

    override fun close() {
        http.close()
    }
}
