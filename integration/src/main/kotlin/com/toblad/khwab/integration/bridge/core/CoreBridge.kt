package com.toblad.khwab.integration.bridge.core

import com.toblad.khwab.integration.api.request.IntegrationRequest
import com.toblad.khwab.integration.api.response.IntegrationResponse

/**
 * Bridge responsible for communication with khwab-core.
 *
 * This class contains no business logic.
 * It only forwards requests to khwab-core and returns responses.
 */
interface CoreBridge {

    /**
     * Sends a request to khwab-core.
     */
    fun process(
        request: IntegrationRequest
    ): IntegrationResponse

    /**
     * Returns the last N conversation turns as (role, text) pairs.
     */
    fun conversationHistory(): List<Pair<String, String>>

    /**
     * Releases any resources held by this bridge (e.g. HTTP clients).
     * Must be called when the integration layer is shut down.
     */
    fun shutdown()
}
