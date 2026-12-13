/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist

import com.example.idlealchemist.data.TrailProgressRepository
import com.example.idlealchemist.model.ActivePotion
import com.example.idlealchemist.model.EssencePerks
import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.StageGoal
import com.example.idlealchemist.model.StageRestriction
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.model.afterBuyExtraHand
import com.example.idlealchemist.model.availableEssence
import com.example.idlealchemist.model.levelOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Harder stages: combined goals, restrictions with retry, and Essence upgrades.
 */
class StageRulesTest {

    private fun stage(
        number: Int,
        goal: StageGoal,
        extraGoals: List<StageGoal> = emptyList(),
        restrictions: List<StageRestriction> = emptyList(),
        rewardEssence: Int = 50,
    ) = TrailStage(
        number = number,
        title = "Stage $number",
        element = "Fire",
        objective = "",
        reward = "",
        goal = goal,
        rewardEssence = rewardEssence,
        extraGoals = extraGoals,
        restrictions = restrictions,
    )

    private fun repo(vararg stages: TrailStage) = TrailProgressRepository(stages.toList()) { 0L }

    private fun TrailProgressRepository.level(number: Int, profileId: String = "a"): LevelProgress =
        progress.value[profileId]?.levels?.get(number) ?: LevelProgress()

    private fun TrailProgressRepository.tapTimes(number: Int, times: Int) = repeat(times) { tap("a", number) }

    // ---------- Combined goals ----------

    @Test
    fun combinedGoalsNeedEveryGoal() {
        val repo = repo(stage(1, StageGoal.Taps(10), extraGoals = listOf(StageGoal.BuyUpgrades(strongerStir = 1))))

        repo.tapTimes(1, 10)

        assertFalse(repo.level(1).completed, "10 taps alone shouldn't finish a stage that also needs an upgrade")
    }

    @Test
    fun buyingTheLastRequiredUpgradeCompletesTheStage() {
        val repo = repo(stage(1, StageGoal.Taps(10), extraGoals = listOf(StageGoal.BuyUpgrades(strongerStir = 1))))
        repo.tapTimes(1, 10)

        repo.buyExtraClick("a", 1)

        assertTrue(repo.level(1).completed)
    }

    @Test
    fun holdSparksCountsSparksHeldNotSpent() {
        val repo = repo(stage(1, StageGoal.HoldSparks(15)))
        repo.tapTimes(1, 10)
        repo.buyExtraClick("a", 1) // spends all 10
        repo.tapTimes(1, 5) // 5 taps at 2 per tap = 10 held

        assertEquals(10, repo.level(1).game.points)
        assertFalse(repo.level(1).completed)
    }

    @Test
    fun brewSparksCountsApprenticeProduction() {
        val repo = repo(stage(1, StageGoal.BrewSparks(160)))
        repo.tapTimes(1, 150)
        repo.buyApprentice("a", 1)

        repeat(10) { repo.tick("a", 1) }

        assertTrue(repo.level(1).completed)
    }

    // ---------- Restrictions ----------

    @Test
    fun runningOutOfTapsFailsTheAttempt() {
        val repo = repo(stage(1, StageGoal.BrewSparks(20), restrictions = listOf(StageRestriction.TapLimit(10))))

        repo.tapTimes(1, 12)

        val level = repo.level(1)
        assertTrue(level.failed)
        assertFalse(level.completed)
        assertEquals(10, level.game.stats.manualClicks, "taps after failing are ignored")
    }

    @Test
    fun meetingTheGoalWithTheLastTapStillCounts() {
        val repo = repo(stage(1, StageGoal.BrewSparks(10), restrictions = listOf(StageRestriction.TapLimit(10))))

        repo.tapTimes(1, 10)

        assertTrue(repo.level(1).completed)
        assertFalse(repo.level(1).failed)
    }

    @Test
    fun retryStartsAFailedStageOver() {
        val repo = repo(stage(1, StageGoal.BrewSparks(20), restrictions = listOf(StageRestriction.TapLimit(10))))
        repo.tapTimes(1, 10)

        repo.retryStage("a", 1)

        val level = repo.level(1)
        assertFalse(level.failed)
        assertEquals(0, level.game.points)
        assertEquals(0, level.game.stats.manualClicks)
    }

