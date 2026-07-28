package com.toblad.khwab.integration.openai

/**
 * Represents a request sent to the OpenAI client.
 *
 * This is an internal model used by the integration layer.
 * It is intentionally independent of the actual HTTP request format.
 */
data class OpenAIRequest(

    /**
     * The prompt to send to the language model.
     */
    val prompt: String,

    /**
     * The model identifier.
     */
    val model: String = DEFAULT_MODEL,

    /**
     * Maximum number of tokens to generate.
     */
    val maxTokens: Int = DEFAULT_MAX_TOKENS,

    /**
     * Controls randomness.
     */
    val temperature: Double = DEFAULT_TEMPERATURE

) {

    companion object {

        const val DEFAULT_MODEL = "gpt-5"

        const val DEFAULT_MAX_TOKENS = 512

        const val DEFAULT_TEMPERATURE = 0.2
    }
}