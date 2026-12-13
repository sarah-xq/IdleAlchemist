package com.example.idlealchemist.model

import kotlinx.serialization.Serializable

/** What a potion does while it is active. */
sealed interface PotionEffect {
    /** Multiplies the points earned per tap. */
    data class ClickMultiplier(val factor: Int) : PotionEffect

    /** Multiplies the points the apprentices earn each second. */
    data class AutoMultiplier(val factor: Int) : PotionEffect

    /** Multiplies every spark: taps and brewing alike. */
    data class AllMultiplier(val factor: Int) : PotionEffect
}

/**
 * A potion sold in the shop for real-looking money ([priceCents], e.g. 99 = $0.99).
 *
 * @property unlockAfterStage The potion stays out of the shop until this stage is cleared, along
 * with the upgrade it belongs to (0: always sold).
 */
data class Potion(
    val id: String,
    val name: String,
    val description: String,
    val priceCents: Int,
    val effect: PotionEffect,
    val durationSeconds: Int,
    val unlockAfterStage: Int = 0,
) {
    /** Whether the potion is sold yet for someone who has beaten [regionsCleared] region bosses. */
    fun isUnlocked(regionsCleared: Int): Boolean = regionsCleared * StagesPerRegion >= unlockAfterStage
}

/** A potion the player has drunk, with its remaining time. */
@Serializable
data class ActivePotion(val potionId: String, val secondsLeft: Int)

/** Everything sold in the shop. */
object Potions {
    val all = listOf(
        Potion("double_tap", "Double Tap Potion", "x2 points per tap for 30s", 99, PotionEffect.ClickMultiplier(2), 30),
        Potion("haste", "Haste Potion", "Apprentices work x2 for 30s", 199, PotionEffect.AutoMultiplier(2), 30),
        Potion("mega_tap", "Mega Tap Potion", "x5 points per tap for 15s", 299, PotionEffect.ClickMultiplier(5), 15),
        // Arrives with Master Alembics, after stage 30.
        Potion("alembic_overdrive", "Alembic Overdrive", "Apprentices and Alembics work x5 for 30s", 349, PotionEffect.AutoMultiplier(5), 30, unlockAfterStage = 30),
        // Arrives with Essence Infusion, after stage 60.
        Potion("philosophers_brew", "Philosopher's Brew", "x2 on every spark, taps and brewing, for 60s", 499, PotionEffect.AllMultiplier(2), 60, unlockAfterStage = 60),
    )

    fun byId(id: String): Potion? = all.firstOrNull { it.id == id }
}

/**
 * Drinks [potion]. If it is already active its duration is added to the time left, so 15s left
 * plus a 30s potion becomes 45s.
 */
fun List<ActivePotion>.plusPotion(potion: Potion): List<ActivePotion> {
    val timeLeft = firstOrNull { it.potionId == potion.id }?.secondsLeft ?: 0
    return filterNot { it.potionId == potion.id } + ActivePotion(potion.id, timeLeft + potion.durationSeconds)
}

/** One second of potion time passes; potions that run out are removed. */
fun List<ActivePotion>.countedDown(): List<ActivePotion> =
    map { it.copy(secondsLeft = it.secondsLeft - 1) }.filter { it.secondsLeft > 0 }

/**
 * The Royal Alchemist Bundle: a one-time starter deal bought with the mock Google Pay checkout.
 * Its potions (only the three starter ones) go into the potion bag to drink whenever the
 * alchemist likes, and it unlocks the exclusive Crown of Fortune. Once bought it leaves the shop.
 */
object RoyalBundle {
    const val ID = "royal_bundle"
    const val NAME = "Royal Alchemist Bundle"

    /** What the alchemist pays. */
    const val PRICE_CENTS = 499

    /** What the Crown of Fortune counts for in the bundle's total value. */
    const val CROWN_VALUE_CENTS = 499

    /** Potions added to the bag, by potion ID: starter potions only. */
    val potions: Map<String, Int> = linkedMapOf("double_tap" to 2, "haste" to 2, "mega_tap" to 1)

    /** Everything in the bundle at shop prices: its potions plus the crown. */
    val valueCents: Int = potions.entries.sumOf { (id, count) -> (Potions.byId(id)?.priceCents ?: 0) * count } +
        CROWN_VALUE_CENTS

    /** How much cheaper the bundle is than its contents, in whole percent. */
    val discountPercent: Int = 100 - (PRICE_CENTS * 100 + valueCents / 2) / valueCents

    /** What the bundle contains, in words, for the shop. */
    val description: String =
        potions.entries.joinToString(", ") { (id, count) -> "$count ${Potions.byId(id)?.name}" } +
            ", plus the exclusive Crown of Fortune hat"
}

/** Whether this alchemist has bought the Royal Alchemist Bundle (it can only be bought once). */
fun ProfileProgress.ownsRoyalBundle(): Boolean = WardrobeItems.FortuneCrown.id in wardrobe.owned