    @Test
    fun runningOutOfTimeFailsTheAttempt() {
        val repo = repo(stage(1, StageGoal.BrewSparks(1000), restrictions = listOf(StageRestriction.TimeLimit(3))))
        repo.tapTimes(1, 1)

        repeat(3) { repo.tick("a", 1) }

        assertTrue(repo.level(1).failed)
    }

    @Test
    fun timerWaitsForTheFirstTap() {
        val repo = repo(stage(1, StageGoal.BrewSparks(1000), restrictions = listOf(StageRestriction.TimeLimit(3))))

        repeat(10) { repo.tick("a", 1) } // reading the goals before playing

        assertFalse(repo.level(1).failed)
        assertEquals(0, repo.level(1).elapsedSeconds)
        assertFalse(repo.level(1).timerStarted)
    }

    @Test
    fun firstTapStartsTheTimer() {
        val repo = repo(stage(1, StageGoal.BrewSparks(1000), restrictions = listOf(StageRestriction.TimeLimit(3))))
        repeat(5) { repo.tick("a", 1) }

        repo.tapTimes(1, 1)
        repeat(2) { repo.tick("a", 1) }

        assertTrue(repo.level(1).timerStarted)
        assertEquals(2, repo.level(1).elapsedSeconds)
        assertFalse(repo.level(1).failed)
    }

    @Test
    fun buyingAnUpgradeAlsoStartsTheTimer() {
        // Head Start sparks could otherwise buy apprentices that brew while the clock is paused.
        val repo = repoWithEssence()
        repo.buyPerk("a", EssencePerks.HeadStart.id) // stage 2 starts with 25 sparks
        repo.buyExtraClick("a", 2) // a 10-spark upgrade, bought before any tap

        repo.tick("a", 2)

        assertTrue(repo.level(2).timerStarted)
        assertEquals(1, repo.level(2).elapsedSeconds)
    }

    @Test
    fun retryWaitsForTheFirstTapAgain() {
        val repo = repo(stage(1, StageGoal.BrewSparks(1000), restrictions = listOf(StageRestriction.TimeLimit(3))))
        repo.tapTimes(1, 1)
        repeat(3) { repo.tick("a", 1) }

        repo.retryStage("a", 1)
        repeat(5) { repo.tick("a", 1) }

        assertFalse(repo.level(1).failed)
        assertEquals(0, repo.level(1).elapsedSeconds)
    }

    @Test
    fun noApprenticesStageRefusesToHire() {
        val repo = repo(stage(1, StageGoal.BrewSparks(10_000), restrictions = listOf(StageRestriction.NoApprentices)))
        repo.tapTimes(1, 150)

        repo.buyApprentice("a", 1)

        assertEquals(0, repo.level(1).game.apprenticeCount)
        assertEquals(150, repo.level(1).game.points)
    }

    @Test
    fun noPotionsStageIgnoresPotionBoosts() {
        val boosted = GameState(activePotions = listOf(ActivePotion("double_tap", 30)))

        assertEquals(2, boosted.clickGain)
        assertEquals(1, boosted.copy(potionsBlocked = true).clickGain)
    }

    @Test
    fun potionTimeIsSavedDuringANoPotionsStage() {
        val repo = repo(
            stage(1, StageGoal.Taps(1), restrictions = listOf(StageRestriction.NoPotions)),
            stage(2, StageGoal.BrewSparks(10_000)),
        )
        repo.tapTimes(1, 1) // clears stage 1, a no-potions stage
        repo.buyPotion("a", "double_tap") // 30s
        repo.drinkFromBag("a", "double_tap")

        repeat(10) { repo.tick("a", 1) }

        assertEquals(30, potions(repo).single().secondsLeft, "no time passes in a no-potions stage")
        repo.tapTimes(1, 1)
        assertEquals(2, repo.level(1).game.points, "and the potion doesn't boost taps there")
    }

    @Test
    fun savedPotionTimeIsUsedInTheNextStageThatAllowsIt() {
        val repo = repo(
            stage(1, StageGoal.Taps(1), restrictions = listOf(StageRestriction.NoPotions)),
            stage(2, StageGoal.BrewSparks(10_000)),
        )
        repo.tapTimes(1, 1)
        repo.buyPotion("a", "double_tap")
        repo.drinkFromBag("a", "double_tap")
        repeat(10) { repo.tick("a", 1) }

        repo.tapTimes(2, 1)
        repeat(5) { repo.tick("a", 2) }

        assertEquals(2, repo.level(2).game.points, "the potion doubles taps in stage 2")
        assertEquals(25, potions(repo).single().secondsLeft)
    }

