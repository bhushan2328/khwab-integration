package com.toblad.khwab.integration.api

import com.toblad.khwab.integration.api.request.IntegrationRequest
import com.toblad.khwab.integration.api.response.IntegrationResponse

/**
 * Public SDK entry point for the Android application.
 *
 * The Android app communicates only through this interface.
 */
interface KhwabIntegration {

    /**
     * Initializes the integration layer.
     */
    fun initialize()

    /**
     * Processes a request from the Android application.
     */
    fun process(
        request: IntegrationRequest
    ): IntegrationResponse

    /**
     * Releases allocated resources.
     */
    fun shutdown()

    /**
     * Returns true if the integration layer is initialized.
     */
    fun isInitialized(): Boolean

    /**
     * Returns the last N conversation turns as (role, text) pairs.
     * Used by the voice path to pass history context to Gemini.
     * Returns an empty list if history is unavailable.
     */
    fun conversationHistory(): List<Pair<String, String>>
}
