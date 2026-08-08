package com.toblad.khwab.integration.internal

import com.toblad.khwab.integration.api.KhwabIntegration
import com.toblad.khwab.integration.api.request.IntegrationRequest
import com.toblad.khwab.integration.api.response.IntegrationResponse
import com.toblad.khwab.integration.bridge.core.CoreBridge

/**
 * Default implementation of the Khwab Integration SDK.
 */
class DefaultKhwabIntegration(
    private val coreBridge: CoreBridge
) : KhwabIntegration {

    @Volatile
    private var initialized = false

    override fun initialize() {
        initialized = true
    }

    override fun process(
        request: IntegrationRequest
    ): IntegrationResponse {
        check(initialized) {
            "KhwabIntegration has not been initialized."
        }

        return coreBridge.process(request)
    }

    override fun shutdown() {
        coreBridge.shutdown()
        initialized = false
    }

    override fun isInitialized(): Boolean {
        return initialized
    }

    override fun conversationHistory(): List<Pair<String, String>> {
        return coreBridge.conversationHistory()
    }
}
