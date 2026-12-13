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
import com.example.idlealchemist.model.RoyalBundle
import com.example.idlealchemist.model.StagesPerRegion
import idlealchemist.shared.generated.resources.icon_alembic
import idlealchemist.shared.generated.resources.icon_infusion
import idlealchemist.shared.generated.resources.icon_royal_bundle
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
    /** Region final bosses beaten: unlocks upgrades and raises their level caps. */
    regionsCleared: Int = 0,
    /** Shop items unlocked since the alchemist last looked at the shop; tagged NEW. */
    newItems: Set<String> = emptySet(),
    /** Potions bought in the Royal Bundle and not yet drunk, by potion ID. */
    potionBag: Map<String, Int> = emptyMap(),
    /** Called once the bundle's mock payment succeeds; null hides the bundle (e.g. once it's bought). */
    onBuyBundle: (() -> Unit)? = null,
    /** Drinks one potion from the potion bag. */
    onDrink: (potionId: String) -> Unit = {},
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
                        // A star marks the tab holding something newly unlocked.
                        text = { Text(if (newItems.any { Potions.byId(it) != null }) "Potions ✦" else "Potions") },
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                (if (newItems.any { EssencePerks.byId(it) != null }) "✦ " else "") +
                                    "Essence · $essenceAvailable",
                            )
                        },
                    )
                }
            }

            if (selectedTab == 0 || !showEssence) {
                PotionList(
                    state = state,
                    pausedHere = potionsPausedHere,
                    potionBag = potionBag,
                    showBundle = onBuyBundle != null,
                    regionsCleared = regionsCleared,
                    newItems = newItems,
                    onSelect = { pendingId = it },
                    onSelectBundle = { pendingId = RoyalBundle.ID },
                    onDrink = onDrink,
                )
            } else {
                EssenceList(
                    essenceAvailable = essenceAvailable,
                    perks = perks,
                    regionsCleared = regionsCleared,
                    newItems = newItems,
                    onBuyPerk = onBuyPerk ?: {},
                )
            }
        }
    }

    if (pendingId == RoyalBundle.ID) {
        GooglePaySheet(
            itemName = RoyalBundle.NAME,
            itemDescription = RoyalBundle.description,
            price = formatPrice(RoyalBundle.PRICE_CENTS),
            icon = painterResource(Res.drawable.icon_royal_bundle),
            onPaid = { onBuyBundle?.invoke() },
            onDismiss = { pendingId = null },
        )
    }

    pendingId?.let { id ->
        Potions.byId(id)?.let { potion ->
            GooglePaySheet(
                itemName = potion.name,
                itemDescription = potion.description,
                price = formatPrice(potion.priceCents),
                icon = painterResource(potionIcon(potion.id)),
                onPaid = { onBuy(potion.id) },
                onDismiss = { pendingId = null }
            )
        }
    }
}

/** Essence section: permanent upgrades, each with levels that cost more as they rise. */
@Composable
private fun EssenceList(
    essenceAvailable: Long,
    perks: Map<String, Int>,
    regionsCleared: Int,
    newItems: Set<String>,
    onBuyPerk: (perkId: String) -> Unit,
) {
    // Upgrades stay hidden until the stage that unlocks them is cleared.
    val shown = EssencePerks.all.filter { perk -> perk.isUnlocked(regionsCleared) }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text(
                text = "Earn Essence by clearing stages on the trail. Upgrades bought here help " +
                    "this alchemist in every stage, including ones already started.",
                style = MaterialTheme.typography.bodySmall,
                color = ClickerTheme.colors.vellum,
            )
        }
        items(shown, key = { it.id }) { perk ->
            val level = perks.levelOf(perk)
            val cap = perk.capAt(regionsCleared)
            val cost = perk.costOf(level, cap)
            // Each region boss beaten raises the cap, until the upgrade's last level.
            val nextBoss = (regionsCleared + 1) * StagesPerRegion
            val raise = perk.capAt(regionsCleared + 1)
            PurchaseCard(
                icon = painterResource(iconFor(perk)),
                name = perk.name,
                description = perk.description,
                price = cost?.let { "$it ✦" } ?: "MAX",
                actionLabel = if (cost == null) "Capped" else "Level ${level + 1}",
                statusText = (if (perk.id in newItems) "✦ NEW · " else "") + when {
                    cost == null && raise > cap -> "Level $level / $cap · beat stage $nextBoss for $raise"
                    else -> "Level $level / $cap"
                },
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
    EssencePerks.MasterAlembics -> Res.drawable.icon_alembic
    EssencePerks.EssenceInfusion -> Res.drawable.icon_infusion
    else -> Res.drawable.icon_potion
}
