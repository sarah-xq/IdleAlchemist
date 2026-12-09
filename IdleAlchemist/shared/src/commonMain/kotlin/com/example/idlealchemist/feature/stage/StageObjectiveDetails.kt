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
import com.example.idlealchemist.model.goalProgress

/**
 * The open objective card: the objective, one progress bar per goal, the restrictions, and the
 * status line.
 *
 * @param stage Stage being played.
 * @param progress The current attempt.
 * @param nextStage Stage unlocked by completing this one, or null on the last stage.
 */
@Composable
fun StageObjectiveDetails(
    stage: TrailStage,
    progress: LevelProgress,
    nextStage: TrailStage?,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = stage.objective, style = MaterialTheme.typography.bodyMedium)

        stage.goals.forEach { goal ->
            LinearProgressIndicator(progress = { goalFraction(goal, progress) }, modifier = Modifier.fillMaxWidth())
            Text(
                text = goalProgressLabel(goal, progress.goalProgress(goal)),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (stage.restrictions.isNotEmpty()) {
            Text(
                text = restrictionsLabel(stage, progress),
                style = MaterialTheme.typography.bodySmall,
                color = colors.tertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Text(
            text = stageStatusLabel(stage, progress, nextStage),
            style = MaterialTheme.typography.titleSmall,
            color = if (progress.failed) colors.error else colors.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
