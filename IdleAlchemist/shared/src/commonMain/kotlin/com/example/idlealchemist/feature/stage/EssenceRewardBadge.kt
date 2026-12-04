/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.stage

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.theme.ClickerTheme
import com.example.idlealchemist.ui.components.chunky

/**
 * Gold badge showing the Essence a stage just paid out, e.g. "+380 ✦ Essence".
 *
 * @param essence Essence earned.
 */
@Composable
fun EssenceRewardBadge(essence: Int, modifier: Modifier = Modifier) {
    val c = ClickerTheme.colors
    Text(
        text = "+$essence ✦ Essence",
        style = MaterialTheme.typography.titleMedium,
        color = c.onGold,
        modifier = modifier
            .padding(bottom = 4.dp)
            .chunky(c.gold, c.goldDark, radius = 6.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    )
}
