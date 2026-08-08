package com.toblad.khwab.integration.model.screen

/**
 * Platform-independent snapshot of the accessibility tree for the currently-active window.
 *
 * Captured by the Android layer (AccessibilityTreeMapper) from AccessibilityNodeInfo
 * and passed through IntegrationRequest.screenContext to khwab-core.
 *
 * khwab-core never sees AccessibilityNodeInfo — only this class.
 */
data class ScreenSnapshot(

    /** Package name of the foreground application (e.g. "com.android.chrome"). */
    val packageName: String,

    /** Title of the active window, if available. */
    val windowTitle: String? = null,

    /** Top-level accessibility elements of the active window. */
    val rootElements: List<ScreenElement> = emptyList(),

    /** Epoch milliseconds when the snapshot was taken. */
    val timestamp: Long = System.currentTimeMillis()
) {
    /**
     * Flattens the entire element tree into a single list (breadth-first).
     * Useful for searches that don't need to traverse the hierarchy.
     */
    fun allElements(): List<ScreenElement> {
        val result = mutableListOf<ScreenElement>()
        val queue = ArrayDeque(rootElements)
        while (queue.isNotEmpty()) {
            val el = queue.removeFirst()
            result.add(el)
            queue.addAll(el.children)
        }
        return result
    }

    /**
     * Returns all visible text in reading order (depth-first) as a single string.
     */
    fun visibleText(): String =
        allElements()
            .mapNotNull { it.displayLabel }
            .filter { it.isNotBlank() }
            .joinToString("\n")
}
