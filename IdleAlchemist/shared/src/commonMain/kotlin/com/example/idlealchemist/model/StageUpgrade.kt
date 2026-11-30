/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.model

/**
 * An in-stage upgrade that only appears from a certain stage onward, so later stages have new
 * tools to master. Bought with Sparks like Stronger Grip; each purchase raises its price.
 *
 * @property id Stable ID used by the UI and repository.
 * @property name Display name.
 * @property unlockStage First stage number where it can be bought (stage numbers run across maps).
 * @property baseCost Price of the first purchase, before Essence discounts.
 * @property growth Each purchase adds this fraction of the current cost to the next price.
 */
data class StageUpgrade(
    val id: String,
    val name: String,
    val unlockStage: Int,
    val baseCost: Int,
    val growth: Double,
)

object StageUpgrades {
    /** Brews sparks on its own: +[AlembicSparksPerSecond] per second each. */
    val Alembic = StageUpgrade(id = "alembic", name = "Alembic", unlockStage = 11, baseCost = 400, growth = 0.6)

    /** Fans the fire: every level adds [BellowsPercentPerLevel]% to all sparks, taps and brewing. */
    val EmberBellows = StageUpgrade(id = "ember_bellows", name = "Ember Bellows", unlockStage = 21, baseCost = 1500, growth = 0.9)

    /** Every tap also adds one second of apprentice and alembic brewing per level. */
    val TransmutationCircle = StageUpgrade(id = "transmutation_circle", name = "Transmutation Circle", unlockStage = 35, baseCost = 4000, growth = 1.2)

    val all: List<StageUpgrade> = listOf(Alembic, EmberBellows, TransmutationCircle)

    fun byId(id: String): StageUpgrade? = all.firstOrNull { it.id == id }
}

/** Sparks per second from each alembic. */
const val AlembicSparksPerSecond = 5

/** Extra percent of all sparks per Ember Bellows level. */
const val BellowsPercentPerLevel = 25

/** True when [upgrade] can be bought in the stage this game belongs to. */
fun GameState.isUnlocked(upgrade: StageUpgrade): Boolean = stageNumber >= upgrade.unlockStage
