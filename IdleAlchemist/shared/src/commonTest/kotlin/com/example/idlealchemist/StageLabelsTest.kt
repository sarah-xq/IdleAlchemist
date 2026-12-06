/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist

import com.example.idlealchemist.feature.stage.objectiveSummaryLabel
import com.example.idlealchemist.feature.stage.overallGoalFraction
import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.GameStats
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.StageGoal
import com.example.idlealchemist.model.StageRestriction
import com.example.idlealchemist.model.TrailStage
import kotlin.test.Test
import kotlin.test.assertEquals

/** The one-line summary shown when the stage goal card is folded. */
class StageLabelsTest {

    private fun stage(goal: StageGoal, extra: List<StageGoal> = emptyList(), restrictions: List<StageRestriction> = emptyList()) =
        TrailStage(
            number = 5, title = "Test", element = "Fire", objective = "", reward = "",
            goal = goal, rewardEssence = 100, extraGoals = extra, restrictions = restrictions,
        )

    private fun progress(taps: Int = 0, points: Int = 0, started: Boolean = true) = LevelProgress(
        game = GameState(points = points, stats = GameStats(manualClicks = taps)),
        timerStarted = started,
    )

    @Test
    fun severalGoalsShowHowManyAreDoneAndTheTapsLeft() {
        val s = stage(StageGoal.Taps(10), listOf(StageGoal.HoldSparks(500)), listOf(StageRestriction.TapLimit(50)))

        assertEquals("1 of 2 goals · 38 taps left", objectiveSummaryLabel(s, progress(taps = 12, points = 12), null))
    }

    @Test
    fun oneGoalShowsItsOwnProgress() {
        assertEquals("4 / 10 taps", objectiveSummaryLabel(stage(StageGoal.Taps(10)), progress(taps = 4), null))
    }

    @Test
    fun timeLimitSaysItWaitsForTheFirstTap() {
        val s = stage(StageGoal.Taps(10), restrictions = listOf(StageRestriction.TimeLimit(90)))

        assertEquals("0 / 10 taps · 90s (starts on first tap)", objectiveSummaryLabel(s, progress(started = false), null))
    }

    @Test
    fun completedStageShowsItsReward() {
        val done = progress(taps = 10).copy(completed = true)

        assertEquals("Complete ✓ Crucible Trail finished · +100 Essence", objectiveSummaryLabel(stage(StageGoal.Taps(10)), done, null))
    }

    @Test
    fun overallProgressAveragesTheGoals() {
        val s = stage(StageGoal.Taps(10), listOf(StageGoal.HoldSparks(100)))

        assertEquals(0.75f, overallGoalFraction(s, progress(taps = 10, points = 50)))
    }
}
