package com.example.idlealchemist.feature.wardrobe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.WardrobeSlot

/** All / Hats / Robes / Staffs / Relics filter row. */
@Composable
internal fun CategoryTabs(
    selected: WardrobeSlot?,
    onSelect: (WardrobeSlot?) -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(WardrobeColors.Card)
            .border(1.dp, WardrobeColors.Border, shape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        CategoryTab(
            label = "All",
            selected = selected == null,
            onClick = { onSelect(null) },
            modifier = Modifier.weight(1f),
        )

        WardrobeSlot.entries.forEach { slot ->
            CategoryTab(
                label = slot.label,
                selected = selected == slot,
                onClick = { onSelect(slot) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}
