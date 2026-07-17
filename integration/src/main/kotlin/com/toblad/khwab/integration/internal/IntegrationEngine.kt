package com.toblad.khwab.integration.internal

import com.toblad.khwab.integration.api.request.IntegrationRequest
import com.toblad.khwab.integration.api.response.IntegrationResponse
import com.toblad.khwab.integration.bridge.core.CoreBridge

/**
 * Coordinates request processing between the public API
 * and khwab-core.
 */
class IntegrationEngine(
    private val coreBridge: CoreBridge
) {

    fun process(
        request: IntegrationRequest
    ): IntegrationResponse {

        return coreBridge.process(request)
    }
}
