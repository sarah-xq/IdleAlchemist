package com.example.idlealchemist.model

/**
 * What the player has to do to earn an achievement. Each type reads one cumulative counter from
 * [GameStats]. A sealed interface, so adding a new kind of goal is one new class.
 */
sealed interface Requirement {
    val target: Int

    /** Plural noun shown next to the progress number, e.g. "37 / 100 manual clicks". */
    val unit: String

    fun stat(stats: GameStats): Int

    data class ManualClicks(override val target: Int) : Requirement {
        override val unit: String = "manual clicks"
        override fun stat(stats: GameStats) = stats.manualClicks
    }

    data class BrewEssence(override val target: Int) : Requirement {
        override val unit: String = "sparks brewed"
        override fun stat(stats: GameStats) = stats.brewed
    }

    data class HireApprentices(override val target: Int) : Requirement {
        override val unit: String = "apprentices hired"
        override fun stat(stats: GameStats) = stats.apprenticesHired
    }

    data class BuyExtraClicks(override val target: Int) : Requirement {
        override val unit: String = "Stronger Stir upgrades bought"
        override fun stat(stats: GameStats) = stats.extraClicksBought
    }

    data class UsePotions(override val target: Int) : Requirement {
        override val unit: String = "potions used"
        override fun stat(stats: GameStats) = stats.potionsUsed
    }

    data class BuyExtraHands(override val target: Int) : Requirement {
        override val unit: String = "Extra Hands bought"
        override fun stat(stats: GameStats) = stats.extraHandsBought
    }

    /** Extra Hands bought within a single stage: the best stage counts, not the total. */
    data class ExtraHandsInOneStage(override val target: Int) : Requirement {
        override val unit: String = "Extra Hands in one stage"
        override fun stat(stats: GameStats) = stats.mostExtraHandsInOneStage
    }

    data class BuildAlembics(override val target: Int) : Requirement {
        override val unit: String = "Alembics built"
        override fun stat(stats: GameStats) = stats.alembicsBuilt
    }

    /** Complete stage [target] (stage numbers run across both maps, 1 to 60). */
    data class ReachStage(override val target: Int) : Requirement {
        override val unit: String = "furthest stage cleared"
        override fun stat(stats: GameStats) = stats.furthestStage
    }

    /** Sparks brewed within a single stage: the best stage counts, not the total. */
    data class SparksInOneStage(override val target: Int) : Requirement {
        override val unit: String = "sparks in one stage"
        override fun stat(stats: GameStats) = stats.mostBrewedInOneStage
    }

    /**
     * Place in the top [place] of the global leaderboard: in [category], or in any category when
     * it is null. Checked against the live leaderboard (see earnedLeaderboardAchievements), not
     * counted from stats, so it is awarded rather than progressed toward.
     */
    data class LeaderboardPlace(val place: Int, val category: LeaderboardCategory? = null) : Requirement {
        override val target: Int = 1
        override val unit: String = if (place == 1) "times ranked #1" else "times in the top $place"
        override fun stat(stats: GameStats) = 0
    }
}

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val requirement: Requirement
)

