package com.example.idlealchemist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * Displays a player initial when a remote avatar cannot be loaded.
 *
 * @param alias Player name from which the initial is derived.
 */
@Composable
internal fun AvatarFallback(
    alias: String,
) {
    val initial = alias.trim().take(1).uppercase().ifEmpty { "A" }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .semantics {
                contentDescription =
                    "Avatar unavailable. Showing the initial for $alias."
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}
