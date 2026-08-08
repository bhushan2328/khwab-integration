package com.toblad.khwab.integration.llm.providers

class OpenRouterApiException(
    val statusCode: Int,
    val body: String
) : Exception("OpenRouter API error $statusCode")
