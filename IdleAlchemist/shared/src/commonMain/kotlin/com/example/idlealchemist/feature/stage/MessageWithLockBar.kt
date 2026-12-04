/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.stage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.theme.ClickerTheme

/**
 * A pop-up's message plus, while its buttons are still locked, a short bar that fills up so the
 * player can see why the buttons don't respond yet.
 *
 * @param message What the pop-up says.
 * @param lockProgress From [rememberButtonLockProgress]; the bar hides once it reaches 1.
 */
@Composable
fun MessageWithLockBar(message: String, lockProgress: Float, modifier: Modifier = Modifier) {
    val c = ClickerTheme.colors
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = c.vellum,
            textAlign = TextAlign.Center,
        )
        if (lockProgress < 1f) {
            LinearProgressIndicator(
                progress = { lockProgress },
                color = c.gold,
                trackColor = c.panelEdge,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(text = "Get ready…", style = MaterialTheme.typography.bodySmall, color = c.vellum.copy(alpha = 0.7f))
        }
    }
}
