package com.toblad.khwab.integration.model.execution

data class ExecutionPlan(

    val action: String,

    val target: String? = null,

    val parameters: Map<String, String> = emptyMap(),

    /**
     * Message to display or speak to the user.
     */
    val response: String? = null,

    /**
     * When true the Android executor must re-capture the accessibility tree
     * after this step before proceeding to the next.
     * Mirrors [com.toblad.khwab.core.model.PlanStep.requiresScreenRefresh].
     */
    val requiresScreenRefresh: Boolean = false
)