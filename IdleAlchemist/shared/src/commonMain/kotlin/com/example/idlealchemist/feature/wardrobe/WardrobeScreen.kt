package com.example.idlealchemist.feature.wardrobe

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.idlealchemist.model.WardrobeItem
import com.example.idlealchemist.model.WardrobeItems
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
                    EmptyWardrobe()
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
