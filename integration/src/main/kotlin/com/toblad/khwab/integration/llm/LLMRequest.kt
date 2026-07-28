package com.toblad.khwab.integration.llm

/**
 * Generic request sent to a Large Language Model.
 */
data class LLMRequest(

    /**
     * User prompt.
     */
    val prompt: String,

    /**
     * Model identifier.
     */
    val model: String,

    /**
     * Maximum tokens to generate.
     */
    val maxTokens: Int = 512,

    /**
     * Sampling temperature.
     */
    val temperature: Double = 0.2
)