    @Test
    fun potionCarriesIntoOtherStages() {
        val repo = repo(stage(1, StageGoal.Taps(1)), stage(2, StageGoal.BrewSparks(10_000)))
        repo.tapTimes(1, 1)
        repo.buyPotion("a", "double_tap") // bought while stage 1 was the last one played
        repo.drinkFromBag("a", "double_tap")

        repo.tapTimes(2, 3)

        assertEquals(6, repo.level(2).game.points)
    }

    @Test
    fun potionTimeOnlyRunsWhilePlaying() {
        val repo = repo(stage(1, StageGoal.BrewSparks(10_000)))
        repo.buyPotion("a", "double_tap")
        repo.drinkFromBag("a", "double_tap")

        // No ticks: the player is on the map or in the shop.
        assertEquals(30, potions(repo).single().secondsLeft)
        repeat(30) { repo.tick("a", 1) }
        assertTrue(potions(repo).isEmpty(), "used up after 30 seconds of play")
    }

    private fun potions(repo: TrailProgressRepository) = repo.progress.value.getValue("a").activePotions

    // ---------- Essence upgrades ----------

    private fun repoWithEssence(): TrailProgressRepository {
        val repo = repo(stage(1, StageGoal.Taps(1), rewardEssence = 100), stage(2, StageGoal.Taps(1000)))
        repo.tapTimes(1, 1) // completes stage 1: +100 Essence
        return repo
    }

    @Test
    fun perksCostEssenceEarnedFromStages() {
        val repo = repo(stage(1, StageGoal.Taps(1), rewardEssence = 100))
        assertFalse(repo.buyPerk("a", EssencePerks.StrongerHands.id), "no Essence before clearing a stage")

        repo.tapTimes(1, 1)

        assertTrue(repo.buyPerk("a", EssencePerks.StrongerHands.id))
        val profile = repo.progress.value.getValue("a")
        assertEquals(1, profile.perks.levelOf(EssencePerks.StrongerHands))
        assertEquals(40, profile.availableEssence(repo.stages)) // 100 earned - 60 spent
    }

    @Test
    fun cannotBuyAPerkWithoutEnoughEssence() {
        val repo = repoWithEssence()
        repo.buyPerk("a", EssencePerks.StrongerHands.id) // 60, leaves 40

        assertFalse(repo.buyPerk("a", EssencePerks.StrongerHands.id)) // level 2 costs 120
        assertEquals(1, repo.progress.value.getValue("a").perks.levelOf(EssencePerks.StrongerHands))
    }

    @Test
    fun strongerHandsAddsSparksPerTapInOtherStages() {
        val repo = repoWithEssence()
        repo.buyPerk("a", EssencePerks.StrongerHands.id)

        repo.tapTimes(2, 1)

        assertEquals(2, repo.level(2).game.points)
    }

    @Test
    fun headStartGivesSparksWhenAStageBegins() {
        val repo = repoWithEssence()
        repo.buyPerk("a", EssencePerks.HeadStart.id)

        repo.tapTimes(2, 1)

        assertEquals(26, repo.level(2).game.points) // 25 head start + 1 tap
    }

    @Test
    fun cheaperUpgradesLowerUpgradePrices() {
        val repo = repoWithEssence()
        repo.buyPerk("a", EssencePerks.CheaperUpgrades.id) // 90 of 100

        repo.tapTimes(2, 9)
        repo.buyExtraClick("a", 2) // 10% off a 10-spark upgrade = 9

        assertEquals(2, repo.level(2).game.clickPower)
        assertEquals(0, repo.level(2).game.points)
    }

    // ---------- Bug fix ----------

    @Test
    fun extraHandChecksItsOwnPrice() {
        // Used to compare against the Stronger Grip cost and let sparks go negative.
        val game = GameState(points = 40, extraClickCost = 10, extraHandCost = 50)

        assertSame(game, game.afterBuyExtraHand())
    }
}
