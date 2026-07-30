package com.toblad.khwab.integration.bridge.core

import com.toblad.khwab.core.brain.BrainV2
import com.toblad.khwab.core.brain.CognitiveCoordinator
import com.toblad.khwab.core.execution.CoreStepExecutor
import com.toblad.khwab.core.execution.ExecutionContext
import com.toblad.khwab.core.execution.ExecutionEngine
import com.toblad.khwab.core.execution.ExecutionResult
import com.toblad.khwab.core.knowledge.KnowledgeEngine
import com.toblad.khwab.core.response.ResponseGenerator
import com.toblad.khwab.integration.api.request.IntegrationRequest
import com.toblad.khwab.integration.api.response.IntegrationResponse
import com.toblad.khwab.integration.model.error.IntegrationError
import com.toblad.khwab.integration.model.execution.ExecutionPlan
import com.toblad.khwab.integration.model.metadata.IntegrationMetadata

class DefaultCoreBridge : CoreBridge {

    /**
     * Shared stateful components.
     */
    private val knowledgeEngine = KnowledgeEngine()

    private val brain = BrainV2(
        knowledgeEngine = knowledgeEngine
    )

    private val coordinator = CognitiveCoordinator(
        brain = brain
    )

    private val executionEngine = ExecutionEngine(
        CoreStepExecutor(
            knowledge = knowledgeEngine
        )
    )

    private val responseGenerator = ResponseGenerator()

    override fun process(
        request: IntegrationRequest
    ): IntegrationResponse {

        val startTime = System.currentTimeMillis()

        return try {

            val cognitiveResult =
                coordinator.process(request.input)

            /**
             * Execute the generated plan and keep the result.
             */
            val executionResult: ExecutionResult? =
                cognitiveResult.plan?.let { plan ->
                    executionEngine.execute(
                        ExecutionContext(
                            plan = plan
                        )
                    )
                }

            /**
             * Generate the final response using both
             * the cognitive and execution results.
             */
            val assistantResponse =
                responseGenerator.generate(
                    cognitive = cognitiveResult,
                    execution = executionResult
                )

            val firstStep =
                cognitiveResult.plan
                    ?.steps
                    ?.firstOrNull()

            IntegrationResponse(
                success = true,
                message = assistantResponse.text,
                executionPlan = firstStep?.let {
                    ExecutionPlan(
                        action = it.action.name,
                        target = it.target,
                        parameters = it.parameters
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