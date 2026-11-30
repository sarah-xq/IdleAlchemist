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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import com.example.idlealchemist.cloud.LeaderboardAccess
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.cloud.LeaderboardRow
import com.example.idlealchemist.cloud.LocalLeaderboard
import com.example.idlealchemist.model.LeaderboardCategory
import com.example.idlealchemist.model.LeaderboardStats
import com.example.idlealchemist.theme.ClickerTheme
import com.example.idlealchemist.ui.components.chunky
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
            access == null -> Message("Sign in and choose a username to join the global leaderboard.")
            else -> when (val state = board) {
                BoardState.Loading -> Box(Modifier.fillMaxWidth().padding(24.dp), Alignment.Center) {
                    CircularProgressIndicator()
                }
                is BoardState.Failed -> Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Message(state.message)
                    TextButton(onClick = { reloadKey++ }) { Text("Try again") }
                }
                is BoardState.Loaded -> if (state.rows.isEmpty()) {
                    Message("No one is on the leaderboard yet. Clear a stage to be the first!")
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

/**
 * The player's own numbers, so they can see where they stand even off the top 50, plus the
 * switch that keeps their stats private.
 */
@Composable
private fun YourStatsCard(stats: LeaderboardStats?, category: LeaderboardCategory, access: LeaderboardAccess?) {
    val c = ClickerTheme.colors
    Column(
        modifier = Modifier
            .padding(bottom = 4.dp)
            .fillMaxWidth()
            .chunky(c.panel, c.panelEdge)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        Text("YOUR BEST", style = MaterialTheme.typography.labelSmall, color = c.vellum)
        if (stats == null) {
            Text("Create an alchemist to start climbing.", style = MaterialTheme.typography.bodyMedium, color = c.vellum)
        } else {
            Text(
                text = "${access?.account?.username ?: stats.displayName} · ${formatValue(stats.valueOf(category), category)}",
                style = MaterialTheme.typography.titleMedium,
                color = c.gold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (access != null) {
            val visible = access.account.leaderboardVisible
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Show me on the global leaderboard", style = MaterialTheme.typography.bodyMedium, color = c.vellum)
                    Text(
                        text = if (visible) "Everyone can see your username and stats."
                        else "Private: only you can see your stats.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.vellum.copy(alpha = 0.7f),
                    )
                }
                Switch(checked = visible, onCheckedChange = access.onSetVisible)
            }
        }
    }
}

@Composable
private fun LeaderboardRowCard(
    rank: Int,
    row: LeaderboardRow,
    category: LeaderboardCategory,
    isYou: Boolean,
    isPrivate: Boolean,
) {
    val c = ClickerTheme.colors
    val rankColor = when (rank) {
        1 -> c.gold
        2 -> Color(0xFFC9D1DC) // silver
        3 -> Color(0xFFCD8B4E) // bronze
        else -> c.vellum
    }
    Row(
        modifier = Modifier
            .padding(bottom = 4.dp)
            .fillMaxWidth()
            .chunky(if (isYou) c.accent else MaterialTheme.colorScheme.surface, if (isYou) c.accentEdge else c.panelEdge)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "#$rank",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = rankColor,
            modifier = Modifier.width(48.dp),
        )
        Text(
            text = when {
                isPrivate -> "${row.displayName} (You · private)"
                isYou -> "${row.displayName} (You)"
                else -> row.displayName
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = formatValue(row.toStats().valueOf(category), category),
            style = MaterialTheme.typography.titleSmall,
            color = c.gold,
        )
    }
}

@Composable
private fun Message(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = ClickerTheme.colors.vellum,
        modifier = Modifier.padding(8.dp),
    )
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
