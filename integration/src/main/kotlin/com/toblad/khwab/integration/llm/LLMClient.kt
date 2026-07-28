package com.toblad.khwab.integration.llm

/**
 * Generic client capable of communicating with
 * any Large Language Model provider.
 *
 * Implementations:
 * - OpenAIClient
 * - GeminiClient
 * - OllamaClient
 * - ClaudeClient
 */
interface LLMClient {

    /**
     * Sends a request to the language model.
     *
     * Returns null if generation fails.
     */
    suspend fun generate(
        request: LLMRequest
    ): LLMResponse?
}