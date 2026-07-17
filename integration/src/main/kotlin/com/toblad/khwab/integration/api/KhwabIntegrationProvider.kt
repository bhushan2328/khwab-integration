package com.toblad.khwab.integration.api

import com.toblad.khwab.integration.bridge.core.DefaultCoreBridge
import com.toblad.khwab.integration.internal.DefaultKhwabIntegration

object KhwabIntegrationProvider {

    fun create(): KhwabIntegration {
        return DefaultKhwabIntegration(
            DefaultCoreBridge()
        )
    }
}
