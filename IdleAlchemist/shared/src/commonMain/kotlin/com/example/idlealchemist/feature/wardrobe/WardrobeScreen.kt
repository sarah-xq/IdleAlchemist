package com.example.idlealchemist.feature.wardrobe

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.idlealchemist.model.HatStyle
import com.example.idlealchemist.model.RelicShape
import com.example.idlealchemist.model.WardrobeItem
import com.example.idlealchemist.model.WardrobeItems
import com.example.idlealchemist.model.WardrobeRarity
import com.example.idlealchemist.model.WardrobeSlot
import com.example.idlealchemist.model.WardrobeState
import com.example.idlealchemist.model.equippedItem
import com.example.idlealchemist.model.isEquipped
import com.example.idlealchemist.model.loadoutTitleOf
import com.example.idlealchemist.model.ownedCount
import com.example.idlealchemist.model.owns

/** Palette of the wardrobe screen, taken from the wardrobe mockup. */
internal object WardrobeColors {
    val Background = Color(0xFF08040E)
    val Card = Color(0xFF1E1433)
    val Border = Color(0xFF38265C)
    val Gold = Color(0xFFF5A623)
    val Cyan = Color(0xFF2CE6D6)
    val Lavender = Color(0xFFA78BFA)
    val Text = Color(0xFFF4F1EA)
    val Muted = Color(0xFF9A8FB3)
    val SelectedTab = Color(0xFF163336)
}

/** Short feedback shown over the wardrobe after buying or equipping a cosmetic. */
data class WardrobeNotice(
    val text: String,
    val accent: Color,
)

/**
 * The wizard wardrobe: the dressed-up avatar on top, category tabs, and every cosmetic the
 * alchemist can unlock with Essence.
 *
 * Tapping a card, or its preview button, tries the piece on the stage without buying or wearing
 * it; the wardrobe keeps the real outfit untouched until the piece is unlocked or equipped.
 *
 * @param wardrobe Owned and equipped cosmetics for the alchemist.
 * @param essence Essence the alchemist can still spend.
 * @param hasAlchemist False before the first alchemist exists, which shows the empty state.
 * @param selectedSlot Active category filter, or null for all.
 * @param autoSpin Whether the stage turns the wizard by itself.
 * @param preview Cosmetic shown on the stage for a try-on, or null for the real outfit.
 * @param notice Latest purchase feedback, or null.
 * @param onSelectSlot Called with a category, or null for all.
 * @param onPreview Called with the item ID to try on, or null to stop previewing.
 * @param onBuy Called with the item ID to unlock.
 * @param onEquip Called with the item ID to wear.
 * @param onToggleAutoSpin Called when the stage's spin toggle is pressed.
 * @param onCreateAlchemist Called from the empty state.
 * @param modifier Configuration applied to the screen container.
 */
