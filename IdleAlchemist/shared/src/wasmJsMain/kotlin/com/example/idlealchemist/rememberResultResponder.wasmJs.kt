package com.example.idlealchemist

import androidx.compose.runtime.Composable

/**
 * Web: send the result back to the launcher.
 *
 * TODO (web, student): Day 34 slide 41. Open the launcher's callback URL with the result,
 * e.g. window.open("http://localhost:8081/#/callback?result=...", "_self").
 * Placeholder so the web build compiles; it does nothing yet.
 */
@Composable
actual fun rememberResultResponder(): (resultData: String) -> Unit = { resultData ->
    // TODO (web, student): send resultData to the launcher.
}
