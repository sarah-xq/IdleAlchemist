package com.example.idlealchemist.feature.trail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.idlealchemist.feature.stage.goalProgressLabel
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.StageStatus
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.model.goalProgress

/**
 * Tome Detail Modal for inspecting and playing a level node.
 */
@Composable
internal fun TomeLevelDetailsModal(
    stage: TrailStage,
    status: StageStatus,
    progress: LevelProgress,
    previousStage: TrailStage?,
    onPlay: () -> Unit,
    onDismiss: () -> Unit,
) {
    val started = progress.game.stats.manualClicks > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ColorIronKeep,
        titleContentColor = ColorTransmutationGold,
        textContentColor = ColorAgedVellum,
        shape = RoundedCornerShape(12.dp),
        title = {
            Column {
                Text(
                    text = if (stage.isBoss) "TRIAL ${stage.roman} • BOSS SANCTUM" else "TRIAL ${stage.roman}",
                    style = MaterialTheme.typography.labelMedium,
                    color = ColorWitchHazel,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stage.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = ColorTransmutationGold,
                )
            }
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Tome Lore Entry
                if (stage.lore.isNotEmpty()) {
                    Surface(
                        color = ColorWornLeather,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, ColorForgedSteel),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "TOME ENTRY",
                                style = MaterialTheme.typography.labelSmall,
                                color = ColorWitchHazel,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stage.lore,
                                style = MaterialTheme.typography.bodySmall,
                                color = ColorAgedVellum,
                                lineHeight = 18.sp,
                            )
                        }
                    }
                }

                // Objective & Reward grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Recommended Brew
                    Surface(
                        color = ColorWornLeather,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, ColorForgedSteel),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "RECOMMENDED BREW",
                                style = MaterialTheme.typography.labelSmall,
                                color = ColorAetherCyan,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stage.potion.ifEmpty { "Dewdrop Tonic" },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ColorAgedVellum,
                            )
                        }
                    }

                    // Essence Reward
                    Surface(
                        color = ColorWornLeather,
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, ColorForgedSteel),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "TRIAL REWARD",
                                style = MaterialTheme.typography.labelSmall,
                                color = ColorTransmutationGold,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "+${stage.rewardEssence} Essence",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = ColorTransmutationGold,
                            )
                        }
                    }
                }

                // Stage Objective & Progress
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "OBJECTIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorDustyAsh,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = stage.objective,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ColorAgedVellum,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "PROGRESS STATUS",
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorDustyAsh,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = when {
                            status == StageStatus.LOCKED && previousStage != null ->
                                "Locked. Complete Trial ${previousStage.roman}: ${previousStage.title} to unlock."
                            started ->
                                stage.goals.joinToString(" · ") { goal ->
                                    goalProgressLabel(goal, progress.goalProgress(goal))
                                } + " · ${progress.game.points} sparks saved"
                            else -> "Not started. Sparks start fresh in this trial."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (status == StageStatus.LOCKED) ColorDragonEmber else ColorAetherCyan,
                    )
                }
            }
        },
        confirmButton = {
            if (status != StageStatus.LOCKED) {
                TextButton(
                    onClick = onPlay,
                    colors = ButtonDefaults.textButtonColors(contentColor = ColorTransmutationGold),
                ) {
                    Text(
                        text = when {
                            status == StageStatus.COMPLETED -> "[ CONTINUE TRIAL ]"
                            started -> "[ RESUME TRIAL ]"
                            else -> "[ START TRIAL ]"
                        },
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = ColorDustyAsh),
            ) {
                Text("[ CLOSE ]")
            }
        },
    )
}
