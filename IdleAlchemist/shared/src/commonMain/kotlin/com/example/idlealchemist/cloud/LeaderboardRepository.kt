/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.cloud

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.idlealchemist.model.LeaderboardCategory
import com.example.idlealchemist.model.LeaderboardStats
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One row of the public `leaderboard` table: an account's showcase numbers. */
@Serializable
data class LeaderboardRow(
    @SerialName("user_id") val userId: String,
    @SerialName("display_name") val displayName: String,
    @SerialName("furthest_stage") val furthestStage: Int = 0,
    @SerialName("best_stage_sparks") val bestStageSparks: Long = 0,
    @SerialName("essence_earned") val essenceEarned: Long = 0,
    @SerialName("total_taps") val totalTaps: Long = 0,
) {
    /** The row as stats, so the screen can rank and format any category. */
    fun toStats() = LeaderboardStats(
        displayName = displayName,
        furthestStage = furthestStage,
        bestStageSparks = bestStageSparks,
        essenceEarned = essenceEarned,
        totalTaps = totalTaps,
    )

    companion object {
        /** A row for [userId] holding [stats]. */
        fun of(userId: String, stats: LeaderboardStats) = LeaderboardRow(
            userId = userId,
            displayName = stats.displayName.take(MaxNameLength),
            furthestStage = stats.furthestStage,
            bestStageSparks = stats.bestStageSparks,
            essenceEarned = stats.essenceEarned,
            totalTaps = stats.totalTaps,
        )

        /** Matches the length check in `supabase/leaderboard.sql`. */
        const val MaxNameLength = 40
    }
}

/**
 * Reads and writes the global leaderboard in Supabase.
 *
 * Everyone can read every row; each account can only write its own (see `supabase/leaderboard.sql`).
 *
 * @param client Configured Supabase connection.
 */
class LeaderboardRepository(private val client: SupabaseClient) {

    /** Creates or replaces the account's leaderboard row. */
    suspend fun publish(userId: String, stats: LeaderboardStats) {
        client.from(Table).upsert(LeaderboardRow.of(userId, stats)) {
            onConflict = "user_id"
        }
    }

    /** The top [limit] accounts ranked by [category], best first. */
    suspend fun top(category: LeaderboardCategory, limit: Long = 50): List<LeaderboardRow> =
        client.from(Table)
            .select {
                order(category.column, Order.DESCENDING)
                limit(limit)
            }
            .decodeList<LeaderboardRow>()

    private companion object {
        const val Table = "leaderboard"
    }
}

/**
 * The signed-in account's way into the global leaderboard. Null in offline builds, before
 * sign-in, or before a username is chosen; the leaderboard tab then explains how to join.
 *
 * @property repository Leaderboard reads.
 * @property account The account's username and privacy choice; its row is highlighted as "You".
 * @property onSetVisible Shows (true) or hides (false) the account on the leaderboard.
 */
data class LeaderboardAccess(
    val repository: LeaderboardRepository,
    val account: PlayerAccount,
    val onSetVisible: (Boolean) -> Unit,
) {
    val userId: String get() = account.userId
}

/** Provided by the cloud save gate once the account's save has loaded. */
val LocalLeaderboard = staticCompositionLocalOf<LeaderboardAccess?> { null }
