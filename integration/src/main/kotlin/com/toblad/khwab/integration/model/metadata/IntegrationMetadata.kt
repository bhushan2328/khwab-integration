package com.toblad.khwab.integration.model.metadata

/**
 * Metadata describing request processing.
 */
data class IntegrationMetadata(

    /**
     * Processing time in milliseconds.
     */
    val processingTimeMillis: Long,

    /**
     * Timestamp of the response.
     */
    val timestamp: Long
)
