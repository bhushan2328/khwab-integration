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
import com.toblad.khwab.integration.execution.PlanExecutionAdapter
import com.toblad.khwab.integration.llm.LLMClient
import com.toblad.khwab.integration.llm.LLMService
import com.toblad.khwab.integration.model.error.IntegrationError
import com.toblad.khwab.integration.model.execution.ExecutionPlan
import com.toblad.khwab.integration.model.metadata.IntegrationMetadata
import com.toblad.khwab.integration.llm.providers.OpenAIConfig
import com.toblad.khwab.integration.llm.providers.OpenAIKnowledgeProvider
import com.toblad.khwab.integration.llm.providers.PromptBuilder
import java.io.Closeable

/** Single source for the Gemini model name used across the integration layer. */
const val GEMINI_MODEL = "gemini-2.0-flash"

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
     * Optional LLM client (Gemini, OpenRouter, fallback, etc.).
     * When null, external knowledge acquisition is disabled.
     */
    private val llmClient: LLMClient? = null

) : CoreBridge {

    /**
     * Shared stateful components.
     */
    private val knowledgeEngine = KnowledgeEngine(
        memory = permanentMemory,
        externalProvider = llmClient?.let { client ->
            OpenAIKnowledgeProvider(
                llmService = LLMService(client),
                config = OpenAIConfig(apiKey = "", model = GEMINI_MODEL)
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
                coordinator.process(request.input, screenContext = request.screenContext)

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

            // Use PlanExecutionAdapter as the single source of step→plan conversion.
            val allPlans = cognitiveResult.plan?.let { PlanExecutionAdapter.adaptAll(it) }
                ?: emptyList()
            val firstPlan = allPlans.firstOrNull()

            /**
             * Determine if a background knowledge acquisition job is needed.
             * This happens when the reasoning engine finds insufficient local knowledge.
             */
            val requiresAcquisition =
                cognitiveResult.decision.decision == Decision.ACQUIRE_KNOWLEDGE

            /**
             * If the action is destructive, surface a confirmation prompt.
             */
            val requiresConfirmation =
                cognitiveResult.decision.decision == Decision.CONFIRM_REQUIRED
            val confirmationPrompt = if (requiresConfirmation) {
                "${cognitiveResult.decision.reason} Do you want me to continue?"
            } else null

            /**
             * If FORGET_LEARNED was executed, surface the target key in metadata
             * so the Android layer can delete from TemporaryKnowledgeStore.
             */
            val forgetLearnedKey =
                executionResult?.metadata?.get("forgetLearnedKey")

            IntegrationResponse(
                success = true,
                message = if (requiresConfirmation) confirmationPrompt else assistantResponse.text,
                executionPlan = if (requiresConfirmation) null else firstPlan,
                executionPlans = if (requiresConfirmation) emptyList() else allPlans,
                requiresAcquisition = requiresAcquisition,
                acquisitionQuery = if (requiresAcquisition) request.input else null,
                forgetLearnedKey = forgetLearnedKey,
                requiresConfirmation = requiresConfirmation,
                confirmationPrompt = confirmationPrompt,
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

    override fun shutdown() {
        (llmClient as? Closeable)?.close()
    }

    override fun conversationHistory(): List<Pair<String, String>> {
        // ConversationHistory stores only user utterances — there is no assistant
        // response interleaved in the list. Label every entry as "User" accurately
        // rather than guessing role by even/odd index.
        return coordinator.brain().conversationEngine.session.history
            .all()
            .takeLast(12)
            .map { text -> "User" to text }
    }
}