@Composable
fun WardrobeScreen(
    wardrobe: WardrobeState,
    essence: Long,
    hasAlchemist: Boolean,
    selectedSlot: WardrobeSlot?,
    autoSpin: Boolean,
    preview: WardrobeItem?,
    notice: WardrobeNotice?,
    onSelectSlot: (WardrobeSlot?) -> Unit,
    onPreview: (String?) -> Unit,
    onBuy: (String) -> Unit,
    onEquip: (String) -> Unit,
    onToggleAutoSpin: () -> Unit,
    onCreateAlchemist: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The previewed piece replaces only its own slot, so the rest of the outfit still reads true.
    val displayed = WardrobeSlot.entries.associateWith { slot ->
        if (preview?.slot == slot) preview else wardrobe.equippedItem(slot)
    }

    val shown = WardrobeItems.all.filter { item ->
        selectedSlot == null || item.slot == selectedSlot
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WardrobeColors.Background),
        contentAlignment = Alignment.TopCenter,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize(),
        ) {
            val stageHeight = if (maxHeight < 540.dp) 180.dp else 244.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "WIZARD WARDROBE",
                        color = WardrobeColors.Muted,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        letterSpacing = 1.4.sp,
                    )

                    EssencePill(essence = essence)
                }

                if (!hasAlchemist) {
                    EmptyWardrobe(onCreateAlchemist = onCreateAlchemist)
                } else {
                    WizardStage(
                        equipped = displayed,
                        essence = essence,
                        ownedCount = wardrobe.ownedCount(),
                        totalCount = WardrobeItems.all.size,
                        loadoutTitle = loadoutTitleOf(displayed.values),
                        autoSpin = autoSpin,
                        onToggleAutoSpin = onToggleAutoSpin,
                        onSlotClick = { slot ->
                            onSelectSlot(if (selectedSlot == slot) null else slot)
                        },
                        height = stageHeight,
                    )

                    preview?.let { item ->
                        PreviewStrip(
                            item = item,
                            owned = wardrobe.owns(item),
                            onExit = { onPreview(null) },
                        )
                    }

                    CategoryTabs(selected = selectedSlot, onSelect = onSelectSlot)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "GARMENTS & ARTIFACTS",
                            color = WardrobeColors.Muted,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            letterSpacing = 1.3.sp,
                        )
                        Text(
                            text = "${wardrobe.ownedCount()} / ${WardrobeItems.all.size} OWNED",
                            color = WardrobeColors.Gold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 8.dp),
                    ) {
                        items(items = shown, key = { item -> item.id }) { item ->
                            WardrobeItemCard(
                                item = item,
                                owned = wardrobe.owns(item),
                                equippedNow = wardrobe.isEquipped(item),
                                previewing = preview?.id == item.id,
                                affordable = essence >= item.cost,
                                onPreview = {
                                    onPreview(if (preview?.id == item.id) null else item.id)
                                },
                                onBuy = { onBuy(item.id) },
                                onEquip = { onEquip(item.id) },
                            )
                        }
                    }
                }
            }

            notice?.let { current ->
                NoticePill(
                    notice = current,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 44.dp),
                )
            }
        }
    }
}

/** Essence counter pill, matching the trail's currency badge. */
@Composable
private fun EssencePill(essence: Long) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF181029))
            .border(1.dp, WardrobeColors.Border, RoundedCornerShape(6.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Text(
            text = "★",
            color = WardrobeColors.Gold,
            fontSize = 12.sp,
        )
        Text(
            text = essence.toString(),
            color = WardrobeColors.Gold,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
        )
        Text(
            text = "ESSENCE",
            color = WardrobeColors.Muted,
            fontFamily = FontFamily.Monospace,
            fontSize = 9.sp,
            letterSpacing = 1.sp,
        )
    }
}

/**
 * Bar under the stage while a piece is being tried on: what is shown, whether it is owned,
 * and a way back to the real outfit.
 */
@Composable
private fun PreviewStrip(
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
            text = if (owned) "OWNED" else "★ ${item.cost}",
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

/** All / Hats / Robes / Staffs / Relics filter row. */
@Composable
private fun CategoryTabs(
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

@Composable
private fun CategoryTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) WardrobeColors.SelectedTab else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) WardrobeColors.Cyan else WardrobeColors.Muted,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            fontSize = 11.sp,
            maxLines = 1,
        )
    }
}

/**
 * One cosmetic row: pixel icon, name, rarity, the buy / equip action, and a preview button.
 * Tapping the row itself also tries the piece on.
 */
@Composable
private fun WardrobeItemCard(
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
                equippedNow -> Badge(text = "EQUIPPED", background = WardrobeColors.Cyan)

                owned -> OutlinedAction(
                    text = "[ EQUIP ]",
                    accent = WardrobeColors.Gold,
                    enabled = true,
                    onClick = onEquip,
                )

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

@Composable
private fun Badge(text: String, background: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .padding(horizontal = 9.dp, vertical = 7.dp),
    ) {
        Text(
            text = text,
            color = Color(0xFF0E0818),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.8.sp,
        )
    }
}

