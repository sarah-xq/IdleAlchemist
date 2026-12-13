package com.example.idlealchemist.feature.codex

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Displays the academy's introductory heading.
 */
@Composable
internal fun AcademyIntroduction() {
    val colors = MaterialTheme.colorScheme

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Surface(
            color = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
            shape = MaterialTheme.shapes.small,
        ) {
            Text(
                text = "ACADEMY REFERENCE",
                modifier = Modifier.padding(
                    horizontal = 14.dp,
                    vertical = 10.dp,
                ),
                style = MaterialTheme.typography.labelSmall,
            )
        }

        Text(
            text = "The Academy Codex",
            style = MaterialTheme.typography.headlineLarge,
            color = colors.onBackground,
        )

        Text(
            text = "Study the workshop, understand the brewing theory, " +
                    "and discover the tools behind your alchemical journey.",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
        )
    }
}
