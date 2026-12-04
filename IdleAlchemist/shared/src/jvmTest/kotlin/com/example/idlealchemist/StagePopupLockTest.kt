/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.example.idlealchemist.feature.stage.StageCompleteDialog
import com.example.idlealchemist.feature.stage.StageFailedDialog
import com.example.idlealchemist.feature.stage.StagePopupLockMillis
import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.GameStats
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.StageGoal
import com.example.idlealchemist.model.StageRestriction
import com.example.idlealchemist.model.TrailStage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The stage pop-ups ignore taps for a moment after appearing, so a player tapping the cauldron
 * quickly can't skip to the next stage, leave, or retry by accident.
 */
@OptIn(ExperimentalTestApi::class)
class StagePopupLockTest {

    private fun stage(number: Int, restrictions: List<StageRestriction> = emptyList()) = TrailStage(
        number = number,
        title = "Stage $number",
        element = "Fire",
        objective = "",
        reward = "",
        goal = StageGoal.Taps(10),
        rewardEssence = 50,
        restrictions = restrictions,
    )

    @Test
    fun completePopupButtonsAreLockedAtFirst() = runComposeUiTest {
        mainClock.autoAdvance = false
        var opened = false
        setContent {
            StageCompleteDialog(stage(1), stage(2), onNext = { opened = true }, onBackToTrail = {}, onKeepPlaying = {})
        }

        onNodeWithText("Continue to Stage 2").assertIsNotEnabled()
        onNodeWithText("Back to trail").assertIsNotEnabled()
        onNodeWithText("Keep playing").assertIsNotEnabled()
        onNodeWithText("Continue to Stage 2").performClick()

        assertFalse(opened, "a tap during the lock must not open the next stage")
    }

    @Test
    fun completePopupButtonsWorkAfterTheLock() = runComposeUiTest {
        mainClock.autoAdvance = false
        var opened = false
        setContent {
            StageCompleteDialog(stage(1), stage(2), onNext = { opened = true }, onBackToTrail = {}, onKeepPlaying = {})
        }

        mainClock.advanceTimeBy(StagePopupLockMillis + 100L)
        onNodeWithText("Continue to Stage 2").assertIsEnabled().performClick()

        assertTrue(opened)
    }

    @Test
    fun lockBarShowsUntilTheButtonsUnlock() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            StageCompleteDialog(stage(1), stage(2), onNext = {}, onBackToTrail = {}, onKeepPlaying = {})
        }

        onNodeWithText("Get ready…").assertExists()
        mainClock.advanceTimeBy(StagePopupLockMillis + 100L)
        onNodeWithText("Get ready…").assertDoesNotExist()
    }

    @Test
    fun failedPopupRetryIsLockedThenWorks() = runComposeUiTest {
        mainClock.autoAdvance = false
        var retries = 0
        val limited = stage(1, listOf(StageRestriction.TapLimit(10)))
        val outOfTaps = LevelProgress(game = GameState(stats = GameStats(manualClicks = 10)), failed = true)
        setContent {
            StageFailedDialog(limited, outOfTaps, onRetry = { retries++ }, onBackToTrail = {})
        }

        onNodeWithText("Retry").performClick()
        assertEquals(0, retries, "a tap during the lock must not restart the stage")

        mainClock.advanceTimeBy(StagePopupLockMillis + 100L)
        onNodeWithText("Retry").assertIsEnabled().performClick()
        assertEquals(1, retries)
    }
}
