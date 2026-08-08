package com.toblad.khwab.integration.llm.providers

import com.toblad.khwab.core.knowledge.KnowledgeRecord
import com.toblad.khwab.core.knowledge.KnowledgeSource
import com.toblad.khwab.core.knowledge.KnowledgeType
import com.toblad.khwab.core.knowledge.provider.KnowledgeProvider
import com.toblad.khwab.integration.llm.LLMService

/**
 * Knowledge provider backed by OpenAI.
 *
 * Builds a prompt, delegates generation to the LLM service,
 * and converts the result into a KnowledgeRecord with source=LEARNED.
 *
 * Note: Results from this provider are TEMPORARY knowledge.
 * They are saved to TemporaryKnowledgeRepository by KnowledgeEngine.answer()
 * and NEVER automatically promoted to permanent memory.
 */
class OpenAIKnowledgeProvider(

    private val llmService: LLMService,
    private val config: OpenAIConfig,
    private val promptBuilder: PromptBuilder = PromptBuilder()

) : KnowledgeProvider {

    override val priority: Int = 0

    override suspend fun answer(
        query: String
    ): KnowledgeRecord? {

        val prompt = promptBuilder.build(query)

        val response = llmService.generate(
            prompt = prompt,
            model = config.model
        ) ?: return null

        return KnowledgeRecord(
            key = query,
            value = response.text,
            type = KnowledgeType.FACT,
            source = KnowledgeSource.LEARNED,
            confidence = 0.75f
        )
    }
}
