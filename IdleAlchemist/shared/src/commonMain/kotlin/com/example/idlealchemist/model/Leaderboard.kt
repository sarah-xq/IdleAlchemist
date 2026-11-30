/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.model

/**
 * One account's showcase numbers for the global leaderboard, taken from all of its alchemists.
 *
 * @property displayName Alias of the account's furthest alchemist, shown on the leaderboard.
 * @property furthestStage Highest stage number completed on any real map (0 = none yet).
 * @property bestStageSparks Most sparks brewed inside a single stage.
 * @property essenceEarned Most Essence earned by one alchemist.
 * @property totalTaps Taps on the cauldron across every alchemist and stage.
 */
data class LeaderboardStats(
    val displayName: String,
    val furthestStage: Int,
    val bestStageSparks: Long,
    val essenceEarned: Long,
    val totalTaps: Long,
) {
    /** This account's value for [category]. */
    fun valueOf(category: LeaderboardCategory): Long = when (category) {
        LeaderboardCategory.FurthestStage -> furthestStage.toLong()
        LeaderboardCategory.BestStageSparks -> bestStageSparks
        LeaderboardCategory.EssenceEarned -> essenceEarned
        LeaderboardCategory.TotalTaps -> totalTaps
    }
}

/**
 * What the leaderboard can be ranked by.
 *
 * @property label Chip text.
 * @property unit Word shown after each value.
 * @property column Matching column in the Supabase `leaderboard` table.
 */
enum class LeaderboardCategory(val label: String, val unit: String, val column: String) {
    FurthestStage("Furthest stage", "", "furthest_stage"),
    BestStageSparks("Most sparks in a stage", "sparks", "best_stage_sparks"),
    EssenceEarned("Essence earned", "Essence", "essence_earned"),
    TotalTaps("Total taps", "taps", "total_taps"),
}

/**
 * Works out an account's leaderboard numbers.
 *
 * Only stages in [stages] count (the real maps), so debug-map play never reaches the leaderboard.
 *
 * @param profiles The account's alchemists.
 * @param progress Trail progress keyed by alchemist ID.
 * @param stages Every stage on the real maps.
 * @return Null when the account has no alchemists yet.
 */
fun leaderboardStatsOf(
    profiles: List<AlchemistProfile>,
    progress: Map<String, ProfileProgress>,
    stages: List<TrailStage>,
): LeaderboardStats? {
    if (profiles.isEmpty()) return null
    val realStages = stages.map { it.number }.toSet()

    data class PerAlchemist(val alias: String, val furthest: Int, val essence: Long)

    val perAlchemist = profiles.map { profile ->
        val levels = progress[profile.id]?.levels.orEmpty().filterKeys { it in realStages }
        val completed = levels.filterValues { it.completed }.keys
        PerAlchemist(
            alias = profile.alias,
            furthest = completed.maxOrNull() ?: 0,
            essence = earnedEssence(stages, levels),
        )
    }
    val realLevels = profiles.flatMap { profile ->
        progress[profile.id]?.levels.orEmpty().filterKeys { it in realStages }.values
    }
    val best = perAlchemist.maxWith(compareBy<PerAlchemist>({ it.furthest }, { it.essence }))

    return LeaderboardStats(
        displayName = best.alias,
        furthestStage = best.furthest,
        bestStageSparks = realLevels.maxOfOrNull { it.game.stats.brewed.toLong() } ?: 0,
        essenceEarned = perAlchemist.maxOf { it.essence },
        totalTaps = realLevels.sumOf { it.game.stats.manualClicks.toLong() },
    )
}
