/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist

import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.StageGoal
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.model.earnedEssence
import kotlin.test.Test
import kotlin.test.assertEquals

/** Essence (map currency) comes only from completed stages' rewards, never from in-level Sparks. */
class EarnedEssenceTest {

    private val stages = listOf(
        TrailStage(1, "One", "Fire", "Tap 10", "Recipe", StageGoal.Taps(10), rewardEssence = 50),
        TrailStage(2, "Two", "Water", "Tap 25", "Recipe", StageGoal.Taps(25), rewardEssence = 75),
        TrailStage(3, "Three", "Earth", "Tap 50", "Recipe", StageGoal.Taps(50), rewardEssence = 90),
    )

    @Test
    fun newPlayerHasNoEssence() {
        assertEquals(0L, earnedEssence(stages, emptyMap()))
    }

    @Test
    fun completedStagesAddTheirRewards() {
        val levels = mapOf(
            1 to LevelProgress(completed = true),
            2 to LevelProgress(completed = true),
        )

        assertEquals(125L, earnedEssence(stages, levels))
    }

    @Test
    fun sparksInsideAStageDoNotCountAsEssence() {
        // Lots of sparks, but the stage isn't finished yet.
        val levels = mapOf(1 to LevelProgress(game = GameState(points = 9_999)))

        assertEquals(0L, earnedEssence(stages, levels))
    }

    @Test
    fun progressForStagesNotOnTheMapIsIgnored() {
        val levels = mapOf(
            3 to LevelProgress(completed = true),
            42 to LevelProgress(completed = true),
        )

        assertEquals(90L, earnedEssence(stages, levels))
    }
}
