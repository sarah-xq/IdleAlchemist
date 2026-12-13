package com.example.idlealchemist.feature.codex

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Displays a section of related academy reference entries.
 *
 * @param section Content and optional introductory explanation.
 * @param modifier Configuration applied to the section card.
 */
@Composable
internal fun CodexSectionCard(
    section: CodexSection,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, colors.outline, MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = colors.surface,
        ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = section.title,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.primary,
            )

            section.introduction?.let { introduction ->
                Text(
                    text = introduction,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }

            section.entries.forEachIndexed { index, entry ->
                if (index > 0) {
                    HorizontalDivider(
                        color = colors.outline.copy(alpha = 0.25f),
                    )
                }

                CodexEntryContent(entry = entry)
            }
        }
    }
}
