package com.toblad.khwab.integration.api.request

/**
 * Represents a request sent from the Android app
 * to the Khwab integration layer.
 */
data class IntegrationRequest(

    /**
     * Original user input.
     */
    val input: String
)