/** Every achievement in the game. Add new ones here; the screens pick them up automatically. */
object Achievements {
    val all = listOf(
        Achievement("click_100", "Click 100 Times", "Click the cauldron 100 times", Requirement.ManualClicks(100)),
        Achievement("click_1000", "Click 1,000 Times", "Click the cauldron 1,000 times", Requirement.ManualClicks(1000)),
        Achievement("brew_500", "Novice Brewer", "Brew 500 sparks in total", Requirement.BrewEssence(500)),
        Achievement("brew_5000", "Master Transmuter", "Brew 5,000 sparks in total", Requirement.BrewEssence(5000)),
        Achievement("first_apprentice", "First Apprentice", "Hire your first apprentice", Requirement.HireApprentices(1)),
        Achievement("alchemist_guild", "Alchemist Guild", "Hire 5 apprentices", Requirement.HireApprentices(5)),
        Achievement("strong_fingers", "Strong Fingers", "Buy 5 Stronger Stir upgrades", Requirement.BuyExtraClicks(5)),
        Achievement("potion_taster", "Potion Taster", "Use your first potion", Requirement.UsePotions(1)),
        Achievement("click_10000", "Click 10,000 Times", "Click the cauldron 10,000 times", Requirement.ManualClicks(10_000)),
        Achievement("brew_1m", "Grand Alchemist", "Brew 1,000,000 sparks in total", Requirement.BrewEssence(1_000_000)),
        Achievement("potion_connoisseur", "Potion Connoisseur", "Use 10 potions", Requirement.UsePotions(10)),
        Achievement("helping_hand", "Helping Hand", "Buy your first Extra Hand", Requirement.BuyExtraHands(1)),
        Achievement("many_hands", "Many Hands Make Light Work", "Buy 25 Extra Hands in total", Requirement.BuyExtraHands(25)),
        Achievement(
            "baby_17_arms",
            "Baby With 17 Arms",
            "Buy 17 Extra Hand upgrades in a single stage",
            Requirement.ExtraHandsInOneStage(17),
        ),
        Achievement("glassblower", "Glassblower", "Build your first Alembic", Requirement.BuildAlembics(1)),
        Achievement("distillery", "Distillery", "Build 25 Alembics in total", Requirement.BuildAlembics(25)),

        // Reaching stages, from the first steps to the end of Frostpine Heights.
        Achievement("reach_5", "First Steps", "Complete stage 5", Requirement.ReachStage(5)),
        Achievement("reach_10", "Sanctum Conqueror", "Defeat the guardian of stage 10", Requirement.ReachStage(10)),
        Achievement("reach_20", "Hollow King's Bane", "Defeat the Hollow King at stage 20", Requirement.ReachStage(20)),
        Achievement("reach_30", "Heart of the Pinewoods", "Complete stage 30 and finish the Pinewoods", Requirement.ReachStage(30)),
        Achievement("reach_40", "Matron's Thaw", "Defeat the Ice Matron at stage 40", Requirement.ReachStage(40)),
        Achievement("reach_50", "Yeti Tamer", "Defeat the Yeti Alchemist at stage 50", Requirement.ReachStage(50)),
        Achievement("reach_60", "Frost Wyrm Slayer", "Complete stage 60 and finish the Crucible Trail", Requirement.ReachStage(60)),

        // Beyond the best players so far (20,825 taps and 28.3 million sparks in one stage).
        Achievement("click_25000", "Carpal Tunnel", "Click the cauldron 25,000 times", Requirement.ManualClicks(25_000)),
        Achievement("click_50000", "Unstoppable Fingers", "Click the cauldron 50,000 times", Requirement.ManualClicks(50_000)),
        Achievement(
            "spark_supernova",
            "Spark Supernova",
            "Brew 50,000,000 sparks in a single stage",
            Requirement.SparksInOneStage(50_000_000),
        ),
        Achievement("brew_100m", "Alchemical Empire", "Brew 100,000,000 sparks in total", Requirement.BrewEssence(100_000_000)),

        // Global leaderboard places, checked against the live leaderboard.
        Achievement("top_ten", "Making a Name", "Reach the top 10 of any global leaderboard", Requirement.LeaderboardPlace(10)),
        Achievement("podium", "On the Podium", "Reach the top 3 of any global leaderboard", Requirement.LeaderboardPlace(3)),
        Achievement("number_one", "Top of the Charts", "Be #1 on any global leaderboard", Requirement.LeaderboardPlace(1)),
        Achievement(
            "trailblazer",
            "Trailblazer",
            "Be #1 on the Furthest stage leaderboard",
            Requirement.LeaderboardPlace(1, LeaderboardCategory.FurthestStage),
        ),
        Achievement(
            "spark_tycoon",
            "Spark Tycoon",
            "Be #1 on the Most sparks in a stage leaderboard",
            Requirement.LeaderboardPlace(1, LeaderboardCategory.BestStageSparks),
        ),
        Achievement(
            "essence_baron",
            "Essence Baron",
            "Be #1 on the Essence earned leaderboard",
            Requirement.LeaderboardPlace(1, LeaderboardCategory.EssenceEarned),
        ),
        Achievement(
            "tireless_tapper",
            "Tireless Tapper",
            "Be #1 on the Total taps leaderboard",
            Requirement.LeaderboardPlace(1, LeaderboardCategory.TotalTaps),
        ),
    )
}
