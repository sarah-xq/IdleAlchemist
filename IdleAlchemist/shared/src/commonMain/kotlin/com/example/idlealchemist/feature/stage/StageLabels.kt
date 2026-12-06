/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.stage

import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.StageGoal
import com.example.idlealchemist.model.StageRestriction
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.model.goalProgress
import com.example.idlealchemist.model.secondsLeft
import com.example.idlealchemist.model.tapsLeft

/*
 * The words the stage objective card shows. Plain functions, so the card's composables stay
 * short and the wording can be tested without a screen.
 */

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
internal fun restrictionsLabel(stage: TrailStage, progress: LevelProgress): String =
    stage.restrictions.joinToString(" · ") { restriction ->
        when (restriction) {
            is StageRestriction.TapLimit -> "${progress.tapsLeft(stage)} / ${restriction.maxTaps} taps left"
            is StageRestriction.TimeLimit -> timeLimitLabel(restriction, progress, stage)
            StageRestriction.NoApprentices -> "No apprentices"
            StageRestriction.NoPotions ->
                if (progress.game.activePotions.isEmpty()) "No potions" else "No potions (yours are paused)"
        }
    }

/** The card's status line: the reward, the completion, or which limit ran out. */
internal fun stageStatusLabel(stage: TrailStage, progress: LevelProgress, nextStage: TrailStage?): String = when {
    progress.completed && nextStage != null ->
        "Complete ✓ Stage ${nextStage.number} unlocked · +${stage.rewardEssence} Essence"
    progress.completed -> "Complete ✓ Crucible Trail finished · +${stage.rewardEssence} Essence"
    progress.failed -> failureTitle(stage, progress)
    else -> "Reward: +${stage.rewardEssence} Essence"
}

/** How far through each goal the player is, from 0 to 1. */
internal fun goalFraction(goal: StageGoal, progress: LevelProgress): Float =
    if (goal.target == 0) 1f else (progress.goalProgress(goal).toFloat() / goal.target).coerceIn(0f, 1f)

/** Overall progress for the folded card: the average of every goal's progress. */
internal fun overallGoalFraction(stage: TrailStage, progress: LevelProgress): Float =
    stage.goals.map { goalFraction(it, progress) }.average().toFloat()

/**
 * The folded card's one line, e.g. "2 of 3 goals · 120 taps left". A stage with one goal shows
 * that goal's own progress instead, and a finished or failed stage shows its status.
 */
internal fun objectiveSummaryLabel(stage: TrailStage, progress: LevelProgress, nextStage: TrailStage?): String {
    if (progress.completed || progress.failed) return stageStatusLabel(stage, progress, nextStage)
    val goals = stage.goals
    val goalsPart = if (goals.size == 1) {
        goalProgressLabel(goals.single(), progress.goalProgress(goals.single()))
    } else {
        "${goals.count { goalFraction(it, progress) >= 1f }} of ${goals.size} goals"
    }
    val limitPart = when {
        stage.tapLimit != null -> "${progress.tapsLeft(stage)} taps left"
        stage.timeLimitSeconds != null -> stage.restrictions.filterIsInstance<StageRestriction.TimeLimit>()
            .first().let { timeLimitLabel(it, progress, stage) }
        else -> null
    }
    return listOfNotNull(goalsPart, limitPart).joinToString(" · ")
}

/** "87s left", or "90s (starts on first tap)" before the player's first move. */
private fun timeLimitLabel(limit: StageRestriction.TimeLimit, progress: LevelProgress, stage: TrailStage): String =
    if (progress.timerStarted) "${progress.secondsLeft(stage)}s left" else "${limit.seconds}s (starts on first tap)"
