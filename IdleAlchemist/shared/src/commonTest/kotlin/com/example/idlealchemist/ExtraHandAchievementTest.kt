/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist

import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.achievementsGame
import com.example.idlealchemist.model.afterBuyExtraHand
import com.example.idlealchemist.model.totalStats
import com.example.idlealchemist.model.withUnlocks
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** "Baby With 17 Arms" and the other Extra Hand achievements. */
class ExtraHandAchievementTest {

    /** A stage's game after buying [hands] Extra Hands (with more than enough sparks). */
    private fun stageWithHands(hands: Int): LevelProgress {
        var game = GameState(points = 1_000_000_000)
        repeat(hands) { game = game.afterBuyExtraHand() }
        return LevelProgress(game = game)
    }

    private fun owned(vararg stages: LevelProgress): Set<String> {
        val profile = ProfileProgress(levels = stages.withIndex().associate { (i, level) -> i + 1 to level })
        return profile.achievementsGame().withUnlocks().ownedAchievements
    }

    @Test
    fun buyingAnExtraHandIsCounted() {
        val stats = stageWithHands(3).game.stats

        assertEquals(3, stats.extraHandsBought)
        assertEquals(3, stats.mostExtraHandsInOneStage)
    }

    @Test
    fun seventeenExtraHandsInOneStageEarnsBabyWith17Arms() {
        assertTrue("baby_17_arms" in owned(stageWithHands(17)))
    }

    @Test
    fun sixteenIsNotEnough() {
        assertFalse("baby_17_arms" in owned(stageWithHands(16)))
    }

    @Test
    fun handsSpreadOverSeveralStagesDoNotCount() {
        val owned = owned(stageWithHands(9), stageWithHands(8))

        assertFalse("baby_17_arms" in owned, "17 hands across two stages is not 17 in one stage")
        assertTrue("helping_hand" in owned, "but every Extra Hand still counts toward the totals")
    }

    @Test
    fun combinedStatsKeepTheBestStageForTheRecord() {
        val profile = ProfileProgress(levels = mapOf(1 to stageWithHands(9), 2 to stageWithHands(8)))

        assertEquals(17, profile.totalStats().extraHandsBought)
        assertEquals(9, profile.totalStats().mostExtraHandsInOneStage)
    }

    @Test
    fun aFailedPurchaseCountsNothing() {
        val broke = GameState(points = 0).afterBuyExtraHand()

        assertEquals(0, broke.stats.extraHandsBought)
    }
}
