/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.Potions
import com.example.idlealchemist.model.RoyalBundle
import com.example.idlealchemist.theme.ClickerTheme
import com.example.idlealchemist.ui.components.PotionBagRow
import com.example.idlealchemist.ui.components.PurchaseCard
import com.example.idlealchemist.util.formatPrice
import idlealchemist.shared.generated.resources.Res
import idlealchemist.shared.generated.resources.icon_potion
import idlealchemist.shared.generated.resources.icon_double_tap
import idlealchemist.shared.generated.resources.icon_haste
import idlealchemist.shared.generated.resources.icon_mega_tap
import idlealchemist.shared.generated.resources.icon_overdrive
import idlealchemist.shared.generated.resources.icon_philosopher
import idlealchemist.shared.generated.resources.icon_royal_bundle
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Shop artwork for each potion. */
internal fun potionIcon(potionId: String): DrawableResource = when (potionId) {
    "double_tap" -> Res.drawable.icon_double_tap
    "haste" -> Res.drawable.icon_haste
    "mega_tap" -> Res.drawable.icon_mega_tap
    "alembic_overdrive" -> Res.drawable.icon_overdrive
    "philosophers_brew" -> Res.drawable.icon_philosopher
    else -> Res.drawable.icon_potion
}

/**
 * The shop's paid section: the Royal Alchemist Bundle, the potions waiting in the potion bag, and
 * every potion for sale with the mock Google Pay checkout.
 *
 * @param state Game whose active potions are shown.
 * @param pausedHere True when the last stage played bans potions, so their time is paused there.
 * @param potionBag Potions owned but not yet drunk, by potion ID.
 * @param showBundle Whether the bundle is on sale here (false once bought: it's a one-time deal).
 * @param regionsCleared Region final bosses beaten: potions still locked aren't shown.
 * @param newItems Shop items unlocked since the alchemist last looked; tagged NEW.
 * @param onSelect Starts the checkout for a potion, by ID.
 * @param onSelectBundle Starts the checkout for the bundle.
 * @param onDrink Drinks one potion from the bag, by ID.
 */
@Composable
internal fun PotionList(
    state: GameState,
    pausedHere: Boolean,
    potionBag: Map<String, Int>,
    showBundle: Boolean,
    regionsCleared: Int,
    newItems: Set<String>,
    onSelect: (potionId: String) -> Unit,
    onSelectBundle: () -> Unit,
    onDrink: (potionId: String) -> Unit,
) {
    val c = ClickerTheme.colors
    // Potions tied to a locked upgrade don't exist for this alchemist yet.
    val forSale = Potions.all.filter { it.isUnlocked(regionsCleared) }
    val bag = forSale.mapNotNull { potion -> potionBag[potion.id]?.takeIf { it > 0 }?.let { potion to it } }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (showBundle) {
            item(key = RoyalBundle.ID) {
                PurchaseCard(
                    icon = painterResource(Res.drawable.icon_royal_bundle),
                    name = RoyalBundle.NAME,
                    description = RoyalBundle.description,
                    price = formatPrice(RoyalBundle.PRICE_CENTS),
                    originalPrice = formatPrice(RoyalBundle.valueCents),
                    actionLabel = "Buy",
                    statusText = "${RoyalBundle.discountPercent}% OFF · one time only",
                    onClick = onSelectBundle,
                )
            }
        }

        if (bag.isNotEmpty()) {
            item(key = "bag-title") {
                Text(
                    text = "YOUR POTION BAG · drink one whenever you like",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.vellum,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp),
                )
            }
            items(bag, key = { (potion, _) -> "bag-${potion.id}" }) { (potion, count) ->
                PotionBagRow(potion, count, potionIcon(potion.id), onDrink = { onDrink(potion.id) })
            }
        }

        item(key = "for-sale-title") {
            Text(
                text = "POTIONS",
                style = MaterialTheme.typography.labelSmall,
                color = c.vellum,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp),
            )
        }
        items(forSale, key = { it.id }) { potion ->
            val active = state.activePotions.firstOrNull { it.potionId == potion.id }
            val activeText = active?.let {
                if (pausedHere) "Saved: ${it.secondsLeft}s (paused here)" else "Active: ${it.secondsLeft}s left"
            }
            PurchaseCard(
                icon = painterResource(potionIcon(potion.id)),
                name = potion.name,
                description = potion.description,
                price = formatPrice(potion.priceCents),
                // Bought potions go into the bag; they start only when drunk.
                actionLabel = "Buy",
                statusText = listOfNotNull(if (potion.id in newItems) "✦ NEW" else null, activeText)
                    .joinToString(" · ")
                    .ifEmpty { null },
                onClick = { onSelect(potion.id) },
            )
        }
    }
}
