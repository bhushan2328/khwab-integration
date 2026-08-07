package com.toblad.khwab.integration.openai

/**
 * Builds a set of prompts for enriched knowledge acquisition.
 *
 * Accepts optional [memoryContext] drawn from the user's permanent/temporary
 * memory so answers are personalised when relevant facts are already known.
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

    fun buildSet(query: String, memoryContext: String = ""): PromptSet = PromptSet(
        primaryPrompt = buildPrimary(query, memoryContext),
        contextPrompt = buildContext(query, memoryContext),
        relatedPrompt = buildRelated(query)
    )

    fun buildPrimary(query: String, memoryContext: String = ""): String {
        val contextBlock = if (memoryContext.isNotBlank()) {
            "\n\nRelevant context already known about this user:\n$memoryContext\n"
        } else ""
        return """
You are Khwab, a smart personal AI assistant.$contextBlock

Answer the user's question accurately and helpfully.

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
        val contextBlock = if (memoryContext.isNotBlank()) {
            "\n\nRelevant context already known:\n$memoryContext\n"
        } else ""
        return """
You are Khwab, a smart personal AI assistant.$contextBlock

Provide a concise background and context explanation for the following topic.
Keep it to 2–3 sentences. Do not repeat the direct answer — focus on context.

Topic:
$query
""".trimIndent()
    }

    fun buildRelated(query: String): String = """
You are Khwab, a smart personal AI assistant.

List 3–5 concise related facts about the following topic that would be useful
for a personal assistant to remember. Format as a numbered list.

Topic:
$query
""".trimIndent()
}
