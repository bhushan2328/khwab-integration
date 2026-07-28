package com.toblad.khwab.integration.llm

/**
 * Generic response returned by a Large Language Model.
 */
data class LLMResponse(

    /**
     * Generated text.
     */
    val text: String,

    /**
     * Model that generated the response.
     */
    val model: String,

    /**
     * Whether generation succeeded.
     */
    val success: Boolean = true
)