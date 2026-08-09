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
import com.toblad.khwab.core.conversation.ConversationResponder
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
import com.toblad.khwab.integration.model.task.DynamicExecutionResponse
import com.toblad.khwab.integration.model.task.TaskState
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

    /**
     * Used to short-circuit [requiresAcquisition]: if the ConversationResponder
     * can already answer the input (greetings, farewells, small talk) there is
     * no need to kick off a Gemini acquisition job — the local response takes
     * priority in ResponseGenerator anyway, so launching acquisition would only
     * produce a meaningless "dreaming → not found" placeholder for the user.
     */
    private val conversationResponder = ConversationResponder()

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
             *
             * Skip acquisition entirely when ConversationResponder can already answer
             * (e.g. "hello", "bye", "thanks") — those inputs are classified as
             * IntentType.UNKNOWN by IntentParser and therefore hit the
             * KnowledgeConfidenceRule → ACQUIRE_KNOWLEDGE path, but the
             * ConversationResponder response in ResponseGenerator takes priority
             * and the Gemini job would only produce a "dreaming → not found" placeholder.
             */
            val conversationHandled =
                conversationResponder.respond(cognitiveResult.intent) != null
            val requiresAcquisition =
                cognitiveResult.decision.decision == Decision.ACQUIRE_KNOWLEDGE &&
                !conversationHandled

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

    override fun replan(state: TaskState): DynamicExecutionResponse {

        // Safety cap: if the task has exceeded limits, abort.
        if (state.isOverLimit()) {
            return DynamicExecutionResponse(
                isFailed = true,
                statusMessage = "Task exceeded the maximum number of steps or retries."
            )
        }

        return try {
            // Build a "remaining goal" input for Core.
            // We describe what has already been done so Core does not repeat it,
            // then state the original goal so it knows what's left.
            val remainingGoalText = buildRemainingGoalText(state)

            // Run the cognitive pipeline with the fresh screen as context.
            val cognitiveResult = coordinator.process(
                text = remainingGoalText,
                screenContext = state.currentScreen
            )

            // If Core decides confirmation is required, surface it.
            if (cognitiveResult.decision.decision == Decision.CONFIRM_REQUIRED) {
                val prompt = "${cognitiveResult.decision.reason} Do you want me to continue?"
                return DynamicExecutionResponse(
                    requiresConfirmation = true,
                    confirmationPrompt = prompt,
                    statusMessage = prompt
                )
            }

            // Extract the plan steps.
            val steps = cognitiveResult.plan?.steps ?: emptyList()

            if (steps.isEmpty()) {
                // No steps produced → Core believes the goal is complete.
                val response = responseGenerator.generate(
                    cognitive = cognitiveResult,
                    execution = null
                )
                return DynamicExecutionResponse(
                    isComplete = true,
                    statusMessage = response.text.takeIf { it.isNotBlank() }
                        ?: "Task complete."
                )
            }

            // Take only the first step — dynamic loop executes one step at a time.
            val firstStep = steps.first()
            val adaptedSteps = PlanExecutionAdapter.adaptAll(cognitiveResult.plan!!)
            val nextPlan = adaptedSteps.first()

            // Build a human-readable action description for TaskState.completedActions.
            val actionDesc = buildActionDescription(firstStep, state)

            DynamicExecutionResponse(
                nextStep = nextPlan,
                isComplete = false,
                statusMessage = "Executing: ${firstStep.action.name.lowercase().replace('_', ' ')}",
                actionDescription = actionDesc
            )

        } catch (e: Exception) {
            DynamicExecutionResponse(
                isFailed = true,
                statusMessage = "Replanning failed: ${e.message ?: "unknown error"}"
            )
        }
    }

    /**
     * Builds the "remaining goal" text that Core processes during replanning.
     *
     * Format: "[original goal]. Already done: [step1], [step2]. Current screen: [package]."
     *
     * This tells Core:
     * - What the user originally wanted (stable goal)
     * - What has already been completed (so it doesn't repeat actions)
     * - The current context (for disambiguation)
     */
    private fun buildRemainingGoalText(state: TaskState): String {
        val sb = StringBuilder()
        sb.append(state.originalGoal)

        if (state.completedActions.isNotEmpty()) {
            sb.append(". Already done: ")
            sb.append(state.completedActions.joinToString(", "))
        }

        if (!state.lastActionSucceeded && state.lastAction != null) {
            sb.append(". Note: the last action (${state.lastAction}) failed — retry or try a different approach")
        }

        state.currentPackage?.let { pkg ->
            val appName = pkg.substringAfterLast('.')
            sb.append(". Current app: $appName")
        }

        state.currentWindowTitle?.let { title ->
            if (title.isNotBlank()) sb.append(", window: $title")
        }

        return sb.toString()
    }

    /**
     * Builds a short human-readable description of an action for the completed-actions log.
     */
    private fun buildActionDescription(
        step: com.toblad.khwab.core.model.PlanStep,
        state: TaskState
    ): String {
        val actionName = step.action.name.lowercase().replace('_', ' ')
        return when {
            step.target.isNotBlank() -> "$actionName '${step.target}'"
            else -> actionName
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