@Composable
private fun OutlinedAction(
    text: String,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF161026))
            .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 7.dp),
    ) {
        Text(
            text = text,
            color = accent,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            letterSpacing = 0.5.sp,
        )
    }
}

@Composable
private fun UnlockAction(
    cost: Int,
    affordable: Boolean,
    onClick: () -> Unit,
) {
    val accent = if (affordable) WardrobeColors.Gold else WardrobeColors.Muted

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF160F24))
            .border(1.dp, if (affordable) WardrobeColors.Gold.copy(alpha = 0.7f) else WardrobeColors.Border, RoundedCornerShape(6.dp))
            .clickable(enabled = affordable, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "UNLOCK",
            color = WardrobeColors.Muted,
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp,
            letterSpacing = 0.9.sp,
        )
        Text(
            text = "★ $cost",
            color = accent,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
        )
    }
}

/** Small toggle that tries the piece on the wizard without buying or wearing it. */
@Composable
private fun PreviewAction(
    previewing: Boolean,
    onClick: () -> Unit,
) {
    val accent = if (previewing) WardrobeColors.Lavender else WardrobeColors.Muted

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(5.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(
            text = if (previewing) "[ EXIT ]" else "[ PREVIEW ]",
            color = accent,
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp,
            letterSpacing = 0.4.sp,
        )
    }
}

/** Buy-or-equip feedback pill floating over the wardrobe. */
@Composable
private fun NoticePill(
    notice: WardrobeNotice,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .background(Color(0xFF181029))
            .border(1.dp, notice.accent, RoundedCornerShape(7.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(
            text = notice.text.uppercase(),
            color = notice.accent,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
        )
    }
}

/** Shown before the first alchemist exists: there is nobody to dress yet. */
@Composable
private fun EmptyWardrobe(onCreateAlchemist: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(WardrobeColors.Card)
            .border(1.dp, WardrobeColors.Border, shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "No alchemist to dress",
            color = WardrobeColors.Text,
            fontFamily = FontFamily.Serif,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
        )
        Text(
            text = "Create an alchemist to start collecting hats, robes, staffs and relics.",
            color = WardrobeColors.Muted,
            fontFamily = FontFamily.Serif,
            fontSize = 14.sp,
        )
        OutlinedAction(
            text = "[ CREATE ALCHEMIST ]",
            accent = WardrobeColors.Gold,
            enabled = true,
            onClick = onCreateAlchemist,
        )
    }
}

