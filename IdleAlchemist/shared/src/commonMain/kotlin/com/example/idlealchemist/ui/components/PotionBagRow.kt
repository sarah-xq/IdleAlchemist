/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.Potion
import com.example.idlealchemist.theme.ClickerTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * One potion waiting in the potion bag: its name, how many are left, and a Drink button.
 *
 * @param potion The potion.
 * @param count How many the bag holds.
 * @param icon The potion's sprite.
 * @param onDrink Drinks one now.
 */
@Composable
fun PotionBagRow(potion: Potion, count: Int, icon: DrawableResource, onDrink: () -> Unit, modifier: Modifier = Modifier) {
    val c = ClickerTheme.colors
    Row(
        modifier = modifier
            .padding(bottom = 4.dp)
            .fillMaxWidth()
            .chunky(c.panel, c.panelEdge)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(36.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("${potion.name}  ×$count", style = MaterialTheme.typography.titleMedium, color = c.gold)
            Text(potion.description, style = MaterialTheme.typography.bodySmall, color = c.vellum)
        }
        ChunkyButton("Drink", onDrink, Modifier.width(88.dp))
    }
}
