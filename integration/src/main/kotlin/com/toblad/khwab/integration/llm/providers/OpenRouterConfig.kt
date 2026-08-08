package com.toblad.khwab.integration.llm.providers

data class OpenRouterConfig(
    val apiKey: String,
    val model: String = "openrouter/auto",
    val baseUrl: String = "https://openrouter.ai/api"
)
