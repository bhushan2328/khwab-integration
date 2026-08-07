package com.toblad.khwab.integration.bridge.core

import com.toblad.khwab.core.brain.BrainV2
import com.toblad.khwab.core.brain.CognitiveCoordinator
import com.toblad.khwab.core.decision.Decision
import com.toblad.khwab.core.execution.CoreStepExecutor
import com.toblad.khwab.core.execution.ExecutionContext
import com.toblad.khwab.core.execution.ExecutionEngine
import com.toblad.khwab.core.execution.ExecutionResult
import com.toblad.khwab.core.knowledge.KnowledgeEngine
import com.toblad.khwab.core.knowledge.TemporaryKnowledgeRepository
import com.toblad.khwab.core.memory.permanent.PermanentMemory
import com.toblad.khwab.core.memory.permanent.internal.RamPermanentMemory
import com.toblad.khwab.core.response.ResponseGenerator
import com.toblad.khwab.integration.api.request.IntegrationRequest
import com.toblad.khwab.integration.api.response.IntegrationResponse
import com.toblad.khwab.integration.llm.LLMService
import com.toblad.khwab.integration.model.error.IntegrationError
import com.toblad.khwab.integration.model.execution.ExecutionPlan
import com.toblad.khwab.integration.model.metadata.IntegrationMetadata
import com.toblad.khwab.integration.openai.OpenAIClient
import com.toblad.khwab.integration.openai.OpenAIConfig
import com.toblad.khwab.integration.openai.OpenAIKnowledgeProvider
import com.toblad.khwab.integration.openai.PromptBuilder

class DefaultCoreBridge(

    /**
     * Persistent permanent memory.
     * Defaults to RAM-only (useful in tests; replaced by RoomPermanentMemory in Android).
     */
    private val permanentMemory: PermanentMemory = RamPermanentMemory(),

    /**
     * Optional ChatGPT-derived temporary knowledge store.
     * When null, background knowledge acquisition is disabled.
     */
    private val temporaryKnowledge: TemporaryKnowledgeRepository? = null,

    /**
     * Optional OpenAI config.
     * When null, external knowledge acquisition is disabled.
     */
    private val openAIConfig: OpenAIConfig? = null

) : CoreBridge {

    /** OpenAIClient lifecycle — closed on [shutdown] if created here. */
    private val openAIClient: OpenAIClient? = openAIConfig?.let { OpenAIClient(it) }

    /**
     * Shared stateful components.
     */
    private val knowledgeEngine = KnowledgeEngine(
        memory = permanentMemory,
        externalProvider = openAIClient?.let { client ->
            OpenAIKnowledgeProvider(
                llmService = LLMService(client),
                config = openAIConfig!!
            )
        },
        temporaryKnowledge = temporaryKnowledge
    )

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

            /**
             * Determine if a background knowledge acquisition job is needed.
             * This happens when the reasoning engine finds insufficient local knowledge.
             */
            val requiresAcquisition =
                cognitiveResult.decision.decision == Decision.ACQUIRE_KNOWLEDGE

            /**
             * If FORGET_LEARNED was executed, surface the target key in metadata
             * so the Android layer can delete from TemporaryKnowledgeStore.
             */
            val forgetLearnedKey =
                executionResult?.metadata?.get("forgetLearnedKey")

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
                requiresAcquisition = requiresAcquisition,
                acquisitionQuery = if (requiresAcquisition) request.input else null,
                forgetLearnedKey = forgetLearnedKey,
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

    fun shutdown() {
        openAIClient?.close()
    }
}
