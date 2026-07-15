package com.toblad.khwab.integration.api.response

import com.toblad.khwab.integration.model.error.IntegrationError
import com.toblad.khwab.integration.model.execution.ExecutionPlan
import com.toblad.khwab.integration.model.metadata.IntegrationMetadata

/**
 * Public response returned by the Khwab Integration SDK.
 */
data class IntegrationResponse(

    /**
     * Indicates whether processing succeeded.
     */
    val success: Boolean,

    /**
     * Execution plan for the Android application.
     */
    val executionPlan: ExecutionPlan? = null,

    /**
     * Processing metadata.
     */
    val metadata: IntegrationMetadata? = null,

    /**
     * Error information if processing failed.
     */
    val error: IntegrationError? = null
)
