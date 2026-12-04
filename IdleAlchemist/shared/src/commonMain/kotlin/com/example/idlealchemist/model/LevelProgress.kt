package com.example.idlealchemist.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * Everything saved for one stage of one alchemist.
 *
 * Each stage owns a separate clicker [game], so points, upgrades, and
 * apprentices start from zero in every new stage and are kept when the
 * player leaves and later returns.
 *
 * @property game The stage's own clicker game.
 * @property recentTapTimes Times of taps still inside the combo window,
 * in milliseconds. Only used by [StageGoal.Combo] stages.
 * @property bestCombo Most taps landed inside one combo window so far.
 * @property completed Whether every goal has been reached. Stays true after
 * replays, so the next stage never locks again.
 * @property elapsedSeconds Seconds played in this attempt, for [StageRestriction.TimeLimit].
 * @property timerStarted Whether the player has made their first move (a tap or a purchase)
 * in this attempt. The clock only runs after it, so players can read the goals first.
 * @property failed Whether this attempt ran out of taps or time first. A failed attempt
 * accepts no more input until the player retries.
 */
@Serializable
data class LevelProgress(
    val game: GameState = GameState(),
    @Transient val recentTapTimes: List<Long> = emptyList(),
    val bestCombo: Int = 0,
    val completed: Boolean = false,
    val elapsedSeconds: Int = 0,
    val timerStarted: Boolean = false,
    val failed: Boolean = false,
)

/**
 * Marks the player's first move in this attempt, which starts its clock. Purchases count as well
 * as taps, so sparks from Head Start can't be spent on apprentices that brew while time is paused.
 */
fun LevelProgress.startTimer(): LevelProgress = if (timerStarted) this else copy(timerStarted = true)

/**
 * One second passes in this attempt: counted toward a time limit only once the player has made
 * their first move, and never after the stage is complete.
 */
fun LevelProgress.afterSecond(): LevelProgress =
    if (timerStarted && !completed) copy(elapsedSeconds = elapsedSeconds + 1) else this

/** Where a stage stands for the player. */
enum class StageStatus {
    LOCKED,
    UNLOCKED,
    COMPLETED,
}

/**
 * How far one goal has progressed, capped at the goal's target.
 *
 * @param goal One requirement of the stage this progress belongs to.
 */
fun LevelProgress.goalProgress(goal: StageGoal): Int {
    val reached = when (goal) {
        is StageGoal.Taps -> game.stats.manualClicks
        is StageGoal.Combo -> bestCombo
        is StageGoal.HoldSparks -> game.points
        is StageGoal.BrewSparks -> game.stats.brewed
        is StageGoal.BuyUpgrades ->
            minOf(game.stats.extraClicksBought, goal.strongerStir) +
                minOf(game.stats.apprenticesHired, goal.apprentices) +
                minOf(game.stats.alembicsBuilt, goal.alembics)
    }
    return reached.coerceAtMost(goal.target)
}

/** Whether every goal of [stage] is met right now. */
fun LevelProgress.allGoalsMet(stage: TrailStage): Boolean =
    stage.goals.all { goal -> goalProgress(goal) >= goal.target }

/** Taps still allowed in this attempt, or null when [stage] has no tap limit. */
fun LevelProgress.tapsLeft(stage: TrailStage): Int? =
    stage.tapLimit?.let { limit -> (limit - game.stats.manualClicks).coerceAtLeast(0) }

/** Seconds still allowed in this attempt, or null when [stage] has no time limit. */
fun LevelProgress.secondsLeft(stage: TrailStage): Int? =
    stage.timeLimitSeconds?.let { limit -> (limit - elapsedSeconds).coerceAtLeast(0) }

/**
 * Marks the stage complete once every goal is met, or failed once a limit runs out first.
 *
 * Called after every change (tap, purchase, tick). Completion wins over failure, so meeting
 * the goals with the very last tap still counts.
 *
 * @param stage Stage this progress belongs to.
 */
fun LevelProgress.evaluated(stage: TrailStage): LevelProgress = when {
    completed -> this
    allGoalsMet(stage) -> copy(completed = true, failed = false)
    tapsLeft(stage) == 0 || secondsLeft(stage) == 0 -> copy(failed = true)
    else -> this
}

/**
 * Applies one tap at [nowMillis]: the stage's clicker gains sparks and, in stages with a
 * combo goal, the combo window moves forward. Completion is checked by [evaluated].
 *
 * @param stage Stage being played.
 * @param nowMillis Current time in milliseconds from any fixed starting point.
 */
fun LevelProgress.afterTap(stage: TrailStage, nowMillis: Long): LevelProgress {
    val tapped = copy(game = game.afterTap())
    val combo = stage.goals.filterIsInstance<StageGoal.Combo>().firstOrNull() ?: return tapped
    val windowStart = nowMillis - combo.windowSeconds * 1000L
    val inWindow = recentTapTimes.filter { time -> time > windowStart } + nowMillis
    return tapped.copy(
        recentTapTimes = inWindow,
        bestCombo = maxOf(bestCombo, inWindow.size),
    )
}

/**
 * Decides whether each stage can be played: the first stage can when [firstStageUnlocked],
 * and every later stage needs the stage before it completed.
 *
 * @param stages Stages in trail order.
 * @param levels Saved progress keyed by stage number.
 * @param firstStageUnlocked False for a map whose first stage waits on another map's boss.
 * @return Status of every stage, keyed by stage number.
 */
fun stageStatuses(
    stages: List<TrailStage>,
    levels: Map<Int, LevelProgress>,
    firstStageUnlocked: Boolean = true,
): Map<Int, StageStatus> = stages.withIndex().associate { (index, stage) ->
    val previousCompleted =
        if (index == 0) firstStageUnlocked else levels[stages[index - 1].number]?.completed == true

    stage.number to when {
        levels[stage.number]?.completed == true -> StageStatus.COMPLETED
        previousCompleted -> StageStatus.UNLOCKED
        else -> StageStatus.LOCKED
    }
}

/**
 * Essence the player has earned on a level map: the reward of every completed stage.
 *
 * Essence is the map-wide currency. It is separate from Sparks, which each stage's own
 * clicker game produces and which start again at 0 in every stage.
 *
 * @param stages Stages of the level map.
 * @param levels Saved progress keyed by stage number.
 * @return Sum of [TrailStage.rewardEssence] for the completed stages.
 */
fun earnedEssence(
    stages: List<TrailStage>,
    levels: Map<Int, LevelProgress>,
): Long = stages
    .filter { stage -> levels[stage.number]?.completed == true }
    .sumOf { stage -> stage.rewardEssence.toLong() }
