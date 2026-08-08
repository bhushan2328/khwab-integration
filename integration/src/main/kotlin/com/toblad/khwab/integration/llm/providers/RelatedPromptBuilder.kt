package com.toblad.khwab.integration.llm.providers

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Builds a set of prompts for enriched knowledge acquisition.
 *
 * Accepts optional [memoryContext] (facts from permanent/temporary memory)
 * and [conversationHistory] (last N turns) so answers are personalised and
 * multi-turn coherent.
 *
 * Every prompt includes the current date and time so Gemini always has
 * accurate temporal context (e.g. "what day is today?", "latest news").
 *
 * For each user query, three prompts are generated:
 *   1. [buildPrimary]  — direct answer to the question.
 *   2. [buildContext]  — broader background and context.
 *   3. [buildRelated]  — related facts useful for a personal assistant.
 */
class RelatedPromptBuilder {

    data class PromptSet(
        val primaryPrompt: String,
        val contextPrompt: String,
        val relatedPrompt: String
    )

    fun buildSet(
        query: String,
        memoryContext: String = "",
        conversationHistory: List<Pair<String, String>> = emptyList()
    ): PromptSet = PromptSet(
        primaryPrompt = buildPrimary(query, memoryContext, conversationHistory),
        contextPrompt = buildContext(query, memoryContext),
        relatedPrompt = buildRelated(query)
    )

    fun buildPrimary(
        query: String,
        memoryContext: String = "",
        conversationHistory: List<Pair<String, String>> = emptyList()
    ): String {
        val dateTime = currentDateTime()

        val memoryBlock = if (memoryContext.isNotBlank())
            "\n\nRelevant context already known about this user:\n$memoryContext\n"
        else ""

        val historyBlock = if (conversationHistory.isNotEmpty()) {
            val lines = conversationHistory.takeLast(6).joinToString("\n") { (role, msg) ->
                "$role: $msg"
            }
            "\n\nRecent conversation:\n$lines\n"
        } else ""

        return """
You are Khwab, a smart personal AI assistant.
Current date and time: $dateTime$memoryBlock$historyBlock

Answer the user's latest question accurately and helpfully.

Format your answer clearly:
- Use short paragraphs or bullet points where appropriate.
- Bold key terms using **term** markdown syntax.
- If listing steps or facts, use numbered or bulleted lists.
- Keep the answer focused and concise.

If you are unsure, say so honestly rather than inventing information.

User Question:
$query
""".trimIndent()
    }

    fun buildContext(query: String, memoryContext: String = ""): String {
        val dateTime = currentDateTime()
        val contextBlock = if (memoryContext.isNotBlank())
            "\n\nRelevant context already known:\n$memoryContext\n"
        else ""
        return """
You are Khwab, a smart personal AI assistant.
Current date and time: $dateTime$contextBlock

Provide a concise background and context explanation for the following topic.
Keep it to 2–3 sentences. Do not repeat the direct answer — focus on context.

Topic:
$query
""".trimIndent()
    }

    fun buildRelated(query: String): String {
        val dateTime = currentDateTime()
        return """
You are Khwab, a smart personal AI assistant.
Current date and time: $dateTime

List 3–5 concise related facts about the following topic that would be useful
for a personal assistant to remember. Format as a numbered list.

Topic:
$query
""".trimIndent()
    }

    private fun currentDateTime(): String =
        SimpleDateFormat("EEEE, d MMMM yyyy, HH:mm z", Locale.ENGLISH).format(Date())
}
