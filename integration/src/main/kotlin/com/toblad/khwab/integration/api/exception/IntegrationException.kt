package com.toblad.khwab.integration.api.exception

/**
 * Base exception for the Khwab Integration SDK.
 */
open class IntegrationException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)
