/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.stage

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.theme.ClickerTheme
import com.example.idlealchemist.ui.components.ChunkyButton
import idlealchemist.shared.generated.resources.Res
import idlealchemist.shared.generated.resources.cauldron
import org.jetbrains.compose.resources.painterResource

/**
 * Pop-up shown the moment every goal is met: the reward, what it unlocked, and where to go next.
 * Its buttons stay locked for a moment (see [StagePopupLockMillis]) so a tap meant for the
 * cauldron can't skip ahead or leave the stage.
 *
 * @param stage The stage just completed.
 * @param nextStage The stage it unlocked, or null after the last stage.
 * @param onNext Opens [nextStage], or returns to the trail when there is none.
 * @param onBackToTrail Returns to the trail.
 * @param onKeepPlaying Closes the pop-up and stays in the stage.
 */
@Composable
fun StageCompleteDialog(
    stage: TrailStage,
    nextStage: TrailStage?,
    onNext: () -> Unit,
    onBackToTrail: () -> Unit,
    onKeepPlaying: () -> Unit,
) {
    val c = ClickerTheme.colors
    val lockProgress = rememberButtonLockProgress()
    val unlocked = lockProgress >= 1f

    StagePopupPanel(onDismissRequest = onKeepPlaying, dismissible = unlocked) {
        Image(painterResource(Res.drawable.cauldron), contentDescription = null, modifier = Modifier.size(72.dp))
        Text("STAGE ${stage.number} CLEARED", style = MaterialTheme.typography.labelSmall, color = c.cyan)
        Text(
            text = "Stage complete!",
            style = MaterialTheme.typography.headlineSmall,
            color = c.gold,
            textAlign = TextAlign.Center,
        )
        EssenceRewardBadge(stage.rewardEssence)
        MessageWithLockBar(unlockMessage(stage, nextStage), lockProgress)

        ChunkyButton(
            text = if (nextStage != null) "Continue to Stage ${nextStage.number}" else "Back to trail",
            onClick = onNext,
            enabled = unlocked,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (nextStage != null) {
                ChunkyButton("Back to trail", onBackToTrail, Modifier.weight(1f), primary = false, enabled = unlocked)
            }
            ChunkyButton("Keep playing", onKeepPlaying, Modifier.weight(1f), primary = false, enabled = unlocked)
        }
    }
}

/** What clearing [stage] opened up: the next stage, or the end of the trail. */
private fun unlockMessage(stage: TrailStage, nextStage: TrailStage?): String =
    if (nextStage != null) "You cleared ${stage.title}.\nUnlocked: Stage ${nextStage.number} · ${nextStage.title}"
    else "You cleared ${stage.title} and finished the Crucible Trail!"
