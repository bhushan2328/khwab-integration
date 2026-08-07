package com.toblad.khwab.integration.openai

import com.toblad.khwab.core.knowledge.KnowledgeRecord
import com.toblad.khwab.core.knowledge.KnowledgeSource
import com.toblad.khwab.core.knowledge.KnowledgeType
import com.toblad.khwab.integration.llm.LLMResponse

/**
 * Extracts structured [KnowledgeRecord] entries from raw LLM responses.
 *
 * Filters out responses that are:
 *   - blank or whitespace-only
 *   - pure apologies / "I don't know" responses
 *   - single-character or suspiciously short
 */
class LLMKnowledgeExtractor {

    companion object {
        private val USELESS_PATTERNS = listOf(
            "i don't know", "i dont know", "i'm not sure", "i am not sure",
            "i cannot", "i can't", "i'm unable", "i am unable",
            "no information", "no data", "sorry", "apologies",
            "i apologize", "i apologise"
        )
        private const val MIN_VALUE_LENGTH = 10
    }

    /**
     * Converts an LLM response into a [KnowledgeRecord], or null if the
     * response is not useful enough to store.
     *
     * @param query    The original query this response answers.
     * @param response The raw LLM response.
     * @param keySuffix Optional suffix appended to the key (e.g. "::context", "::related").
     */
    fun extract(
        query: String,
        response: LLMResponse,
        keySuffix: String = ""
    ): KnowledgeRecord? {
        if (!response.success) return null

        val value = response.text.trim()

        if (value.length < MIN_VALUE_LENGTH) return null

        val lowerValue = value.lowercase()
        if (USELESS_PATTERNS.any { lowerValue.startsWith(it) }) return null

        return KnowledgeRecord(
            key = "${query.trim().lowercase()}$keySuffix",
            value = value,
            type = KnowledgeType.FACT,
            source = KnowledgeSource.LEARNED,
            confidence = 0.75f
        )
    }
}
