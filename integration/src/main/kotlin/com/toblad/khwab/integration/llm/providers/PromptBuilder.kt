package com.toblad.khwab.integration.llm.providers

/**
 * Builds prompts for LLM knowledge queries.
 *
 * Accepts optional [memoryContext] — a short block of facts already known from
 * permanent/temporary memory — so the model can give more personalised answers.
 */
class PromptBuilder {

    fun build(
        query: String,
        memoryContext: String = ""
    ): String {
        val contextBlock = if (memoryContext.isNotBlank()) {
            "\n\nRelevant context already known:\n$memoryContext\n"
        } else ""

        return """
You are Khwab, a smart personal AI assistant.

Answer the user's question accurately and helpfully.$contextBlock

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
}
