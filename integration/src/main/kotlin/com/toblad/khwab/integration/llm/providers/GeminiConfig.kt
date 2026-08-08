package com.toblad.khwab.integration.llm.providers

data class GeminiConfig(
    val apiKey: String,
    val model: String = "gemini-2.0-flash",
    val baseUrl: String = "https://generativelanguage.googleapis.com"
)
