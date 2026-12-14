package com.example.idlealchemist.feature.wardrobe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.idlealchemist.model.WardrobeItem

/**
 * Bar under the stage while a piece is being tried on: what is shown, whether it is owned,
 * and a way back to the real outfit.
 */
@Composable
internal fun PreviewStrip(
    item: WardrobeItem,
    owned: Boolean,
    onExit: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0xFF180F29))
            .border(1.dp, WardrobeColors.Lavender.copy(alpha = 0.6f), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "PREVIEW",
            color = WardrobeColors.Lavender,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            letterSpacing = 1.1.sp,
        )

        Text(
            text = item.name,
            color = WardrobeColors.Text,
            fontFamily = FontFamily.Serif,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )

        Text(
            text = when {
                owned -> "OWNED"
                item.exclusive -> "BUNDLE"
                else -> "★ ${item.cost}"
            },
            color = if (owned) WardrobeColors.Cyan else WardrobeColors.Gold,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
        )

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .border(1.dp, WardrobeColors.Lavender, RoundedCornerShape(5.dp))
                .clickable(onClick = onExit)
                .padding(horizontal = 7.dp, vertical = 3.dp),
        ) {
            Text(
                text = "[ EXIT ]",
                color = WardrobeColors.Lavender,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
            )
        }
    }
}
