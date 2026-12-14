package com.example.idlealchemist.feature.wardrobe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.idlealchemist.model.WardrobeItem
import com.example.idlealchemist.model.WardrobeSlot

/** One equipment slot badge overlapping the stage, jumping the wardrobe to that category. */
@Composable
internal fun SlotPill(
    slot: WardrobeSlot,
    item: WardrobeItem?,
    dotColor: Color,
    textAlignEnd: Boolean,
    onClick: (WardrobeSlot) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(7.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(Color(0xD1120B1E))
            .border(1.dp, WardrobeColors.Border, shape)
            .clickable { onClick(slot) }
            .padding(horizontal = 7.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!textAlignEnd) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(dotColor),
            )
        }

        Column(horizontalAlignment = if (textAlignEnd) Alignment.End else Alignment.Start) {
            Text(
                text = slot.slotLabel,
                color = WardrobeColors.Muted,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                letterSpacing = 0.8.sp,
            )
            Text(
                text = item?.shortLabel ?: "None",
                color = WardrobeColors.Text,
                fontFamily = FontFamily.Serif,
                fontSize = 10.sp,
                maxLines = 1,
            )
        }

        if (textAlignEnd) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(dotColor),
            )
        }
    }
}
