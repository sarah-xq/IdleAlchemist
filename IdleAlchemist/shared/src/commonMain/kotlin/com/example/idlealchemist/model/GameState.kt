package com.example.idlealchemist.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * Lifetime counters. They only ever go up, which is what lets an achievement be deleted and earned
 * again: deleting remembers the counter's value, and progress is counted from that point.
 *
 * @property extraHandsBought Extra Hand upgrades bought.
 * @property mostExtraHandsInOneStage The most Extra Hands bought in a single stage. Within one
 * stage it equals [extraHandsBought]; when every stage's stats are combined it keeps the highest
 * stage instead of adding them up.
 * @property furthestStage Highest stage completed. Only filled in when every stage's stats are
 * combined (see ProfileProgress.totalStats); 0 inside a single stage.
 * @property mostBrewedInOneStage The most sparks brewed in a single stage. Only filled in when
 * every stage's stats are combined; 0 inside a single stage, where [brewed] says the same.
 */
@Serializable
data class GameStats(
    val manualClicks: Int = 0,
    val brewed: Int = 0,
    val apprenticesHired: Int = 0,
    val extraClicksBought: Int = 0,
    val potionsUsed: Int = 0,
    val alembicsBuilt: Int = 0,
    val extraHandsBought: Int = 0,
    val mostExtraHandsInOneStage: Int = 0,
    val furthestStage: Int = 0,
    val mostBrewedInOneStage: Int = 0,
    /** Essence upgrades at their final level; filled in from the alchemist's perks. */
    val upgradesMaxed: Int = 0,
    /** Wardrobe pieces bought with Essence; filled in from the alchemist's wardrobe. */
    val wardrobeCollected: Int = 0,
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
    /** Extra percent of all sparks from the Essence Infusion upgrade. */
    val bonusPercent: Int = 0,
    /** Extra sparks per second per Alembic from the Master Alembics upgrade. */
    val bonusAlembicPower: Int = 0,
    /** Stage this game belongs to (0 outside the trail); later stages unlock [StageUpgrades]. */
    val stageNumber: Int = 0,
    val alembicCount: Int = 0,
    val alembicCost: Int = StageUpgrades.Alembic.baseCost,
    val bellowsLevel: Int = 0,
    val bellowsCost: Int = StageUpgrades.EmberBellows.baseCost,
    val circleLevel: Int = 0,
    val circleCost: Int = StageUpgrades.TransmutationCircle.baseCost,
) {
    /**
     * Sparks per tap after Essence upgrades, potion effects, Transmutation Circles (each adds a
     * second of brewing to every tap) and Ember Bellows.
     */
    val clickGain: Int get() = withBellows(
        (clickPower + bonusClickPower) * clickMultiplier() * extraHandCount + circleLevel * brewingPerSecond
    )

    /** Sparks per second from apprentices and alembics after upgrades and potion effects. */
    val autoGain: Int get() = withBellows(brewingPerSecond)

    /** Apprentice and alembic brewing per second, before Ember Bellows and Essence Infusion. */
    private val brewingPerSecond: Int
        get() = (apprenticeCount * (1 + bonusApprenticePower) +
            alembicCount * (AlembicSparksPerSecond + bonusAlembicPower)) * autoMultiplier()

    /**
     * Applies Ember Bellows and Essence Infusion. Worked out in Long and capped, so late-game
     * multipliers can never wrap a gain around to a negative number.
     */
    private fun withBellows(sparks: Int): Int {
        val bellows = sparks.toLong() * (100 + bellowsLevel * BellowsPercentPerLevel) / 100
        return (bellows * (100 + bonusPercent) / 100).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }

    /** What the next Stronger Grip upgrade actually costs, after discounts. */
    val stirPrice: Int get() = discounted(extraClickCost)

    /** What the next apprentice actually costs, after discounts. */
    val apprenticePrice: Int get() = discounted(autoCost)

    /** What the next Extra Hand actually costs, after discounts. */
    val extraHandPrice: Int get() = discounted(extraHandCost)

    /** What the next purchase of a stage-unlocked upgrade costs, after discounts. */
    fun priceOf(upgrade: StageUpgrade): Int = discounted(
        when (upgrade) {
            StageUpgrades.Alembic -> alembicCost
            StageUpgrades.EmberBellows -> bellowsCost
            else -> circleCost
        }
    )

    /** How many of a stage-unlocked upgrade this game owns. */
    fun levelOf(upgrade: StageUpgrade): Int = when (upgrade) {
        StageUpgrades.Alembic -> alembicCount
        StageUpgrades.EmberBellows -> bellowsLevel
        else -> circleLevel
    }

    private fun discounted(cost: Int): Int = (cost * (100 - discountPercent) + 99) / 100

    /** Points received from Clicks after a potion effect. */
    private fun clickMultiplier(): Int = if (potionsBlocked) 1 else activePotions.fold(1) { total, active ->
        val effect = Potions.byId(active.potionId)?.effect
        when (effect) {
            is PotionEffect.ClickMultiplier -> total * effect.factor
            is PotionEffect.AllMultiplier -> total * effect.factor
            else -> total
        }
    }
    /** Points received from apprentices after a potion effect. */
    private fun autoMultiplier(): Int = if (potionsBlocked) 1 else activePotions.fold(1) { total, active ->
        val effect = Potions.byId(active.potionId)?.effect
        when (effect) {
            is PotionEffect.AutoMultiplier -> total * effect.factor
            is PotionEffect.AllMultiplier -> total * effect.factor
            else -> total
        }
    }
}
