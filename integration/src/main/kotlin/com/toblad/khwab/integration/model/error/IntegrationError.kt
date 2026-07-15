package com.toblad.khwab.integration.model.error

/**
 * Represents an error returned by the
 * Khwab Integration SDK.
 */
data class IntegrationError(

    /**
     * Error code.
     */
    val code: String,

    /**
     * Human-readable message.
     */
    val message: String
)
