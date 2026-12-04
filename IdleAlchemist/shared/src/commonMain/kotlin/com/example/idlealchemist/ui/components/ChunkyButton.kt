/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.theme.ClickerTheme

/** How faded a button is while it can't be pressed. */
private const val DisabledAlpha = 0.4f

/**
 * A button in the game's chunky style: a coloured face on a solid ledge.
 *
 * @param text Button label.
 * @param onClick Called when pressed.
 * @param primary Gold for the main action; dark steel for secondary ones.
 * @param enabled False fades the button and ignores presses.
 */
@Composable
fun ChunkyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    enabled: Boolean = true,
) {
    val c = ClickerTheme.colors
    Box(
        modifier = modifier
            .padding(bottom = 4.dp) // room for the ledge drawn under the face
            .alpha(if (enabled) 1f else DisabledAlpha)
            .chunky(if (primary) c.gold else c.panelEdge, if (primary) c.goldDark else c.backgroundBottom)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (primary) c.onGold else c.vellum,
            textAlign = TextAlign.Center,
        )
    }
}
