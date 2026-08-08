package com.toblad.khwab.integration.llm.providers

import com.toblad.khwab.integration.llm.LLMClient
import com.toblad.khwab.integration.llm.LLMRequest
import com.toblad.khwab.integration.llm.LLMResponse
import java.io.Closeable
import java.util.logging.Logger

/**
 * [LLMClient] that tries [primary] first and falls back to [fallback] on transient errors.
 *
 * Fallback logic:
 * - [GeminiApiException] with status 429/403/503/500/502 → rate-limit or quota; try fallback
 * - [GeminiApiException] with status 401 → auth failure; do NOT fall back, return null
 * - Generic network/timeout [Exception] → try fallback
 * - If fallback also fails → return null
 */
class FallbackLLMClient(
    private val primary: LLMClient,
    private val fallback: LLMClient
) : LLMClient, Closeable {

    private val log = Logger.getLogger("FallbackLLMClient")

    override suspend fun generate(request: LLMRequest): LLMResponse? {
        return try {
            primary.generate(request)
        } catch (e: GeminiApiException) {
            when {
                e.statusCode == 401 -> {
                    log.warning("Gemini auth error — check GEMINI_API_KEY (status 401)")
                    null
                }
                e.statusCode in listOf(429, 403, 503, 500, 502) -> {
                    log.warning("Gemini quota/rate-limit (status ${e.statusCode}), trying OpenRouter")
                    tryFallback(request)
                }
                else -> {
                    log.warning("Gemini error (status ${e.statusCode}), trying OpenRouter")
                    tryFallback(request)
                }
            }
        } catch (e: OpenRouterApiException) {
            // Primary was OpenRouter and it returned an error — no further fallback.
            when {
                e.statusCode == 401 -> {
                    log.warning("OpenRouter auth error — check OPENROUTER_API_KEY (status 401)")
                    null
                }
                else -> {
                    log.warning("OpenRouter error (status ${e.statusCode}), both providers failed")
                    null
                }
            }
        } catch (e: Exception) {
            log.warning("Primary provider network error (${e.message}), trying fallback")
            tryFallback(request)
        }
    }

    private suspend fun tryFallback(request: LLMRequest): LLMResponse? {
        return try {
            fallback.generate(request)
        } catch (e: Exception) {
            log.severe("Both providers failed: ${e.message}")
            null
        }
    }

    override fun close() {
        (primary as? Closeable)?.close()
        (fallback as? Closeable)?.close()
    }
}
