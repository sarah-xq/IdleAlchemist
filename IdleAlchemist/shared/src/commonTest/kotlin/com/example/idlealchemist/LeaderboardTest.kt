/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist

import com.example.idlealchemist.cloud.LeaderboardRow
import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.GameStats
import com.example.idlealchemist.model.LeaderboardCategory
import com.example.idlealchemist.model.LeaderboardStats
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.StageGoal
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.model.leaderboardStatsOf
import com.example.idlealchemist.ui.screens.formatValue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The numbers each account shows on the global leaderboard. */
class LeaderboardTest {

    private fun stage(number: Int, reward: Int = 100) = TrailStage(
        number = number,
        title = "Stage $number",
        element = "Fire",
        objective = "",
        reward = "",
        goal = StageGoal.Taps(1),
        rewardEssence = reward,
    )

    private val stages = (1..5).map { stage(it) }

    private fun profile(id: String, alias: String) =
        AlchemistProfile(id = id, alias = alias, elementalAffinity = "Fire", motto = "m", avatarUrl = "https://example.com/a.png")

    private fun level(completed: Boolean, brewed: Int = 0, taps: Int = 0) = LevelProgress(
        game = GameState(stats = GameStats(manualClicks = taps, brewed = brewed)),
        completed = completed,
    )

    @Test
    fun noAlchemistsMeansNoLeaderboardEntry() {
        assertNull(leaderboardStatsOf(emptyList(), emptyMap(), stages))
    }

    @Test
    fun accountShowsItsFurthestAlchemist() {
        val profiles = listOf(profile("a", "Ash"), profile("b", "Brine"))
        val progress = mapOf(
            "a" to ProfileProgress(levels = mapOf(1 to level(true), 2 to level(true))),
            "b" to ProfileProgress(levels = (1..4).associateWith { level(true) }),
        )

        val stats = leaderboardStatsOf(profiles, progress, stages)!!

        assertEquals("Brine", stats.displayName)
        assertEquals(4, stats.furthestStage)
        assertEquals(400, stats.essenceEarned)
    }

    @Test
    fun mostSparksIsTheBestSingleStageAndTapsAreSummed() {
        val profiles = listOf(profile("a", "Ash"), profile("b", "Brine"))
        val progress = mapOf(
            "a" to ProfileProgress(levels = mapOf(1 to level(true, brewed = 500, taps = 30))),
            "b" to ProfileProgress(levels = mapOf(1 to level(true, brewed = 900, taps = 20), 2 to level(false, brewed = 100, taps = 5))),
        )

        val stats = leaderboardStatsOf(profiles, progress, stages)!!

        assertEquals(900, stats.bestStageSparks)
        assertEquals(55, stats.totalTaps)
    }

    @Test
    fun debugStagesDoNotCount() {
        val progress = mapOf("a" to ProfileProgress(levels = mapOf(901 to level(true, brewed = 99_999, taps = 50))))

        val stats = leaderboardStatsOf(listOf(profile("a", "Ash")), progress, stages)!!

        assertEquals(0, stats.furthestStage)
        assertEquals(0, stats.bestStageSparks)
        assertEquals(0, stats.totalTaps)
    }

    @Test
    fun longNamesAreTrimmedForTheTable() {
        val stats = LeaderboardStats("x".repeat(60), 1, 0, 0, 0)

        assertEquals(LeaderboardRow.MaxNameLength, LeaderboardRow.of("id", stats).displayName.length)
    }

    @Test
    fun valuesAreFormattedPerCategory() {
        assertEquals("Stage 24", formatValue(24, LeaderboardCategory.FurthestStage))
        assertEquals("No stage yet", formatValue(0, LeaderboardCategory.FurthestStage))
        assertEquals("12.3K sparks", formatValue(12_345, LeaderboardCategory.BestStageSparks))
        assertEquals("1.2B taps", formatValue(1_234_567_890L, LeaderboardCategory.TotalTaps))
    }
}
