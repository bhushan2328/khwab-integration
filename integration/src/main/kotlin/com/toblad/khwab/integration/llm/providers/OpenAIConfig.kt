package com.toblad.khwab.integration.llm.providers

/**
 * Configuration for OpenAI integration.
 */
data class OpenAIConfig(

    /**
     * OpenAI API key.
     */
    val apiKey: String,

    /**
     * Model to use.
     */
    val model: String = DEFAULT_MODEL,

    /**
     * Base API URL.
     *
     * This should contain only the server root. The client is
     * responsible for appending the required API path (e.g. /v1/responses).
     */
    val baseUrl: String = DEFAULT_BASE_URL

) {

    companion object {

        const val DEFAULT_MODEL = "gpt-5"

        const val DEFAULT_BASE_URL = "https://api.openai.com"

    }
}
