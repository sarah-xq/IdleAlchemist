package com.example.idlealchemist.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.EssencePerk
import com.example.idlealchemist.model.EssencePerks
import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.Potions
import com.example.idlealchemist.model.levelOf
import com.example.idlealchemist.theme.ClickerTheme
import com.example.idlealchemist.ui.components.GooglePaySheet
import com.example.idlealchemist.ui.components.PurchaseCard
import com.example.idlealchemist.ui.components.ScreenHeader
import com.example.idlealchemist.util.formatPrice
import idlealchemist.shared.generated.resources.Res
import idlealchemist.shared.generated.resources.cauldron
import idlealchemist.shared.generated.resources.icon_apprentice
import idlealchemist.shared.generated.resources.icon_potion
import idlealchemist.shared.generated.resources.icon_stir
import idlealchemist.shared.generated.resources.nav_grimoire
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * Shop screen with two sections:
 * - **Potions**: temporary boosts that work in every stage allowing them, "bought" with a mock
 *   Google Pay checkout. Their time only runs while playing such a stage.
 *   The potion is only handed out (through [onBuy]) when the fake payment succeeds.
 * - **Essence**: permanent upgrades for the alchemist, paid with the Essence earned by clearing
 *   stages. Shown only when [onBuyPerk] is provided.
 *
 * @param state Game whose active potions are shown (the alchemist's potions).
 * @param onBuy Called with a potion ID once its mock payment succeeds.
 * @param subtitle Says where potions work.
 * @param potionsPausedHere True when the last stage played bans potions: potions can still be
 * bought, and their time is saved for the next stage that allows them.
 * @param essenceAvailable Essence the alchemist can spend.
 * @param perks Essence upgrades owned, as levels keyed by perk ID.
 * @param onBuyPerk Called with a perk ID to buy its next level; null hides the Essence section.
 * @param modifier Layout configuration supplied by the caller.
 */
@Composable
fun ShopScreen(
    state: GameState,
    onBuy: (potionId: String) -> Unit,
    subtitle: String = "Boost your brew",
    potionsPausedHere: Boolean = false,
    essenceAvailable: Long = 0,
    perks: Map<String, Int> = emptyMap(),
    onBuyPerk: ((perkId: String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var pendingId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val showEssence = onBuyPerk != null

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScreenHeader(
                title = "SHOP",
                subtitle = if (selectedTab == 0 || !showEssence) subtitle else "Permanent upgrades for every stage",
            )

            if (showEssence) {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Potions") },
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Essence · $essenceAvailable") },
                    )
                }
            }

            if (selectedTab == 0 || !showEssence) {
                PotionList(state = state, pausedHere = potionsPausedHere, onSelect = { pendingId = it })
            } else {
                EssenceList(
                    essenceAvailable = essenceAvailable,
                    perks = perks,
                    onBuyPerk = onBuyPerk ?: {},
                )
            }
        }
    }

    pendingId?.let { id ->
        Potions.byId(id)?.let { potion ->
            GooglePaySheet(
                itemName = potion.name,
                itemDescription = potion.description,
                price = formatPrice(potion.priceCents),
                icon = painterResource(Res.drawable.icon_potion),
                onPaid = { onBuy(potion.id) },
                onDismiss = { pendingId = null }
            )
        }
    }
}

/** Paid section: potions bought with the mock Google Pay checkout. */
@Composable
private fun PotionList(state: GameState, pausedHere: Boolean, onSelect: (potionId: String) -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(Potions.all) { potion ->
            val active = state.activePotions.firstOrNull { it.potionId == potion.id }
            PurchaseCard(
                icon = painterResource(Res.drawable.icon_potion),
                name = potion.name,
                description = potion.description,
                price = formatPrice(potion.priceCents),
                actionLabel = if (active != null) "Refill" else "Buy",
                statusText = active?.let {
                    if (pausedHere) "Saved: ${it.secondsLeft}s (paused here)" else "Active: ${it.secondsLeft}s left"
                },
                onClick = { onSelect(potion.id) }
            )
        }
    }
}

/** Essence section: permanent upgrades, each with levels that cost more as they rise. */
@Composable
private fun EssenceList(
    essenceAvailable: Long,
    perks: Map<String, Int>,
    onBuyPerk: (perkId: String) -> Unit,
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text(
                text = "Earn Essence by clearing stages on the trail. Upgrades bought here help " +
                    "this alchemist in every stage, including ones already started.",
                style = MaterialTheme.typography.bodySmall,
                color = ClickerTheme.colors.vellum,
            )
        }
        items(EssencePerks.all, key = { it.id }) { perk ->
            val level = perks.levelOf(perk)
            val cost = perk.costOf(level)
            PurchaseCard(
                icon = painterResource(iconFor(perk)),
                name = perk.name,
                description = perk.description,
                price = cost?.let { "$it ✦" } ?: "MAX",
                actionLabel = if (cost == null) "Owned" else "Level ${level + 1}",
                statusText = "Level $level / ${perk.maxLevel}",
                enabled = cost != null && essenceAvailable >= cost,
                onClick = { onBuyPerk(perk.id) },
            )
        }
    }
}

/** Shop artwork for each Essence upgrade. */
private fun iconFor(perk: EssencePerk): DrawableResource = when (perk) {
    EssencePerks.StrongerHands -> Res.drawable.icon_stir
    EssencePerks.HeadStart -> Res.drawable.cauldron
    EssencePerks.CheaperUpgrades -> Res.drawable.nav_grimoire
    EssencePerks.SwiftApprentices -> Res.drawable.icon_apprentice
    else -> Res.drawable.icon_potion
}
