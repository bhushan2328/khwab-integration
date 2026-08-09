package com.toblad.khwab.integration.model.task

import com.toblad.khwab.integration.model.execution.ExecutionPlan

/**
 * Result returned by a single replanning cycle.
 *
 * After the Android layer executes [nextStep] and observes the new screen, it
 * creates a new [TaskState] and calls replan() again — or stops if [isComplete].
 */
data class DynamicExecutionResponse(

    /**
     * The single next action for the Android layer to execute.
     * Null when the task is complete or failed with no further action.
     */
    val nextStep: ExecutionPlan? = null,

    /**
     * True when Core has determined the original goal is achieved.
     */
    val isComplete: Boolean = false,

    /**
     * True when Core cannot proceed and the task should be abandoned.
     */
    val isFailed: Boolean = false,

    /**
     * True when the next step is destructive and requires explicit user confirmation
     * before being executed.  Mirrors the existing [IntegrationResponse.requiresConfirmation]
     * safety mechanism.
     */
    val requiresConfirmation: Boolean = false,

    /**
     * The ready-to-speak confirmation prompt.
     * Non-null when [requiresConfirmation] is true.
     */
    val confirmationPrompt: String? = null,

    /**
     * A human-readable summary of what Core decided — used for logging and TTS on completion.
     *
     * Examples:
     *   - "Chrome is now open."
     *   - "Searching for Python in Chrome."
     *   - "Task complete: search results for Python are visible."
     *   - "Could not find a search field on this screen."
     */
    val statusMessage: String? = null,

    /**
     * A description of the action that [nextStep] represents, suitable for
     * inclusion in the [TaskState.completedActions] list once it executes.
     *
     * Example: "Clicked the Chrome search bar"
     */
    val actionDescription: String? = null
)
