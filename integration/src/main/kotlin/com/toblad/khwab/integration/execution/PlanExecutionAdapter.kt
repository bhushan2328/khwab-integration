package com.toblad.khwab.integration.execution

import com.toblad.khwab.core.model.ActionType
import com.toblad.khwab.core.model.Plan
import com.toblad.khwab.integration.model.execution.ExecutionPlan

/**
 * Converts a Core Plan into an Integration ExecutionPlan.
 *
 * This adapter is the boundary between khwab-core
 * and platform-specific execution.
 */
object PlanExecutionAdapter {

    /**
     * Converts the first PlanStep into an ExecutionPlan.
     *
     * Future versions will support multi-step plans.
     */
    fun adapt(plan: Plan): ExecutionPlan {

        val step = plan.steps.firstOrNull()
            ?: return ExecutionPlan(
                action = "UNKNOWN",
                target = "",
                response = "No executable action found."
            )

        return when (step.action) {

            ActionType.OPEN_APP ->
                ExecutionPlan(
                    action = "OPEN_APP",
                    target = step.target
                )

            ActionType.CALL_CONTACT ->
                ExecutionPlan(
                    action = "CALL_CONTACT",
                    target = step.target
                )

            ActionType.SEND_MESSAGE ->
                ExecutionPlan(
                    action = "SEND_MESSAGE",
                    target = step.target
                )

            ActionType.PLAY_MEDIA ->
                ExecutionPlan(
                    action = "PLAY_MEDIA",
                    target = step.target
                )

            ActionType.SEARCH_WEB ->
                ExecutionPlan(
                    action = "SEARCH_WEB",
                    target = step.target
                )

            ActionType.CHANGE_SETTING ->
                ExecutionPlan(
                    action = "CHANGE_SETTING",
                    target = step.target
                )

            ActionType.GET_TIME ->
                ExecutionPlan(
                    action = "GET_TIME"
                )

            ActionType.GET_DATE ->
                ExecutionPlan(
                    action = "GET_DATE"
                )

            ActionType.REMEMBER ->
                ExecutionPlan(
                    action = "REMEMBER"
                )

            ActionType.RECALL ->
                ExecutionPlan(
                    action = "RECALL"
                )

            ActionType.FORGET ->
                ExecutionPlan(
                    action = "FORGET"
                )

            ActionType.REMEMBER_REPLACE ->
                ExecutionPlan(
                    action = "REMEMBER_REPLACE"
                )

            ActionType.REMEMBER_KEEP_BOTH ->
                ExecutionPlan(
                    action = "REMEMBER_KEEP_BOTH"
                )

            ActionType.DELETE_MEMORY ->
                ExecutionPlan(
                    action = "DELETE_MEMORY",
                    target = step.target
                )

            ActionType.ACTIVATE_AURA ->
                ExecutionPlan(
                    action = "ACTIVATE_AURA"
                )

            ActionType.DEACTIVATE_AURA ->
                ExecutionPlan(
                    action = "DEACTIVATE_AURA"
                )

            ActionType.TOGGLE_AURA ->
                ExecutionPlan(
                    action = "TOGGLE_AURA"
                )

            ActionType.REFRESH_AURA ->
                ExecutionPlan(
                    action = "REFRESH_AURA"
                )

            ActionType.PREVIEW_AURA_WEATHER ->
                ExecutionPlan(
                    action = "PREVIEW_AURA_WEATHER"
                )

            ActionType.REMEMBER_PERMANENT ->
                ExecutionPlan(
                    action = "REMEMBER_PERMANENT"
                )

            ActionType.FORGET_LEARNED ->
                ExecutionPlan(
                    action = "FORGET_LEARNED",
                    target = step.target
                )

            // ── Screen / UI interaction ───────────────────────────────────────

            ActionType.CLICK ->
                ExecutionPlan(
                    action = "CLICK",
                    target = step.target,
                    parameters = step.parameters
                )

            ActionType.LONG_CLICK ->
                ExecutionPlan(
                    action = "LONG_CLICK",
                    target = step.target,
                    parameters = step.parameters
                )

            ActionType.SCROLL ->
                ExecutionPlan(
                    action = "SCROLL",
                    target = step.target,
                    parameters = step.parameters   // contains "direction" → "up"/"down"
                )

            ActionType.TYPE_TEXT ->
                ExecutionPlan(
                    action = "TYPE_TEXT",
                    target = step.target,
                    parameters = step.parameters
                )

            ActionType.GO_BACK ->
                ExecutionPlan(action = "GO_BACK")

            ActionType.GO_HOME ->
                ExecutionPlan(action = "GO_HOME")

            ActionType.READ_SCREEN ->
                ExecutionPlan(action = "READ_SCREEN")

            ActionType.FIND_ELEMENT ->
                ExecutionPlan(
                    action = "FIND_ELEMENT",
                    target = step.target,
                    parameters = step.parameters
                )

            ActionType.FOCUS_ELEMENT ->
                ExecutionPlan(
                    action = "FOCUS_ELEMENT",
                    target = step.target,
                    parameters = step.parameters
                )

            ActionType.UNKNOWN ->
                ExecutionPlan(
                    action = "UNKNOWN",
                    response = "Unknown action."
                )
        }
    }
}