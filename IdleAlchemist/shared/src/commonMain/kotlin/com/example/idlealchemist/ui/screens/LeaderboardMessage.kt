package com.example.idlealchemist.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.theme.ClickerTheme

/** A short line of text under the leaderboard, such as an error or an empty list. */
@Composable
internal fun LeaderboardMessage(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = ClickerTheme.colors.vellum,
        modifier = Modifier.padding(8.dp),
    )
}
