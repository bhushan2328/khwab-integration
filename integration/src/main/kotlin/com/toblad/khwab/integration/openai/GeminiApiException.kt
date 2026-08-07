package com.toblad.khwab.integration.openai

class GeminiApiException(
    val statusCode: Int,
    val body: String
) : Exception("Gemini API error $statusCode")
