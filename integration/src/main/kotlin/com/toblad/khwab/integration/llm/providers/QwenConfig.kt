package com.toblad.khwab.integration.llm.providers

/**
 * Configuration for Qwen (Alibaba DashScope) integration.
 *
 * Qwen uses an OpenAI-compatible API endpoint, so the existing
 * LLMService + Ktor client infrastructure works unchanged.
 *
 * Free tier: https://dashscope.aliyuncs.com — 1M tokens/month, no credit card.
 * Model tiers:
 *   qwen-turbo  — fastest, free
 *   qwen-plus   — smarter, free tier available
 *   qwen-max    — most capable, paid
 */
data class QwenConfig(

    val apiKey: String,

    val model: String = DEFAULT_MODEL,

    val baseUrl: String = DEFAULT_BASE_URL

) {
    companion object {
        const val DEFAULT_MODEL   = "qwen-turbo"
        const val DEFAULT_BASE_URL = "https://dashscope.aliyuncs.com/compatible-mode"
    }
}
