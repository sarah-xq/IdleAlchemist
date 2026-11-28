package com.example.idlealchemist.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * Lifetime counters. They only ever go up, which is what lets an achievement be deleted and earned
 * again: deleting remembers the counter's value, and progress is counted from that point.
 */
@Serializable
data class GameStats(
    val manualClicks: Int = 0,
    val brewed: Int = 0,
    val apprenticesHired: Int = 0,
    val extraClicksBought: Int = 0,
    val potionsUsed: Int = 0
)

/** Short "achievement unlocked" message shown on the clicker page. */
@Serializable
data class UnlockNotice(val title: String, val secondsLeft: Int)

/** Everything about the current game. Immutable; the repository replaces it on every change. */
@Serializable
data class GameState(
    val points: Int = 0,
    val clickPower: Int = 1,
    val extraClickCost: Int = 10,
    val apprenticeCount: Int = 0,
    val autoCost: Int = 150,
    val stats: GameStats = GameStats(),
    val activePotions: List<ActivePotion> = emptyList(),
    val ownedAchievements: Set<String> = emptySet(),
    /** Counter value at the moment an achievement was deleted (absent = never deleted). */
    val baselines: Map<String, Int> = emptyMap(),
    @Transient val unlockNotice: UnlockNotice? = null,
    val extraHandCount: Int = 1,
    val extraHandCost: Int = 50,
    /** Extra sparks per tap from the alchemist's Essence upgrades (Stronger Hands). */
    val bonusClickPower: Int = 0,
    /** Extra sparks per apprentice per second from Essence upgrades (Swift Apprentices). */
    val bonusApprenticePower: Int = 0,
    /** Percentage taken off upgrade prices by Essence upgrades (Cheaper Upgrades). */
    val discountPercent: Int = 0,
    /** True in stages with the "no potions" restriction: potion boosts do nothing. */
    val potionsBlocked: Boolean = false,
) {
    /** Sparks per tap after Essence upgrades and potion effects. */
    val clickGain: Int get() = (clickPower + bonusClickPower) * clickMultiplier() * extraHandCount

    /** Sparks per second from apprentices after Essence upgrades and potion effects. */
    val autoGain: Int get() = apprenticeCount * (1 + bonusApprenticePower) * autoMultiplier()

    /** What the next Stronger Grip upgrade actually costs, after discounts. */
    val stirPrice: Int get() = discounted(extraClickCost)

    /** What the next apprentice actually costs, after discounts. */
    val apprenticePrice: Int get() = discounted(autoCost)

    /** What the next Extra Hand actually costs, after discounts. */
    val extraHandPrice: Int get() = discounted(extraHandCost)

    private fun discounted(cost: Int): Int = (cost * (100 - discountPercent) + 99) / 100

    /** Points received from Clicks after a potion effect. */
    private fun clickMultiplier(): Int = if (potionsBlocked) 1 else activePotions.fold(1) { total, active ->
        val effect = Potions.byId(active.potionId)?.effect
        if (effect is PotionEffect.ClickMultiplier) total * effect.factor else total
    }
    /** Points received from apprentices after a potion effect. */
    private fun autoMultiplier(): Int = if (potionsBlocked) 1 else activePotions.fold(1) { total, active ->
        val effect = Potions.byId(active.potionId)?.effect
        if (effect is PotionEffect.AutoMultiplier) total * effect.factor else total
    }
}
