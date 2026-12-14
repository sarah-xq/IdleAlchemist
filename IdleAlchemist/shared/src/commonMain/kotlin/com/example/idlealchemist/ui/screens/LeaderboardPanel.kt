/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.cloud.LeaderboardRow
import com.example.idlealchemist.cloud.LocalLeaderboard
import com.example.idlealchemist.model.LeaderboardCategory
import com.example.idlealchemist.model.LeaderboardStats
import com.example.idlealchemist.util.formatCount
import kotlinx.coroutines.CancellationException

/** What the leaderboard list is showing. */
private sealed interface BoardState {
    data object Loading : BoardState
    data class Loaded(val rows: List<LeaderboardRow>) : BoardState
    data class Failed(val message: String) : BoardState
}

/**
 * Global leaderboard: every account ranked by the chosen category, best first, with the
 * player's own numbers on top. Reads from Supabase through [LocalLeaderboard]; offline builds
 * show the player's own numbers and explain how to join.
 *
 * @param yourStats The signed-in account's numbers, worked out locally (null with no alchemists).
 */
@Composable
fun LeaderboardPanel(yourStats: LeaderboardStats?, modifier: Modifier = Modifier) {
    val access = LocalLeaderboard.current
    var categoryIndex by rememberSaveable { mutableIntStateOf(0) }
    val category = LeaderboardCategory.entries[categoryIndex]
    var reloadKey by remember { mutableIntStateOf(0) }
    var board by remember { mutableStateOf<BoardState>(BoardState.Loading) }

    // Keyed on the account and its privacy, not the access object, which is rebuilt on every
    // recomposition of the gate.
    LaunchedEffect(access?.userId, access?.account?.leaderboardVisible, category, reloadKey) {
        if (access == null) return@LaunchedEffect
        board = BoardState.Loading
        board = try {
            BoardState.Loaded(access.repository.top(category))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            BoardState.Failed(friendlyLeaderboardMessage(e))
        }
    }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            LeaderboardCategory.entries.forEach { option ->
                FilterChip(
                    selected = option == category,
                    onClick = { categoryIndex = option.ordinal },
                    label = { Text(option.label) },
                )
            }
        }

        YourStatsCard(yourStats, category, access)

        when {
            access == null -> LeaderboardMessage("Sign in and choose a username to join the global leaderboard.")
            else -> when (val state = board) {
                BoardState.Loading -> Box(Modifier.fillMaxWidth().padding(24.dp), Alignment.Center) {
                    CircularProgressIndicator()
                }
                is BoardState.Failed -> Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    LeaderboardMessage(state.message)
                    TextButton(onClick = { reloadKey++ }) { Text("Try again") }
                }
                is BoardState.Loaded -> if (state.rows.isEmpty()) {
                    LeaderboardMessage("No one is on the leaderboard yet. Clear a stage to be the first!")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(state.rows, key = { _, row -> row.userId }) { index, row ->
                            LeaderboardRowCard(
                                rank = index + 1,
                                row = row,
                                category = category,
                                isYou = row.userId == access.userId,
                                isPrivate = row.userId == access.userId && !access.account.leaderboardVisible,
                            )
                        }
                        item {
                            TextButton(onClick = { reloadKey++ }, modifier = Modifier.fillMaxWidth()) {
                                Text("Refresh")
                            }
                        }
                    }
                }
            }
        }
    }
}

/** "Stage 24", "12.3K sparks", "3 stages"... */
internal fun formatValue(value: Long, category: LeaderboardCategory): String = when (category) {
    LeaderboardCategory.FurthestStage -> if (value == 0L) "No stage yet" else "Stage $value"
    else -> "${formatCount(value)} ${category.unit}"
}

/** Turns leaderboard errors into something the player (or developer) can act on. */
private fun friendlyLeaderboardMessage(error: Throwable): String {
    val text = (error.message.orEmpty() + " " + error.cause?.message.orEmpty()).lowercase()
    return when {
        "leaderboard" in text && ("does not exist" in text || "could not find" in text) ||
            "42p01" in text || "pgrst205" in text ->
            "The leaderboard table is missing. Run supabase/leaderboard.sql in your Supabase project."
        else -> "Couldn't load the leaderboard. Check your connection and try again."
    }
}
