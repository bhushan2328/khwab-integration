package com.toblad.khwab.integration.openai

/**
 * Represents the result returned by the OpenAI client.
 *
 * The client is responsible for mapping the provider-specific
 * response into this model.
 */
data class OpenAIResponse(

    /**
     * Generated response text.
     */
    val text: String,

    /**
     * Model used to generate the response.
     */
    val model: String,

    /**
     * Whether the request completed successfully.
     */
    val success: Boolean = true
)