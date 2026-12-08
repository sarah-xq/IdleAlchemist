/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.tutorial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.TutorialStep
import com.example.idlealchemist.theme.ClickerTheme
import com.example.idlealchemist.ui.components.ChunkyButton
import com.example.idlealchemist.ui.components.chunky

/**
 * The card for one tour step: its title, explanation, position in the tour, and the Skip and
 * Next (or Done) buttons.
 *
 * @param step The step shown.
 * @param index Its position, from 0.
 * @param count How many steps the tour has.
 * @param onNext Goes to the next step, or finishes on the last.
 * @param onSkip Ends the tour now.
 */
@Composable
fun TutorialCard(
    step: TutorialStep,
    index: Int,
    count: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = ClickerTheme.colors
    val isLast = index == count - 1
    Column(
        modifier = modifier
            .widthIn(max = 380.dp)
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            .chunky(c.panel, c.panelEdge, radius = 10.dp, depth = 6.dp)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("TOUR · ${index + 1} / $count", style = MaterialTheme.typography.labelSmall, color = c.cyan)
        Text(step.title, style = MaterialTheme.typography.titleMedium, color = c.gold)
        Text(step.text, style = MaterialTheme.typography.bodyMedium, color = c.vellum)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!isLast) ChunkyButton("Skip", onSkip, Modifier.weight(1f), primary = false)
            ChunkyButton(if (isLast) "Let's go!" else "Next", onNext, Modifier.weight(1f))
        }
    }
}
