package com.toblad.khwab.integration.openai

data class GeminiConfig(
    val apiKey: String,
    val model: String = "gemini-2.0-flash",
    val baseUrl: String = "https://generativelanguage.googleapis.com"
)
