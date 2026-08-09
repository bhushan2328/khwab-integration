package com.toblad.khwab.integration.api

import com.toblad.khwab.integration.api.request.IntegrationRequest
import com.toblad.khwab.integration.api.response.IntegrationResponse
import com.toblad.khwab.integration.model.task.DynamicExecutionResponse
import com.toblad.khwab.integration.model.task.TaskState

/**
 * Public SDK entry point for the Android application.
 *
 * The Android app communicates only through this interface.
 */
interface KhwabIntegration {

    /**
     * Initializes the integration layer.
     */
    fun initialize()

    /**
     * Processes a request from the Android application.
     *
     * Used for the initial request that starts a new goal.
     * For dynamic screen-aware replanning of subsequent steps,
     * use [replan] after each execution step that changes the screen.
     */
    fun process(
        request: IntegrationRequest
    ): IntegrationResponse

    /**
     * Replans the next action based on the current observed screen.
     *
     * Called by the Android execution loop after each step that triggers a screen
     * change.  Core receives the fresh screen snapshot and decides what single
     * action to perform next toward the original goal, or whether the goal is
     * already complete.
     *
     * This is the heart of the Observe → Reason → Act loop.
     *
     * @param state  Current task state including the fresh screen snapshot,
     *               completed actions, last action result, and retry count.
     * @return       The next [DynamicExecutionResponse] — either the next step to
     *               execute, a completion signal, a failure, or a confirmation request.
     */
    fun replan(state: TaskState): DynamicExecutionResponse

    /**
     * Releases allocated resources.
     */
    fun shutdown()

    /**
     * Returns true if the integration layer is initialized.
     */
    fun isInitialized(): Boolean

    /**
     * Returns the last N conversation turns as (role, text) pairs.
     * Used by the voice path to pass history context to Gemini.
     * Returns an empty list if history is unavailable.
     */
    fun conversationHistory(): List<Pair<String, String>>
}
