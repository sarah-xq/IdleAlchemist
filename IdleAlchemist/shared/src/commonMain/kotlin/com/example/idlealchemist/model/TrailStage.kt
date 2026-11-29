package com.example.idlealchemist.model

/**
 * Describes one stage/level displayed on a Level Map.
 *
 * Each stage is played as its own clicker game. Completing its [goal]
 * unlocks the next stage; see [LevelProgress] for what is saved per stage.
 *
 * @property number Unique positive stage number used as its list identity.
 * @property title Display name of the stage.
 * @property element Element associated with the challenge.
 * @property objective Instructions describing the challenge.
 * @property reward Reward associated with stage completion.
 * @property goal Measurable requirement that completes the stage.
 * @property roman Roman numeral representation for RPG styling.
 * @property lore Narrative entry for the stage tome.
 * @property potion Recommended brew for the stage.
 * @property potionColorHex Color hex code for potion styling.
 * @property rewardEssence Essence points awarded upon stage completion.
 * @property isBoss Whether this stage is a boss sanctum trial.
 * @property xPercent Horizontal placement percentage on visual map (0..100).
 * @property yPx Vertical placement coordinate in pixels on visual map.
 * @property extraGoals Further requirements; harder stages need every goal in [goals] met.
 * @property restrictions Rules the stage must be completed under (tap limit, no apprentices…).
 */
data class TrailStage(
    val number: Int,
    val title: String,
    val element: String,
    val objective: String,
    val reward: String,
    val goal: StageGoal,
    val roman: String = numberToRoman(number),
    val lore: String = "",
    val potion: String = "",
    val potionColorHex: String = "#38D6D1",
    val rewardEssence: Int = 50,
    val isBoss: Boolean = false,
    val xPercent: Float = 50f,
    val yPx: Float = (2520 - (number - 1) * 250).toFloat(),
    val extraGoals: List<StageGoal> = emptyList(),
    val restrictions: List<StageRestriction> = emptyList(),
) {
    /** Every requirement of the stage: [goal] first, then [extraGoals]. All must be met. */
    val goals: List<StageGoal> get() = listOf(goal) + extraGoals

    /** Taps allowed in this stage, or null when there is no tap limit. */
    val tapLimit: Int? get() = restrictions.filterIsInstance<StageRestriction.TapLimit>().firstOrNull()?.maxTaps

    /** Seconds allowed in this stage, or null when there is no time limit. */
    val timeLimitSeconds: Int? get() =
        restrictions.filterIsInstance<StageRestriction.TimeLimit>().firstOrNull()?.seconds

    /** Whether apprentices can be hired in this stage. */
    val allowsApprentices: Boolean get() = StageRestriction.NoApprentices !in restrictions

    /** Whether potion boosts work in this stage. */
    val allowsPotions: Boolean get() = StageRestriction.NoPotions !in restrictions
}

/**
 * A rule a stage must be completed under. Breaking a limit fails the attempt; the player retries.
 */
sealed interface StageRestriction {

    /** Only [maxTaps] taps on the crucible; reaching the goals needs upgrades. */
    data class TapLimit(val maxTaps: Int) : StageRestriction

    /** The goals must be met within [seconds] seconds of play in the stage. */
    data class TimeLimit(val seconds: Int) : StageRestriction

    /** Apprentices can't be hired: taps only. */
    data object NoApprentices : StageRestriction

    /** Potion boosts have no effect in this stage. */
    data object NoPotions : StageRestriction
}

/** Helper to convert 1..10 to Roman numerals. */
private fun numberToRoman(number: Int): String = when (number) {
    1 -> "I"
    2 -> "II"
    3 -> "III"
    4 -> "IV"
    5 -> "V"
    6 -> "VI"
    7 -> "VII"
    8 -> "VIII"
    9 -> "IX"
    10 -> "X"
    else -> number.toString()
}

/**
 * The requirement a stage checks to decide whether it is complete.
 */
sealed interface StageGoal {

    /** Amount the player must reach. */
    val target: Int

    /**
     * Tap the crucible [target] times in total during the stage.
     *
     * @property target Required number of manual taps.
     */
    data class Taps(
        override val target: Int,
    ) : StageGoal

    /**
     * Land [target] taps inside any window of [windowSeconds] seconds.
     *
     * @property target Required number of taps inside one window.
     * @property windowSeconds Length of the combo window in seconds.
     */
    data class Combo(
        override val target: Int,
        val windowSeconds: Int,
    ) : StageGoal

    /**
     * Have [target] sparks at the same moment, so the player must save instead of spending.
     *
     * @property target Sparks to hold at once.
     */
    data class HoldSparks(
        override val target: Int,
    ) : StageGoal

    /**
     * Buy upgrades in this stage: [strongerStir] Stronger Grip upgrades and [apprentices]
     * apprentices. Progress counts each purchase up to its own number.
     *
     * @property strongerStir Stronger Grip upgrades required.
     * @property apprentices Apprentices required.
     * @property alembics Alembics required (unlocked from stage 11).
     */
    data class BuyUpgrades(
        val strongerStir: Int = 0,
        val apprentices: Int = 0,
        val alembics: Int = 0,
    ) : StageGoal {
        override val target: Int get() = strongerStir + apprentices + alembics
    }

    /**
     * Produce [target] sparks in total in this stage, counting taps and apprentices.
     *
     * @property target Sparks to brew in total.
     */
    data class BrewSparks(
        override val target: Int,
    ) : StageGoal
}
