package com.example.idlealchemist.feature.wardrobe

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.WardrobeItems
import com.example.idlealchemist.model.WardrobeSlot
import com.example.idlealchemist.model.owns
import kotlinx.coroutines.delay

/**
 * Connects the wardrobe to the alchemist's saved progress.
 *
 * Only the transient filter, spin toggle, try-on preview and feedback live here; ownership and
 * equipment stay in the shared trail progress so they survive rotation and cloud saves.
 *
 * @param profile Alchemist being dressed, or null before the first one exists.
 * @param progress That alchemist's saved progress, including their wardrobe.
 * @param essenceAvailable Essence they can still spend.
 * @param onBuyItem Buys a cosmetic; true when the purchase went through.
 * @param onEquipItem Wears an owned cosmetic.
 * @param onCreateAlchemist Called from the empty state.
 * @param modifier Layout configuration supplied by the application.
 */
@Composable
fun WardrobeRoute(
    profile: AlchemistProfile?,
    progress: ProfileProgress,
    essenceAvailable: Long,
    onBuyItem: (String) -> Boolean,
    onEquipItem: (String) -> Unit,
    onCreateAlchemist: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSlotName by rememberSaveable { mutableStateOf<String?>(null) }
    var autoSpin by rememberSaveable { mutableStateOf(true) }
    var previewId by rememberSaveable { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<WardrobeNotice?>(null) }
    var noticeToken by remember { mutableIntStateOf(0) }

    LaunchedEffect(noticeToken) {
        if (notice != null) {
            delay(NoticeMillis)
            notice = null
        }
    }

    val wardrobe = progress.wardrobe
    val selectedSlot = WardrobeSlot.entries.firstOrNull { slot -> slot.name == selectedSlotName }
    val preview = previewId?.let { id -> WardrobeItems.byId(id) }

    WardrobeScreen(
        wardrobe = wardrobe,
        essence = essenceAvailable,
        hasAlchemist = profile != null,
        selectedSlot = selectedSlot,
        autoSpin = autoSpin,
        preview = preview,
        notice = notice,
        onSelectSlot = { slot -> selectedSlotName = slot?.name },
        onPreview = { itemId ->
            previewId = if (previewId == itemId) null else itemId
        },
        onBuy = { itemId ->
            val item = WardrobeItems.byId(itemId)
            if (item != null) {
                notice = when {
                    onBuyItem(itemId) -> {
                        // The unlocked piece is worn straight away, so the try-on ends with it.
                        previewId = null
                        WardrobeNotice("Unlocked & equipped ${item.name}", WardrobeColors.Gold)
                    }

                    wardrobe.owns(item) ->
                        WardrobeNotice("${item.shortLabel} is already yours", WardrobeColors.Cyan)

                    else -> {
                        val missing = (item.cost - essenceAvailable).coerceAtLeast(0)
                        WardrobeNotice("Need $missing more Essence", WardrobeColors.Gold)
                    }
                }
                noticeToken++
            }
        },
        onEquip = { itemId ->
            WardrobeItems.byId(itemId)?.let { item ->
                onEquipItem(itemId)
                previewId = null
                notice = WardrobeNotice("Equipped ${item.shortLabel}", WardrobeColors.Cyan)
                noticeToken++
            }
        },
        onToggleAutoSpin = { autoSpin = !autoSpin },
        onCreateAlchemist = onCreateAlchemist,
        modifier = modifier,
    )
}

/** How long a purchase or equip message stays on screen. */
private const val NoticeMillis = 2_200L
