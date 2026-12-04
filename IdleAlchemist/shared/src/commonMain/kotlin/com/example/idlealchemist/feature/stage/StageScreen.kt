package com.example.idlealchemist.feature.stage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.StageGoal
import com.example.idlealchemist.model.StageRestriction
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.model.UnlockNotice
import com.example.idlealchemist.ui.components.UnlockBanner
import com.example.idlealchemist.model.goalProgress
import com.example.idlealchemist.model.secondsLeft
import com.example.idlealchemist.model.tapsLeft
import com.example.idlealchemist.ui.screens.ClickerPage

/**
 * Plays one trail stage: the stage objective above that stage's own clicker game.
 *
 * The objective card keeps the same height whether the stage is in progress, complete, or
 * failed, so the cauldron below never changes size. Completion and failure are shown as
 * pop-up dialogs instead.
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

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        StageObjectiveCard(
            stage = stage,
            progress = progress,
            nextStage = nextStage,
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .padding(top = 10.dp),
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

/**
 * Shows the stage, every goal's progress, its restrictions, and one status line.
 *
 * Every row is always present, so the card's height never changes as the stage progresses.
 */
@Composable
private fun StageObjectiveCard(
    stage: TrailStage,
    progress: LevelProgress,
    nextStage: TrailStage?,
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
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "STAGE ${stage.number} · ${stage.element} · ${stage.title}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondary,
                )

                Text(
                    text = stage.objective,
                    style = MaterialTheme.typography.bodyMedium,
                )

                stage.goals.forEach { goal ->
                    val reached = progress.goalProgress(goal)
                    LinearProgressIndicator(
                        progress = { if (goal.target == 0) 1f else reached.toFloat() / goal.target },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text(
                        text = goalProgressLabel(goal, reached),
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

                // One line whose text changes in place: in progress, complete, or out of taps/time.
                Text(
                    text = when {
                        progress.completed && nextStage != null ->
                            "Complete ✓ Stage ${nextStage.number} unlocked · +${stage.rewardEssence} Essence"
                        progress.completed -> "Complete ✓ Crucible Trail finished · +${stage.rewardEssence} Essence"
                        progress.failed -> failureTitle(stage, progress)
                        else -> "Reward: +${stage.rewardEssence} Essence"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = if (progress.failed) colors.error else colors.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            AchievementToast(
                notice = progress.game.unlockNotice,
                modifier = Modifier.align(Alignment.TopCenter).padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
    }
}

/**
 * Slides an "achievement unlocked" banner in from the left over the top of the objective card,
 * then out to the right when the notice expires. It floats over the card, so nothing moves.
 */
@Composable
private fun AchievementToast(notice: UnlockNotice?, modifier: Modifier = Modifier) {
    // Keep the last notice so the banner still has text while it slides out.
    var lastNotice by remember { mutableStateOf(notice) }
    if (notice != null) lastNotice = notice

    AnimatedVisibility(
        visible = notice != null,
        modifier = modifier,
        enter = slideInHorizontally(tween(350)) { fullWidth -> -fullWidth } + fadeIn(tween(350)),
        exit = slideOutHorizontally(tween(350)) { fullWidth -> fullWidth } + fadeOut(tween(350)),
    ) {
        lastNotice?.let { UnlockBanner(it) }
    }
}

/**
 * Describes goal progress in words, e.g. "7 / 10 taps".
 *
 * @param goal Requirement being tracked.
 * @param reached Progress already capped at the goal's target.
 */
internal fun goalProgressLabel(goal: StageGoal, reached: Int): String = when (goal) {
    is StageGoal.Taps -> "$reached / ${goal.target} taps"
    is StageGoal.Combo -> "Best combo: $reached / ${goal.target} taps within ${goal.windowSeconds}s"
    is StageGoal.HoldSparks -> "Hold sparks: $reached / ${goal.target} at once"
    is StageGoal.BrewSparks -> "Sparks brewed: $reached / ${goal.target}"
    is StageGoal.BuyUpgrades -> buildList {
        if (goal.strongerStir > 0) add("Stronger Grip ×${goal.strongerStir}")
        if (goal.apprentices > 0) add("Apprentice ×${goal.apprentices}")
        if (goal.alembics > 0) add("Alembic ×${goal.alembics}")
    }.joinToString(prefix = "Upgrades: $reached / ${goal.target} (", separator = ", ", postfix = ")")
}

/**
 * Current state of every restriction, e.g. "12 taps left · No apprentices". A time limit says it
 * is waiting until the player's first move starts the clock.
 */
private fun restrictionsLabel(stage: TrailStage, progress: LevelProgress): String =
    stage.restrictions.joinToString(" · ") { restriction ->
        when (restriction) {
            is StageRestriction.TapLimit -> "${progress.tapsLeft(stage)} / ${restriction.maxTaps} taps left"
            is StageRestriction.TimeLimit ->
                if (progress.timerStarted) "${progress.secondsLeft(stage)}s left"
                else "${restriction.seconds}s (starts on first tap)"
            StageRestriction.NoApprentices -> "No apprentices"
            StageRestriction.NoPotions -> "No potions"
        }
    }

/**
 * Shown when a stage route cannot be played, for example a locked stage
 * restored from saved navigation.
 *
 * @param message Explanation shown to the player.
 * @param onBackToTrail Called to return to the stage map.
 */
@Composable
fun StageUnavailable(
    message: String,
    onBackToTrail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
            )

            OutlinedButton(onClick = onBackToTrail) {
                Text("Back to trail")
            }
        }
    }
}
