/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.stage

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.model.tapsLeft
import com.example.idlealchemist.theme.ClickerTheme
import com.example.idlealchemist.ui.components.ChunkyButton

/**
 * Pop-up shown when a tap or time limit runs out before every goal is met. It must be answered,
 * and its buttons stay locked for a moment (see [StagePopupLockMillis]) so a tap meant for the
 * cauldron can't restart the stage or leave it by accident.
 *
 * @param stage The stage that was failed.
 * @param progress The failed attempt, to say which limit ran out.
 * @param onRetry Starts the stage again.
 * @param onBackToTrail Returns to the trail.
 */
@Composable
fun StageFailedDialog(
    stage: TrailStage,
    progress: LevelProgress,
    onRetry: () -> Unit,
    onBackToTrail: () -> Unit,
) {
    val c = ClickerTheme.colors
    val lockProgress = rememberButtonLockProgress()
    val unlocked = lockProgress >= 1f

    // Must choose: the attempt can't continue, so it never closes on its own.
    StagePopupPanel(onDismissRequest = {}, dismissible = false) {
        Text("STAGE ${stage.number} FAILED", style = MaterialTheme.typography.labelSmall, color = c.cyan)
        Text(
            text = failureTitle(stage, progress),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        MessageWithLockBar(
            message = "Buy upgrades earlier to make each tap count, or spend Essence in the shop " +
                "on permanent boosts, then try again.",
            lockProgress = lockProgress,
        )
        ChunkyButton("Retry", onRetry, Modifier.fillMaxWidth(), enabled = unlocked)
        ChunkyButton("Back to trail", onBackToTrail, Modifier.fillMaxWidth(), primary = false, enabled = unlocked)
    }
}

/** "Out of taps!" or "Out of time!", depending on which limit ran out. */
internal fun failureTitle(stage: TrailStage, progress: LevelProgress): String =
    if (progress.tapsLeft(stage) == 0) "Out of taps!" else "Out of time!"