/** Blocky pixel-art silhouette for one cosmetic, tinted with its own palette. */
@Composable
private fun CosmeticIcon(
    item: WardrobeItem,
    locked: Boolean,
    modifier: Modifier = Modifier,
) {
    val primary = if (locked) Color(0xFF4A3D63) else Color(item.palette.primary)
    val trim = if (locked) Color(0xFF6B5C86) else Color(item.palette.trim)
    val accent = if (locked) Color(0xFF6B5C86) else Color(item.palette.accent)

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        when (item.slot) {
            WardrobeSlot.HATS -> {
                if (item.hatStyle == HatStyle.HOOD) {
                    val hood = Path().apply {
                        moveTo(width * 0.5f, height * 0.14f)
                        lineTo(width * 0.78f, height * 0.62f)
                        lineTo(width * 0.68f, height * 0.86f)
                        lineTo(width * 0.32f, height * 0.86f)
                        lineTo(width * 0.22f, height * 0.62f)
                        close()
                    }
                    drawPath(hood, primary)
                    drawCircle(
                        color = accent,
                        radius = width * 0.09f,
                        center = Offset(width * 0.5f, height * 0.6f),
                    )
                } else {
                    val cone = Path().apply {
                        moveTo(width * 0.5f, height * 0.12f)
                        lineTo(width * 0.76f, height * 0.7f)
                        lineTo(width * 0.24f, height * 0.7f)
                        close()
                    }
                    drawPath(cone, primary)
                    drawRect(
                        color = trim,
                        topLeft = Offset(width * 0.27f, height * 0.6f),
                        size = Size(width * 0.46f, height * 0.1f),
                    )
                    drawRect(
                        color = primary,
                        topLeft = Offset(width * 0.12f, height * 0.72f),
                        size = Size(width * 0.76f, height * 0.1f),
                    )
                    drawRect(
                        color = accent,
                        topLeft = Offset(width * 0.46f, height * 0.16f),
                        size = Size(width * 0.08f, height * 0.08f),
                    )
                }
            }

            WardrobeSlot.ROBES -> {
                val robe = Path().apply {
                    moveTo(width * 0.36f, height * 0.14f)
                    lineTo(width * 0.64f, height * 0.14f)
                    lineTo(width * 0.8f, height * 0.88f)
                    lineTo(width * 0.2f, height * 0.88f)
                    close()
                }
                drawPath(robe, primary)
                drawRect(
                    color = trim,
                    topLeft = Offset(width * 0.47f, height * 0.14f),
                    size = Size(width * 0.06f, height * 0.74f),
                )
                drawRect(
                    color = accent,
                    topLeft = Offset(width * 0.3f, height * 0.44f),
                    size = Size(width * 0.4f, height * 0.08f),
                )
            }

            WardrobeSlot.STAFFS -> {
                drawLine(
                    color = primary,
                    start = Offset(width * 0.3f, height * 0.9f),
                    end = Offset(width * 0.62f, height * 0.34f),
                    strokeWidth = width * 0.08f,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = accent,
                    radius = width * 0.15f,
                    center = Offset(width * 0.66f, height * 0.24f),
                )
                drawRect(
                    color = trim,
                    topLeft = Offset(width * 0.58f, height * 0.34f),
                    size = Size(width * 0.11f, height * 0.08f),
                )
            }

            WardrobeSlot.RELICS -> {
                when (item.relicShape) {
                    RelicShape.TOME -> {
                        drawRect(
                            color = primary,
                            topLeft = Offset(width * 0.28f, height * 0.16f),
                            size = Size(width * 0.48f, height * 0.7f),
                        )
                        drawRect(
                            color = trim,
                            topLeft = Offset(width * 0.28f, height * 0.16f),
                            size = Size(width * 0.08f, height * 0.7f),
                        )
                        drawRect(
                            color = accent,
                            topLeft = Offset(width * 0.44f, height * 0.38f),
                            size = Size(width * 0.18f, height * 0.16f),
                        )
                    }

                    RelicShape.PHIAL -> {
                        drawRect(
                            color = trim,
                            topLeft = Offset(width * 0.44f, height * 0.14f),
                            size = Size(width * 0.12f, height * 0.22f),
                        )
                        drawCircle(
                            color = accent,
                            radius = width * 0.24f,
                            center = Offset(width * 0.5f, height * 0.6f),
                        )
                    }

                    RelicShape.LANTERN -> {
                        drawRect(
                            color = trim,
                            topLeft = Offset(width * 0.3f, height * 0.2f),
                            size = Size(width * 0.4f, height * 0.6f),
                        )
                        drawRect(
                            color = accent,
                            topLeft = Offset(width * 0.4f, height * 0.34f),
                            size = Size(width * 0.2f, height * 0.32f),
                        )
                    }

                    RelicShape.ORB -> {
                        drawCircle(
                            color = primary,
                            radius = width * 0.28f,
                            center = Offset(width * 0.5f, height * 0.42f),
                        )
                        drawRect(
                            color = trim,
                            topLeft = Offset(width * 0.34f, height * 0.7f),
                            size = Size(width * 0.32f, height * 0.12f),
                        )
                    }
                }
            }
        }
    }
}
