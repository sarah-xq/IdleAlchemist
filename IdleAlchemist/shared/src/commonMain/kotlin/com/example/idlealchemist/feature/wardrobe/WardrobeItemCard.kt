package com.example.idlealchemist.feature.wardrobe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.idlealchemist.model.WardrobeItem
import com.example.idlealchemist.model.WardrobeRarity

/**
 * One cosmetic row: pixel icon, name, rarity, the buy / equip action, and a preview button.
 * Tapping the row itself also tries the piece on.
 */
@Composable
internal fun WardrobeItemCard(
    item: WardrobeItem,
    owned: Boolean,
    equippedNow: Boolean,
    previewing: Boolean,
    affordable: Boolean,
    onPreview: () -> Unit,
    onBuy: () -> Unit,
    onEquip: () -> Unit,
) {
    val shape = RoundedCornerShape(10.dp)
    val rarityColor = rarityColor(item.rarity)

    val borderColor = when {
        previewing -> WardrobeColors.Lavender.copy(alpha = 0.8f)
        equippedNow -> WardrobeColors.Cyan.copy(alpha = 0.45f)
        else -> WardrobeColors.Border
    }

    val background = when {
        previewing -> Brush.verticalGradient(listOf(Color(0x332C1E4A), WardrobeColors.Card))
        equippedNow -> Brush.verticalGradient(listOf(Color(0x40163336), WardrobeColors.Card))
        else -> Brush.verticalGradient(listOf(WardrobeColors.Card, WardrobeColors.Card))
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .clickable(enabled = !equippedNow, onClick = onPreview)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBoxBrush(item, owned))
                .border(1.dp, if (owned) rarityColor.copy(alpha = 0.5f) else WardrobeColors.Border, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            CosmeticIcon(item = item, locked = !owned, modifier = Modifier.size(34.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                color = if (owned) WardrobeColors.Text else WardrobeColors.Muted,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.description,
                color = WardrobeColors.Muted,
                fontFamily = FontFamily.Serif,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.rarity.label,
                color = rarityColor,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                letterSpacing = 1.2.sp,
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            when {
                equippedNow -> WardrobeBadge(text = "EQUIPPED", background = WardrobeColors.Cyan)

                owned -> OutlinedAction(
                    text = "[ EQUIP ]",
                    accent = WardrobeColors.Gold,
                    enabled = true,
                    onClick = onEquip,
                )

                // Royal Bundle exclusives come from the shop's bundle, not Essence.
                item.exclusive -> WardrobeBadge(text = "ROYAL BUNDLE", background = WardrobeColors.Gold)

                else -> UnlockAction(
                    cost = item.cost,
                    affordable = affordable,
                    onClick = onBuy,
                )
            }

            if (!equippedNow) {
                PreviewAction(previewing = previewing, onClick = onPreview)
            }
        }
    }
}

/** Gold rarity colour: cyan for arcane, gold for relic and mythic, muted for common. */
private fun rarityColor(rarity: WardrobeRarity): Color = when (rarity) {
    WardrobeRarity.COMMON -> WardrobeColors.Muted
    WardrobeRarity.ARCANE -> WardrobeColors.Cyan
    WardrobeRarity.RELIC, WardrobeRarity.MYTHIC -> WardrobeColors.Gold
}

private fun iconBoxBrush(item: WardrobeItem, owned: Boolean): Brush = when {
    !owned -> Brush.linearGradient(listOf(Color(0xFF24193B), Color(0xFF24193B)))
    item.rarity == WardrobeRarity.RELIC || item.rarity == WardrobeRarity.MYTHIC ->
        Brush.linearGradient(listOf(Color(0xFFFBBF24), Color(0xFFD97706)))
    else -> Brush.linearGradient(listOf(Color(0xFF9D6BFF), Color(0xFF7C3AED)))
}
