package com.example.idlealchemist.ui.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.cloud.LeaderboardRow
import com.example.idlealchemist.model.LeaderboardCategory
import com.example.idlealchemist.theme.ClickerTheme
import com.example.idlealchemist.ui.components.chunky

/** One ranked line of the global leaderboard, highlighted when it is the player's own. */
@Composable
internal fun LeaderboardRowCard(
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
