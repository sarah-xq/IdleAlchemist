package com.example.idlealchemist.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.cloud.LeaderboardAccess
import com.example.idlealchemist.model.LeaderboardCategory
import com.example.idlealchemist.model.LeaderboardStats
import com.example.idlealchemist.theme.ClickerTheme
import com.example.idlealchemist.ui.components.chunky

/**
 * The player's own numbers, so they can see where they stand even off the top 50, plus the
 * switch that keeps their stats private.
 */
@Composable
internal fun YourStatsCard(stats: LeaderboardStats?, category: LeaderboardCategory, access: LeaderboardAccess?) {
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
