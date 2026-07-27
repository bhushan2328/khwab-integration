package com.toblad.khwab.integration.model.execution

data class ExecutionPlan(

    val action: String,

    val target: String? = null,

    val parameters: Map<String, String> = emptyMap(),

    /**
     * Message to display or speak to the user.
     */
    val response: String? = null
)