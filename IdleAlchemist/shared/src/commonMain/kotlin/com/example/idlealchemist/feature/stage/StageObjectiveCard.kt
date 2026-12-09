/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.stage

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.TrailStage

/**
 * The stage's goals at the top of the screen. Tapping the card folds it to one line
 * ([StageObjectiveSummary]) or opens the full list ([StageObjectiveDetails]), so on stages with
 * several goals the upgrades below stay visible.
 *
 * @param stage Stage being played.
 * @param progress The current attempt.
 * @param nextStage Stage unlocked by completing this one, or null on the last stage.
 * @param expanded Whether the full goal list is shown.
 * @param onToggle Called when the player taps the card to fold or open it.
 */
@Composable
fun StageObjectiveCard(
    stage: TrailStage,
    progress: LevelProgress,
    nextStage: TrailStage?,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = if (progress.completed) colors.primaryContainer else colors.surface,
        ),
    ) {
        Box {
            Column(
                modifier = Modifier
                    .clickable(
                        role = Role.Button,
                        onClickLabel = if (expanded) "Hide stage goals" else "Show stage goals",
                        onClick = onToggle,
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "STAGE ${stage.number} · ${stage.element} · ${stage.title}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = if (expanded) "Hide ▴" else "Goals ▾",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primary,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                AnimatedContent(targetState = expanded, label = "objective") { open ->
                    if (open) StageObjectiveDetails(stage, progress, nextStage)
                    else StageObjectiveSummary(stage, progress, nextStage)
                }
            }

            AchievementToast(
                notice = progress.game.unlockNotice,
                modifier = Modifier.align(Alignment.TopCenter).padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
    }
}
