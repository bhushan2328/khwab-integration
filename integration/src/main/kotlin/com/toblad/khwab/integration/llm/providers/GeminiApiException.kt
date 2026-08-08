package com.toblad.khwab.integration.llm.providers

class GeminiApiException(
    val statusCode: Int,
    val body: String
) : Exception("Gemini API error $statusCode")
