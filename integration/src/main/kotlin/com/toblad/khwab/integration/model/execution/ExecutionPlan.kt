package com.toblad.khwab.integration.model.execution

/**
 * Represents an execution plan returned by the
 * Khwab Integration SDK.
 *
 * This model is independent of khwab-core.
 */
data class ExecutionPlan(

    /**
     * Primary action to perform.
     */
    val action: String,

    /**
     * Target of the action.
     */
    val target: String? = null,

    /**
     * Additional execution parameters.
     */
    val parameters: Map<String, String> = emptyMap()
)
