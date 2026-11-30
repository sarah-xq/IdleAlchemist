package com.example.idlealchemist.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.theme.ClickerTheme
import com.example.idlealchemist.util.formatCount

/**
 * Compact steel banner at the top: current sparks on the left, sparks per second on the right.
 * Kept to one short row so more of the upgrade list fits on screen. Stateless.
 *
 * @param clickCount Current sparks (the stage's own currency, separate from map Essence).
 * @param perSecond Points the apprentices earn each second (potions included).
 */
@Composable
fun DisplayCurrentPoints(
    clickCount: Int,
    perSecond: Int,
    modifier: Modifier = Modifier
) {
    val c = ClickerTheme.colors
    Row(
        modifier = modifier
            .padding(bottom = 4.dp)
            .fillMaxWidth()
            .chunky(c.panel, c.panelEdge)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("SPARKS", style = MaterialTheme.typography.labelSmall, color = c.vellum)
            Text(
                text = formatCount(clickCount),
                style = MaterialTheme.typography.headlineMedium.copy(shadow = Shadow(c.goldDark, Offset(0f, 3f), 0f)),
                color = c.gold
            )
        }
        Text(
            text = "+$perSecond / sec",
            style = MaterialTheme.typography.bodyMedium,
            color = c.vellum,
            textAlign = TextAlign.End
        )
    }
}
