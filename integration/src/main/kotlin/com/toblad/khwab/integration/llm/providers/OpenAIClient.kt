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
 * OpenAI implementation of [LLMClient].
 *
 * Uses the OpenAI Responses API.
 */
class OpenAIClient(
    private val config: OpenAIConfig
) : LLMClient, Closeable {

    private val client = HttpClient(CIO) {

        install(ContentNegotiation) {

            json(
                Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    encodeDefaults = true
                    prettyPrint = false
                }
            )
        }
    }

    @Serializable
    private data class ResponsesRequest(

        val model: String,

        val input: String,

        @SerialName("max_output_tokens")
        val maxOutputTokens: Int
    )

    @Serializable
    private data class ResponsesResponse(

        val id: String? = null,

        val model: String? = null,

        val output: List<OutputItem> = emptyList()
    )

    @Serializable
    private data class OutputItem(

        val type: String? = null,

        val role: String? = null,

        val content: List<ContentItem> = emptyList()
    )

    @Serializable
    private data class ContentItem(

        val type: String? = null,

        val text: String? = null
    )

    override suspend fun generate(
        request: LLMRequest
    ): LLMResponse? {

        return try {

            val response = client.post(
                "${config.baseUrl}/v1/responses"
            ) {

                contentType(ContentType.Application.Json)

                header(
                    HttpHeaders.Authorization,
                    "Bearer ${config.apiKey}"
                )

                setBody(
                    ResponsesRequest(
                        model = request.model,
                        input = request.prompt,
                        maxOutputTokens = request.maxTokens
                    )
                )
            }.body<ResponsesResponse>()
            val text = extractText(response)
                ?: return null

            LLMResponse(
                text = text,
                model = response.model ?: request.model,
                success = true
            )

        } catch (exception: Exception) {

            exception.printStackTrace()

            null
        }
    }

    /**
     * Extracts generated text from a Responses API payload.
     */
    private fun extractText(
        response: ResponsesResponse
    ): String? {

        val builder = StringBuilder()

        response.output.forEach { output ->

            output.content.forEach { content ->

                if (
                    content.type == "output_text" ||
                    content.type == "text"
                ) {

                    val text = content.text
                        ?.trim()

                    if (!text.isNullOrBlank()) {

                        if (builder.isNotEmpty()) {
                            builder.append('\n')
                        }

                        builder.append(text)
                    }
                }
            }
        }

        return builder
            .toString()
            .trim()
            .takeIf { it.isNotBlank() }
    }

    /**
     * Releases the underlying HTTP client resources.
     */
    override fun close() {
        client.close()
    }
}
