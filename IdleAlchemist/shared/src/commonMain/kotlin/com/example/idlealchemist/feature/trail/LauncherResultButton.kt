/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.trail

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.idlealchemist.rememberResultResponder

/** What the game sends back to a launcher app that asked for a result (Assignment 4). */
private const val LauncherResult = "Welcome wizard!"

/**
 * Sends a result back to the launcher app that opened the game and closes it (Assignment 4).
 * Shown on the trail only when the launcher's link asked for a result (`?sendResult=true`).
 */
@Composable
fun LauncherResultButton(modifier: Modifier = Modifier) {
    val sendResultAndClose = rememberResultResponder()
    Button(onClick = { sendResultAndClose(LauncherResult) }, modifier = modifier) {
        Text("Confirm & Return Result")
    }
}
