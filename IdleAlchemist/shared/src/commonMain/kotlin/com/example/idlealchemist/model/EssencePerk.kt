/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.model

import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * A permanent upgrade bought with Essence. It belongs to the alchemist and helps in every stage.
 *
 * Each perk has levels; every level costs more than the last ([costOf]).
 *
 * @property id Stable identifier stored in the save.
 * @property name Name shown in the shop.
 * @property description What one level does.
 * @property maxLevel Highest level that can ever be bought, once every region is cleared.
 * @property baseCost Essence for the first level; level n costs `baseCost × n`.
 * @property firstCap Level cap when the upgrade first appears.
 * @property capPerRegion How much the cap rises each time another region's final boss is beaten.
 * @property unlockAfterStage The upgrade stays hidden in the shop until this stage is cleared (0: always shown).
 */
data class EssencePerk(
    val id: String,
    val name: String,
    val description: String,
    val maxLevel: Int,
    val baseCost: Int,
    /**
     * 0 for a price that rises by [baseCost] each level. Above 0, each level costs this much more
     * than the last (0.15 = 15%), for upgrades that keep scaling through the later regions.
     */
    val costGrowth: Double = 0.0,
    val firstCap: Int = maxLevel,
    val capPerRegion: Int = 0,
    val unlockAfterStage: Int = 0,
) {
    /** Whether the upgrade is in the shop yet for someone who has beaten [regionsCleared] region bosses. */
    fun isUnlocked(regionsCleared: Int): Boolean = regionsCleared * StagesPerRegion >= unlockAfterStage

    /**
     * Highest level that can be bought after beating [regionsCleared] region bosses: [firstCap] when
     * the upgrade appears, then [capPerRegion] more per region, up to [maxLevel].
     */
    fun capAt(regionsCleared: Int): Int {
        val regionsSinceUnlock = (regionsCleared - unlockAfterStage / StagesPerRegion).coerceAtLeast(0)
        return (firstCap + capPerRegion * regionsSinceUnlock).coerceAtMost(maxLevel)
    }

    /**
     * Essence needed to go from [currentLevel] to the next level, or null when the cap is reached.
     *
     * @param currentLevel Levels already owned.
     * @param cap Current level cap (see [capAt]); the absolute [maxLevel] when left out.
     */
    fun costOf(currentLevel: Int, cap: Int = maxLevel): Int? = when {
        currentLevel >= cap || currentLevel >= maxLevel -> null
        costGrowth > 0.0 -> (baseCost * (1.0 + costGrowth).pow(currentLevel)).roundToInt()
        else -> baseCost * (currentLevel + 1)
    }
}

/** Everything sold in the Essence section of the shop. */
object EssencePerks {
    /** +1 spark per tap per level. */
    val StrongerHands = EssencePerk(
        id = "stronger_hands",
        name = "Stronger Hands",
        description = "+1 spark per tap in every stage",
        maxLevel = 60,
        baseCost = 60,
        firstCap = 10,
        capPerRegion = 10,
    )

    /** Each level starts every new stage (and every retry) with [HeadStartSparksPerLevel] sparks. */
    val HeadStart = EssencePerk(
        id = "head_start",
        name = "Head Start",
        description = "Begin every stage with +$HeadStartSparksPerLevel sparks",
        maxLevel = 60,
        baseCost = 50,
        firstCap = 10,
        capPerRegion = 10,
    )

    /** Each level takes [DiscountPercentPerLevel]% off upgrade prices. */
    val CheaperUpgrades = EssencePerk(
        id = "cheaper_upgrades",
        name = "Cheaper Upgrades",
        description = "Upgrades cost $DiscountPercentPerLevel% less in every stage",
        // Capped at 70% off, so stage upgrades always cost something.
        maxLevel = 7,
        baseCost = 90,
        firstCap = 5,
        capPerRegion = 1,
    )

    /** +1 spark per apprentice per second per level. */
    val SwiftApprentices = EssencePerk(
        id = "swift_apprentices",
        name = "Swift Apprentices",
        description = "Each apprentice brews +1 spark per second",
        maxLevel = 36,
        baseCost = 120,
        firstCap = 6,
        capPerRegion = 6,
    )

    /**
     * +[InfusionPercentPerLevel]% to every spark brewed, per level. A percentage, so it keeps
     * mattering as stages ask for millions of sparks; each level costs 15% more than the last.
     */
    val EssenceInfusion = EssencePerk(
        id = "essence_infusion",
        name = "Essence Infusion",
        description = "+$InfusionPercentPerLevel% to all sparks in every stage",
        maxLevel = 40,
        baseCost = 400,
        costGrowth = 0.15,
        firstCap = 10,
        capPerRegion = 10,
        unlockAfterStage = 60,
    )

    /** +[MasterAlembicSparksPerLevel] sparks per second per Alembic, per level. */
    val MasterAlembics = EssencePerk(
        id = "master_alembics",
        name = "Master Alembics",
        description = "Each Alembic brews +$MasterAlembicSparksPerLevel sparks per second",
        maxLevel = 30,
        baseCost = 300,
        costGrowth = 0.15,
        firstCap = 6,
        capPerRegion = 6,
        unlockAfterStage = 30,
    )

    val all: List<EssencePerk> =
        listOf(StrongerHands, HeadStart, CheaperUpgrades, SwiftApprentices, EssenceInfusion, MasterAlembics)

    fun byId(id: String): EssencePerk? = all.firstOrNull { it.id == id }
}

/** Stages in each region; a region's final boss is every 30th stage. */
const val StagesPerRegion = 30

/** How many regions' final bosses (stages 30, 60, 90, 120, 150) this alchemist has beaten. */
fun Map<Int, LevelProgress>.regionsCleared(): Int =
    (1..5).count { region -> this[region * StagesPerRegion]?.completed == true }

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
    bonusPercent = perks.levelOf(EssencePerks.EssenceInfusion) * InfusionPercentPerLevel,
    bonusAlembicPower = perks.levelOf(EssencePerks.MasterAlembics) * MasterAlembicSparksPerLevel,
)

/** Extra percent of all sparks per Essence Infusion level. */
const val InfusionPercentPerLevel = 10

/** Extra sparks per second per Alembic, per Master Alembics level. */
const val MasterAlembicSparksPerLevel = 2

/** Sparks a new stage (or a retry) starts with, from Head Start. */
fun headStartSparks(perks: Map<String, Int>): Int =
    perks.levelOf(EssencePerks.HeadStart) * HeadStartSparksPerLevel
