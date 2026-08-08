package com.toblad.khwab.integration.api.request

import com.toblad.khwab.integration.model.screen.ScreenSnapshot

/**
 * Represents a request sent from the Android app
 * to the Khwab integration layer.
 */
data class IntegrationRequest(

    /**
     * Original user input.
     */
    val input: String,

    /**
     * Optional snapshot of the accessibility tree for the currently-active window.
     *
     * Present when KhwabAccessibilityService is enabled and the user speaks a command
     * while another app is in the foreground. Null when accessibility is not available
     * or when no screen context is relevant (e.g. a pure memory/conversational command).
     *
     * khwab-core uses this to understand what is on screen and produce precise
     * UI-interaction plan steps (CLICK, SCROLL, TYPE_TEXT, READ_SCREEN, etc.).
     */
    val screenContext: ScreenSnapshot? = null
)
