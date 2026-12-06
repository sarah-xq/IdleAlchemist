/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.stage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.TrailStage

/**
 * The folded objective card: one bar for overall progress and one line with the most useful
 * numbers, e.g. "2 of 3 goals · 120 taps left". Keeps the card small so the upgrades stay
 * visible on stages with many goals.
 *
 * @param stage Stage being played.
 * @param progress The current attempt.
 * @param nextStage Stage unlocked by completing this one, or null on the last stage.
 */
@Composable
fun StageObjectiveSummary(
    stage: TrailStage,
    progress: LevelProgress,
    nextStage: TrailStage?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LinearProgressIndicator(
            progress = { overallGoalFraction(stage, progress) },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = objectiveSummaryLabel(stage, progress, nextStage),
            style = MaterialTheme.typography.bodySmall,
            color = when {
                progress.failed -> colors.error
                progress.completed -> colors.primary
                else -> colors.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
