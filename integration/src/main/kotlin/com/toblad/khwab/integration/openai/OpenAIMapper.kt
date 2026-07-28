package com.toblad.khwab.integration.openai

import com.toblad.khwab.core.knowledge.KnowledgeRecord
import com.toblad.khwab.core.knowledge.KnowledgeType

/**
 * Maps OpenAI models into Khwab domain models.
 */
class OpenAIMapper {

    /**
     * Converts an OpenAI response into a KnowledgeRecord.
     *
     * Returns null if the response was unsuccessful or contained
     * no usable content.
     */
    fun toKnowledgeRecord(
        query: String,
        response: OpenAIResponse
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