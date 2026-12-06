/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist

import com.example.idlealchemist.model.BoardEntry
import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.GameStats
import com.example.idlealchemist.model.LeaderboardCategory
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.ProfileAchievements
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.achievementsGame
import com.example.idlealchemist.model.earnedLeaderboardAchievements
import com.example.idlealchemist.model.placeOn
import com.example.idlealchemist.model.totalStats
import com.example.idlealchemist.model.withAwarded
import com.example.idlealchemist.model.withUnlocks
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** Stage milestones, single-stage spark records, and global leaderboard places. */
class MilestoneAchievementTest {

    private fun completed(brewed: Int = 0) =
        LevelProgress(game = GameState(stats = GameStats(brewed = brewed)), completed = true)

    private fun owned(levels: Map<Int, LevelProgress>) =
        ProfileProgress(levels = levels).achievementsGame().withUnlocks().ownedAchievements

    // ---------- Stage milestones ----------

    @Test
    fun furthestStageIsTheHighestCompletedOne() {
        val profile = ProfileProgress(levels = (1..12).associateWith { completed() } + (13 to LevelProgress()))

        assertEquals(12, profile.totalStats().furthestStage)
    }

    @Test
    fun clearingStage10EarnsTheStageMilestonesUpTo10() {
        val owned = owned((1..10).associateWith { completed() })

        assertTrue("reach_5" in owned)
        assertTrue("reach_10" in owned)
        assertFalse("reach_20" in owned)
    }

    @Test
    fun debugStagesDoNotCountAsProgress() {
        assertEquals(0, ProfileProgress(levels = mapOf(903 to completed())).totalStats().furthestStage)
    }

    // ---------- Single-stage spark record ----------

    @Test
    fun sparksInOneStageKeepTheBestStage() {
        val profile = ProfileProgress(levels = mapOf(1 to completed(brewed = 30_000_000), 2 to completed(brewed = 25_000_000)))

        assertEquals(30_000_000, profile.totalStats().mostBrewedInOneStage)
        assertFalse("spark_supernova" in owned(profile.levels), "55M across two stages is not 50M in one")
    }

    @Test
    fun fiftyMillionInOneStageEarnsSparkSupernova() {
        assertTrue("spark_supernova" in owned(mapOf(1 to completed(brewed = 50_000_000))))
    }

    // ---------- Leaderboard places ----------

    private val stageBoard = listOf(BoardEntry("sov", 60), BoardEntry("om", 40), BoardEntry("will", 25), BoardEntry("jay", 4), BoardEntry("new", 0))

    @Test
    fun placeCountsAccountsStrictlyAhead() {
        assertEquals(1, placeOn(stageBoard, "sov"))
        assertEquals(3, placeOn(stageBoard, "will"))
        assertEquals(2, placeOn(listOf(BoardEntry("a", 9), BoardEntry("b", 4), BoardEntry("c", 4)), "c"), "ties share a place")
    }

    @Test
    fun nothingYetOrNotOnTheBoardHasNoPlace() {
        assertNull(placeOn(stageBoard, "new"))
        assertNull(placeOn(stageBoard, "someone-else"))
    }

    @Test
    fun firstOnOneBoardEarnsEveryPlaceUpToNumberOne() {
        val earned = earnedLeaderboardAchievements(mapOf(LeaderboardCategory.FurthestStage to stageBoard), "sov")

        assertEquals(setOf("top_ten", "podium", "number_one", "trailblazer"), earned)
    }

    @Test
    fun thirdPlaceEarnsThePodiumButNotNumberOne() {
        val earned = earnedLeaderboardAchievements(mapOf(LeaderboardCategory.FurthestStage to stageBoard), "will")

        assertEquals(setOf("top_ten", "podium"), earned)
    }

    @Test
    fun specificBoardAchievementsNeedThatBoard() {
        val boards = mapOf(
            LeaderboardCategory.FurthestStage to stageBoard,
            LeaderboardCategory.TotalTaps to listOf(BoardEntry("om", 30_000), BoardEntry("sov", 20_825)),
        )

        val earned = earnedLeaderboardAchievements(boards, "om")

        assertTrue("tireless_tapper" in earned)
        assertTrue("number_one" in earned, "#1 on any board counts")
        assertFalse("trailblazer" in earned, "but om is 2nd on Furthest stage")
    }

    @Test
    fun awardingAddsNewAchievementsAndAnnouncesOne() {
        val awarded = ProfileAchievements().withAwarded(setOf("number_one"))

        assertTrue("number_one" in awarded.owned)
        assertEquals("Top of the Charts", awarded.notice?.title)
    }

    @Test
    fun awardingSomethingAlreadyOwnedChangesNothing() {
        val owned = ProfileAchievements(owned = setOf("number_one"))

        assertSame(owned, owned.withAwarded(setOf("number_one")))
    }

    @Test
    fun placeAchievementsAreNeverEarnedFromStatsAlone() {
        val owned = owned((1..60).associateWith { completed(brewed = 60_000_000) })

        assertFalse("number_one" in owned)
        assertTrue("reach_60" in owned)
    }
}
