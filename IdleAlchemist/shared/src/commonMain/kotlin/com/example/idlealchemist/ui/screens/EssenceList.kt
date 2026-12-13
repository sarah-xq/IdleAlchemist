package com.example.idlealchemist.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.EssencePerk
import com.example.idlealchemist.model.EssencePerks
import com.example.idlealchemist.model.StagesPerRegion
import com.example.idlealchemist.model.levelOf
import com.example.idlealchemist.theme.ClickerTheme
import com.example.idlealchemist.ui.components.PurchaseCard
import idlealchemist.shared.generated.resources.Res
import idlealchemist.shared.generated.resources.cauldron
import idlealchemist.shared.generated.resources.icon_alembic
import idlealchemist.shared.generated.resources.icon_apprentice
import idlealchemist.shared.generated.resources.icon_infusion
import idlealchemist.shared.generated.resources.icon_potion
import idlealchemist.shared.generated.resources.icon_stir
import idlealchemist.shared.generated.resources.nav_grimoire
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Essence section: permanent upgrades, each with levels that cost more as they rise. */
@Composable
internal fun EssenceList(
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
