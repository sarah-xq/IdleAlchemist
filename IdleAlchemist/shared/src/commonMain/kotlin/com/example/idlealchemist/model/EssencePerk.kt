/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.model

/**
 * A permanent upgrade bought with Essence. It belongs to the alchemist and helps in every stage.
 *
 * Each perk has levels; every level costs more than the last ([costOf]).
 *
 * @property id Stable identifier stored in the save.
 * @property name Name shown in the shop.
 * @property description What one level does.
 * @property maxLevel Highest level that can be bought.
 * @property baseCost Essence for the first level; level n costs `baseCost × n`.
 */
data class EssencePerk(
    val id: String,
    val name: String,
    val description: String,
    val maxLevel: Int,
    val baseCost: Int,
) {
    /**
     * Essence needed to go from [currentLevel] to the next level, or null when maxed out.
     *
     * @param currentLevel Levels already owned.
     */
    fun costOf(currentLevel: Int): Int? =
        if (currentLevel >= maxLevel) null else baseCost * (currentLevel + 1)
}

/** Everything sold in the Essence section of the shop. */
object EssencePerks {
    /** +1 spark per tap per level. */
    val StrongerHands = EssencePerk(
        id = "stronger_hands",
        name = "Stronger Hands",
        description = "+1 spark per tap in every stage",
        maxLevel = 10,
        baseCost = 60,
    )

    /** Each level starts every new stage (and every retry) with [HeadStartSparksPerLevel] sparks. */
    val HeadStart = EssencePerk(
        id = "head_start",
        name = "Head Start",
        description = "Begin every stage with +$HeadStartSparksPerLevel sparks",
        maxLevel = 10,
        baseCost = 50,
    )

    /** Each level takes [DiscountPercentPerLevel]% off upgrade prices. */
    val CheaperUpgrades = EssencePerk(
        id = "cheaper_upgrades",
        name = "Cheaper Upgrades",
        description = "Upgrades cost $DiscountPercentPerLevel% less in every stage",
        maxLevel = 5,
        baseCost = 90,
    )

    /** +1 spark per apprentice per second per level. */
    val SwiftApprentices = EssencePerk(
        id = "swift_apprentices",
        name = "Swift Apprentices",
        description = "Each apprentice brews +1 spark per second",
        maxLevel = 6,
        baseCost = 120,
    )

    val all: List<EssencePerk> = listOf(StrongerHands, HeadStart, CheaperUpgrades, SwiftApprentices)

    fun byId(id: String): EssencePerk? = all.firstOrNull { it.id == id }
}

/** Sparks each Head Start level gives at the start of a stage. */
const val HeadStartSparksPerLevel = 25

/** Price reduction per Cheaper Upgrades level. */
const val DiscountPercentPerLevel = 10

/** Owned level of [perk] in this map of perk levels. */
fun Map<String, Int>.levelOf(perk: EssencePerk): Int = this[perk.id] ?: 0

/**
 * Applies the alchemist's Essence upgrades and the stage's restrictions to a stage's game.
 *
 * Called before every change, so buying an upgrade in the shop takes effect in stages already
 * in progress.
 *
 * @param perks Owned perk levels, keyed by perk ID.
 * @param stage Stage the game belongs to (for the "no potions" restriction).
 */
fun GameState.withPerks(perks: Map<String, Int>, stage: TrailStage?): GameState = copy(
    bonusClickPower = perks.levelOf(EssencePerks.StrongerHands),
    bonusApprenticePower = perks.levelOf(EssencePerks.SwiftApprentices),
    discountPercent = perks.levelOf(EssencePerks.CheaperUpgrades) * DiscountPercentPerLevel,
    potionsBlocked = stage?.allowsPotions == false,
    stageNumber = stage?.number ?: 0,
)

/** Sparks a new stage (or a retry) starts with, from Head Start. */
fun headStartSparks(perks: Map<String, Int>): Int =
    perks.levelOf(EssencePerks.HeadStart) * HeadStartSparksPerLevel
