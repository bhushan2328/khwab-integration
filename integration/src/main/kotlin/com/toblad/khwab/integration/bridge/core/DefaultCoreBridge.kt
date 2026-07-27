package com.toblad.khwab.integration.bridge.core

import com.toblad.khwab.core.brain.CognitiveCoordinator
import com.toblad.khwab.integration.api.request.IntegrationRequest
import com.toblad.khwab.integration.api.response.IntegrationResponse
import com.toblad.khwab.integration.model.error.IntegrationError
import com.toblad.khwab.integration.model.execution.ExecutionPlan
import com.toblad.khwab.integration.model.metadata.IntegrationMetadata

class DefaultCoreBridge : CoreBridge {

    private val coordinator = CognitiveCoordinator()

    override fun process(
        request: IntegrationRequest
    ): IntegrationResponse {

        val startTime = System.currentTimeMillis()

        return try {

            val result = coordinator.process(request.input)
            val plan = result.plan

            if (plan == null || plan.steps.isEmpty()) {

                IntegrationResponse(
                    success = false,
                    error = IntegrationError(
                        code = "NO_PLAN",
                        message = "No executable plan generated."
                    ),
                    metadata = IntegrationMetadata(
                        processingTimeMillis = System.currentTimeMillis() - startTime,
                        timestamp = System.currentTimeMillis()
                    )
                )

            } else {

                val step = plan.steps.first()

                IntegrationResponse(
                    success = true,
                    executionPlan = ExecutionPlan(
                        action = step.action.name,
                        target = step.target,
                        parameters = step.parameters
                    ),
                    metadata = IntegrationMetadata(
                        processingTimeMillis = System.currentTimeMillis() - startTime,
                        timestamp = System.currentTimeMillis()
                    )
                )
            }

        } catch (e: Exception) {

            IntegrationResponse(
                success = false,
                error = IntegrationError(
                    code = "CORE_ERROR",
                    message = e.message ?: "Unknown error"
                ),
                metadata = IntegrationMetadata(
                    processingTimeMillis = System.currentTimeMillis() - startTime,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}
