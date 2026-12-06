/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.cloud

import com.example.idlealchemist.model.BoardEntry
import com.example.idlealchemist.model.LeaderboardCategory
import com.example.idlealchemist.model.LeaderboardPlacesChecked
import com.example.idlealchemist.model.earnedLeaderboardAchievements
import kotlinx.coroutines.CancellationException

/** How often the live leaderboard is checked for new place achievements while playing. */
internal const val LeaderboardPlaceCheckMillis = 120_000L

/**
 * Reads the top of every global leaderboard and returns the place achievements the account has
 * earned (top 10, top 3, #1, and #1 on a specific board).
 *
 * Private accounts are hidden from other players, so they don't earn places. Network or table
 * errors just mean no awards this time; the next check tries again.
 *
 * @param leaderboard Leaderboard reads.
 * @param account The signed-in account.
 */
internal suspend fun leaderboardPlaceAchievements(
    leaderboard: LeaderboardRepository,
    account: PlayerAccount,
): Set<String> {
    if (!account.leaderboardVisible) return emptySet()
    return try {
        val boards = LeaderboardCategory.entries.associateWith { category ->
            leaderboard.top(category, LeaderboardPlacesChecked.toLong())
                .map { row -> BoardEntry(row.userId, row.toStats().valueOf(category)) }
        }
        earnedLeaderboardAchievements(boards, account.userId)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Throwable) {
        emptySet()
    }
}
