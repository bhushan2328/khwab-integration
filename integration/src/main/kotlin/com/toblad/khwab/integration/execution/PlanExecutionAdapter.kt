package com.toblad.khwab.integration.execution

import com.toblad.khwab.core.model.Plan
import com.toblad.khwab.integration.model.execution.ExecutionPlan

/**
 * Converts a Core [Plan] into a list of Integration [ExecutionPlan]s.
 *
 * This adapter is the single source of truth for Core → Integration step mapping.
 * [DefaultCoreBridge] uses [adaptAll] so all plan steps are surfaced to the Android layer.
 */
object PlanExecutionAdapter {

    /**
     * Converts all steps in [plan] into a list of [ExecutionPlan]s.
     * Preserves step order so multi-step plans execute correctly.
     */
    fun adaptAll(plan: Plan): List<ExecutionPlan> =
        plan.steps.map { step ->
            ExecutionPlan(
                action                = step.action.name,
                target                = step.target.takeIf { it.isNotBlank() },
                parameters            = step.parameters,
                requiresScreenRefresh = step.requiresScreenRefresh
            )
        }

    /**
     * Convenience helper — returns the first step only.
     * Kept for callers that only need a single [ExecutionPlan].
     */
    fun adapt(plan: Plan): ExecutionPlan =
        adaptAll(plan).firstOrNull()
            ?: ExecutionPlan(action = "UNKNOWN", response = "No executable action found.")
}
