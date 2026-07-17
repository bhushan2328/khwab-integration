package com.toblad.khwab.integration.bridge.core

import com.toblad.khwab.core.brain.CognitiveCoordinator
import com.toblad.khwab.integration.bridge.core.CoreBridge
import com.toblad.khwab.integration.model.execution.ExecutionPlan
import com.toblad.khwab.integration.api.request.IntegrationRequest
import com.toblad.khwab.integration.api.response.IntegrationResponse

class DefaultCoreBridge : CoreBridge {

    private val coordinator = CognitiveCoordinator()

    override fun process(
        request: IntegrationRequest
    ): IntegrationResponse {

        return try {

            val result = coordinator.process(request.input)
            val plan = result.plan

            if (plan == null || plan.steps.isEmpty()) {
                IntegrationResponse(
                    success = false
                )
            } else {

                val step = plan.steps.first()

                IntegrationResponse(
                    success = true,
                    executionPlan = ExecutionPlan(
                        action = step.action.name,
                        target = step.target,
                        parameters = step.parameters
                    )
                )
            }

        } catch (e: Exception) {

            IntegrationResponse(
                success = false
            )
        }
    }
}
