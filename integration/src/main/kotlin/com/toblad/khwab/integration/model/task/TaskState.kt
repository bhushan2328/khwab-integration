package com.toblad.khwab.integration.model.task

import com.toblad.khwab.integration.model.screen.ScreenSnapshot

/**
 * Tracks the live state of an in-progress multi-step task.
 *
 * Passed from the Android layer back to Core after each execution step so Core
 * can reason against the freshly observed screen rather than the initial snapshot.
 *
 * Lives in the integration layer — it is a communication contract, not core intelligence.
 */
data class TaskState(

    /**
     * The original user goal (raw utterance text).
     * Stable for the lifetime of the task.
     */
    val originalGoal: String,

    /**
     * Short descriptions of steps already completed, in execution order.
     * Used by Core to avoid re-doing completed work.
     *
     * Example: ["Opened Chrome", "Clicked search field"]
     */
    val completedActions: List<String> = emptyList(),

    /**
     * The most recently executed action (action name string, e.g. "OPEN_APP").
     */
    val lastAction: String? = null,

    /**
     * Whether the last action succeeded.
     */
    val lastActionSucceeded: Boolean = true,

    /**
     * The fresh accessibility tree snapshot captured after the last action settled.
     * Core will use this as the current screen context for replanning.
     */
    val currentScreen: ScreenSnapshot? = null,

    /**
     * Current foreground Android package (e.g. "com.android.chrome").
     */
    val currentPackage: String? = null,

    /**
     * Current active window title.
     */
    val currentWindowTitle: String? = null,

    /**
     * How many consecutive replanning iterations have occurred for the current step.
     * Bounded by [MAX_RETRIES] to prevent infinite loops.
     */
    val retryCount: Int = 0,

    /**
     * Total number of steps executed so far (regardless of success).
     */
    val totalStepsExecuted: Int = 0
) {

    companion object {
        /** Maximum replanning retries before the task is aborted. */
        const val MAX_RETRIES = 4

        /** Maximum total steps in a single dynamic task (safety cap). */
        const val MAX_TOTAL_STEPS = 20
    }

    /** True when the task has exceeded its safety caps. */
    fun isOverLimit(): Boolean =
        retryCount >= MAX_RETRIES || totalStepsExecuted >= MAX_TOTAL_STEPS
}
