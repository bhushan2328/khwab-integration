package com.toblad.khwab.integration.openai

/**
 * Builds prompts for OpenAI knowledge queries.
 *
 * This class is intentionally independent of the OpenAI API.
 * Its only responsibility is constructing high-quality prompts.
 */
class PromptBuilder {

    fun build(
        query: String
    ): String {

        return """
You are Khwab's knowledge engine.

Answer the user's question accurately and concisely.

If you are unsure, say that you don't know rather than inventing information.

User Question:
$query
""".trimIndent()

    }
}