package com.toblad.khwab.integration.llm.providers

import com.toblad.khwab.core.knowledge.KnowledgeRecord
import com.toblad.khwab.core.knowledge.KnowledgeType
import com.toblad.khwab.integration.llm.LLMResponse

/**
 * Maps LLM responses into Khwab domain models.
 */
class OpenAIMapper {

    /**
     * Converts an LLM response into a KnowledgeRecord.
     *
     * Returns null if the response was unsuccessful or contained
     * no usable content.
     */
    fun toKnowledgeRecord(
        query: String,
        response: LLMResponse
    ): KnowledgeRecord? {

        if (!response.success) {
            return null
        }

        val answer = response.text.trim()

        if (answer.isBlank()) {
            return null
        }

        return KnowledgeRecord(
            key = query,
            value = answer,
            type = KnowledgeType.FACT
        )
    }
}
