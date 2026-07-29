package com.toblad.khwab.integration.bridge.core

import com.toblad.khwab.core.brain.CognitiveCoordinator
import com.toblad.khwab.core.response.ResponseGenerator
import com.toblad.khwab.integration.api.request.IntegrationRequest
import com.toblad.khwab.integration.api.response.IntegrationResponse
import com.toblad.khwab.integration.model.error.IntegrationError
import com.toblad.khwab.integration.model.execution.ExecutionPlan
import com.toblad.khwab.integration.model.metadata.IntegrationMetadata

class DefaultCoreBridge : CoreBridge {

    private val coordinator = CognitiveCoordinator()

    private val responseGenerator = ResponseGenerator()

    override fun process(
        request: IntegrationRequest
    ): IntegrationResponse {

        val startTime = System.currentTimeMillis()

        return try {

            // Execute the cognitive pipeline exactly once.
            val cognitiveResult = coordinator.process(request.input)

            // Generate the user-facing response.
            val assistantResponse =
                responseGenerator.generate(cognitiveResult)

            val plan = cognitiveResult.plan

            IntegrationResponse(
                success = true,
                message = assistantResponse.text,
                executionPlan = plan?.steps
                    ?.firstOrNull()
                    ?.let { step ->
                        ExecutionPlan(
                            action = step.action.name,
                            target = step.target,
                            parameters = step.parameters
                        )
                    },
                metadata = IntegrationMetadata(
                    processingTimeMillis =
                        System.currentTimeMillis() - startTime,
                    timestamp = System.currentTimeMillis()
                )
            )

        } catch (e: Exception) {

            IntegrationResponse(
                success = false,
                error = IntegrationError(
                    code = "CORE_ERROR",
                    message = e.message ?: "Unknown error"
                ),
                metadata = IntegrationMetadata(
                    processingTimeMillis =
                        System.currentTimeMillis() - startTime,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}