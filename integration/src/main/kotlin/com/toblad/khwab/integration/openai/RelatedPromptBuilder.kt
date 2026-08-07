package com.toblad.khwab.integration.openai

/**
 * Builds a set of prompts for enriched knowledge acquisition.
 *
 * For each user query, three prompts are generated:
 *   1. [buildPrimary]  — direct answer to the question.
 *   2. [buildContext]  — broader background and context.
 *   3. [buildRelated]  — related facts useful for a personal assistant.
 *
 * All three are typically sent in parallel by the knowledge acquisition worker.
 * The results are stored as separate TemporaryKnowledgeRecord entries.
 */
class RelatedPromptBuilder {

    data class PromptSet(
        val primaryPrompt: String,
        val contextPrompt: String,
        val relatedPrompt: String
    )

    fun buildSet(query: String): PromptSet = PromptSet(
        primaryPrompt = buildPrimary(query),
        contextPrompt = buildContext(query),
        relatedPrompt = buildRelated(query)
    )

    fun buildPrimary(query: String): String = """
You are Khwab's knowledge engine.

Answer the user's question accurately and concisely.

If you are unsure, say that you don't know rather than inventing information.

User Question:
$query
""".trimIndent()

    fun buildContext(query: String): String = """
You are Khwab's knowledge engine.

Provide a concise background and context explanation for the following topic.
Keep it to 2–3 sentences. Do not repeat the direct answer — focus on context.

Topic:
$query
""".trimIndent()

    fun buildRelated(query: String): String = """
You are Khwab's knowledge engine.

List 3–5 concise related facts about the following topic that would be useful
for a personal assistant to remember. Format as a numbered list.

Topic:
$query
""".trimIndent()
}
