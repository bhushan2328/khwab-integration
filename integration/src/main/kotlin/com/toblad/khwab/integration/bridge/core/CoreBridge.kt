package com.toblad.khwab.integration.bridge.core

import com.toblad.khwab.integration.api.request.IntegrationRequest
import com.toblad.khwab.integration.api.response.IntegrationResponse
import com.toblad.khwab.integration.model.task.DynamicExecutionResponse
import com.toblad.khwab.integration.model.task.TaskState

/**
 * Bridge responsible for communication with khwab-core.
 *
 * This class contains no business logic.
 * It only forwards requests to khwab-core and returns responses.
 */
interface CoreBridge {

    /**
     * Sends a request to khwab-core.
     */
    fun process(
        request: IntegrationRequest
    ): IntegrationResponse

    /**
     * Replans the next action for an in-progress dynamic task.
     *
     * Called after each screen-changing execution step so Core can reason
     * against the freshly captured screen rather than the original snapshot.
     */
    fun replan(state: TaskState): DynamicExecutionResponse

    /**
     * Returns the last N conversation turns as (role, text) pairs.
     */
    fun conversationHistory(): List<Pair<String, String>>

    /**
     * Releases any resources held by this bridge (e.g. HTTP clients).
     * Must be called when the integration layer is shut down.
     */
    fun shutdown()
}
