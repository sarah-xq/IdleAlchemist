package com.example.idlealchemist.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.feature.wardrobe.WizardPortrait
import com.example.idlealchemist.model.WardrobeItem
import com.example.idlealchemist.model.WardrobeSlot

/**
 * The still portrait of the worn outfit in the space the remote avatar used to take.
 *
 * @param equipped Worn cosmetic per slot.
 */
@Composable
internal fun OutfitPortrait(
    equipped: Map<WardrobeSlot, WardrobeItem?>,
) {
    WizardPortrait(
        equipped = equipped,
        modifier = Modifier.size(width = 84.dp, height = 104.dp),
    )
}
