/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.model

/**
 * One account's value on one leaderboard.
 *
 * @property userId The account.
 * @property value Its number in that leaderboard's category.
 */
data class BoardEntry(val userId: String, val value: Long)

/** How many places of each leaderboard are checked for place achievements. */
const val LeaderboardPlacesChecked = 10

/**
 * The account's place on one leaderboard: 1 + the number of accounts strictly ahead of it, so
 * tied accounts share a place. Null when the account isn't on the board or has nothing yet
 * (a value of 0 never earns a place).
 */
fun placeOn(board: List<BoardEntry>, userId: String): Int? {
    val mine = board.firstOrNull { it.userId == userId }?.value ?: return null
    if (mine <= 0) return null
    return 1 + board.count { it.value > mine }
}

/**
 * The leaderboard place achievements ([Requirement.LeaderboardPlace]) the account has earned on
 * the current leaderboards.
 *
 * @param boards The top accounts of each leaderboard, best first.
 * @param userId The account to check.
 */
fun earnedLeaderboardAchievements(boards: Map<LeaderboardCategory, List<BoardEntry>>, userId: String): Set<String> {
    val places = boards.mapValues { (_, board) -> placeOn(board, userId) }
    return Achievements.all.filter { achievement ->
        val requirement = achievement.requirement as? Requirement.LeaderboardPlace ?: return@filter false
        val relevant = if (requirement.category == null) places.values else listOf(places[requirement.category])
        relevant.any { place -> place != null && place <= requirement.place }
    }.map { it.id }.toSet()
}

/**
 * Adds achievements earned outside the stages (such as leaderboard places) to the alchemist and
 * announces the first new one. Already-owned achievements are left alone.
 *
 * @param ids Achievements to award.
 */
fun ProfileAchievements.withAwarded(ids: Set<String>): ProfileAchievements {
    val newIds = ids - owned
    if (newIds.isEmpty()) return this
    val firstTitle = Achievements.all.firstOrNull { it.id in newIds }?.title ?: return this
    return copy(owned = owned + newIds, notice = UnlockNotice(firstTitle, 4))
}
