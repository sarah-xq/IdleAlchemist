package com.example.idlealchemist.feature.stage

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.feature.tutorial.tutorialTarget
import com.example.idlealchemist.model.TutorialTarget
import com.example.idlealchemist.ui.screens.ClickerPage

/**
 * Plays one trail stage: the stage objective above that stage's own clicker game.
 *
 * The objective card opens at the start of each attempt so the player can read the goals, then
 * folds to one line on their first move (the same move that starts the clock), keeping the
 * upgrades visible. The player can tap it to open or fold it at any time. The cauldron keeps the
 * same size either way. Completion and failure are shown as pop-up dialogs.
 *
 * @param stage Stage being played.
 * @param progress Saved progress for this stage.
 * @param nextStage Stage unlocked by completing this one, or null on the last stage.
 * @param onTap Called when the crucible is tapped.
 * @param onBuyExtraClick Called when the extra click upgrade is bought.
 * @param onBuyApprentice Called when an apprentice is hired.
 * @param onBuyExtraHand Called when an extra hand is bought.
 * @param onOpenNextStage Called to continue to [nextStage].
 * @param onBackToTrail Called to return to the stage map.
 * @param onRetry Called to restart the stage after running out of taps or time.
 * @param onBuyStageUpgrade Called with an upgrade ID to buy an upgrade later stages unlock.
 * @param modifier Configuration applied to the screen container.
 */
@Composable
fun StageScreen(
    stage: TrailStage,
    progress: LevelProgress,
    nextStage: TrailStage?,
    onTap: () -> Unit,
    onBuyExtraClick: () -> Unit,
    onBuyApprentice: () -> Unit,
    onBuyExtraHand: () -> Unit,
    onOpenNextStage: () -> Unit,
    onBackToTrail: () -> Unit,
    onRetry: () -> Unit,
    onBuyStageUpgrade: (upgradeId: String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // Show the completion pop-up only when the stage is finished during this visit,
    // not every time an already-completed stage is reopened.
    var wasCompleted by remember(stage.number) { mutableStateOf(progress.completed) }
    var showCompleted by remember(stage.number) { mutableStateOf(false) }
    LaunchedEffect(stage.number, progress.completed) {
        if (progress.completed && !wasCompleted) showCompleted = true
        wasCompleted = progress.completed
    }

    // Open while the player reads the goals; fold on their first move, open again on a retry.
    var goalsExpanded by remember(stage.number) { mutableStateOf(!progress.timerStarted) }
    LaunchedEffect(stage.number, progress.timerStarted) {
        goalsExpanded = !progress.timerStarted
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StageObjectiveCard(
            stage = stage,
            progress = progress,
            nextStage = nextStage,
            expanded = goalsExpanded,
            onToggle = { goalsExpanded = !goalsExpanded },
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(top = 10.dp)
                .tutorialTarget(TutorialTarget.StageGoals),
        )

        ClickerPage(
            state = progress.game,
            onTap = onTap,
            onBuyExtraClick = onBuyExtraClick,
            onBuyApprentice = onBuyApprentice,
            onBuyExtraHand = onBuyExtraHand,
            apprenticesAllowed = stage.allowsApprentices,
            showUnlockBanner = false, // shown in the objective card instead
            onBuyStageUpgrade = onBuyStageUpgrade,
            modifier = Modifier.weight(1f),
        )
    }

    if (showCompleted) {
        StageCompleteDialog(
            stage = stage,
            nextStage = nextStage,
            onNext = {
                showCompleted = false
                if (nextStage != null) onOpenNextStage() else onBackToTrail()
            },
            onBackToTrail = {
                showCompleted = false
                onBackToTrail()
            },
            onKeepPlaying = { showCompleted = false },
        )
    } else if (progress.failed) {
        StageFailedDialog(
            stage = stage,
            progress = progress,
            onRetry = onRetry,
            onBackToTrail = onBackToTrail,
        )
    }
}
