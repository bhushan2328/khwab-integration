package com.toblad.khwab.integration.llm

/**
 * High-level service for interacting with a Large Language Model.
 *
 * This class coordinates request creation and response validation
 * while delegating communication to an LLMClient.
 */
class LLMService(

    private val client: LLMClient

) {

    /**
     * Generates a response for the supplied prompt.
     *
     * @param prompt Prompt to send to the language model.
     * @param model Model identifier.
     * @param maxTokens Maximum tokens to generate.
     * @param temperature Sampling temperature.
     *
     * @return Generated response, or null if generation failed.
     */
    suspend fun generate(
        prompt: String,
        model: String,
        maxTokens: Int = 512,
        temperature: Double = 0.2
    ): LLMResponse? {

        val request = LLMRequest(
            prompt = prompt,
            model = model,
            maxTokens = maxTokens,
            temperature = temperature
        )

        val response = client.generate(request)
            ?: return null

        if (!response.success) {
            return null
        }

        if (response.text.isBlank()) {
            return null
        }

        return response
    }
}