/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist

import com.example.idlealchemist.data.TrailProgressRepository
import com.example.idlealchemist.feature.trail.AvailableLevelMaps
import com.example.idlealchemist.feature.trail.FrostpineLevelMap
import com.example.idlealchemist.feature.trail.PinewoodsLevelMap
import com.example.idlealchemist.model.EssencePerks
import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.LevelMap
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.StageGoal
import com.example.idlealchemist.model.StageStatus
import com.example.idlealchemist.model.StageUpgrades
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.model.afterBuyStageUpgrade
import com.example.idlealchemist.model.goalProgress
import com.example.idlealchemist.model.statuses
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** The second map (Frostpine Heights) and the upgrades later stages unlock. */
class FrostpineTest {

    private fun stage(number: Int, goal: StageGoal = StageGoal.Taps(1), reward: Int = 100) = TrailStage(
        number = number,
        title = "Stage $number",
        element = "Water",
        objective = "",
        reward = "",
        goal = goal,
        rewardEssence = reward,
    )

    private val firstMap = LevelMap(id = 1, worldName = "First", levels = listOf(stage(1), stage(2)))
    private val secondMap = LevelMap(
        id = 2,
        worldName = "Second",
        levels = listOf(stage(3), stage(4, StageGoal.Taps(1000))),
        unlockAfterStage = 2,
    )

    private fun repo() = TrailProgressRepository(availableMaps = listOf(firstMap, secondMap), nowMillis = { 0L })

    private fun TrailProgressRepository.level(number: Int): LevelProgress =
        progress.value["a"]?.levels?.get(number) ?: LevelProgress()

    // ---------- Second map ----------

    @Test
    fun secondMapStaysLockedUntilTheFirstMapsBossIsBeaten() {
        val repo = repo()

        repo.tap("a", 3)

        assertEquals(0, repo.level(3).game.stats.manualClicks)
        assertEquals(StageStatus.LOCKED, secondMap.statuses(emptyMap())[3])
    }

    @Test
    fun beatingTheFirstMapOpensTheSecondMap() {
        val repo = repo()
        repo.tap("a", 1)
        repo.tap("a", 2)

        repo.tap("a", 3)

        assertTrue(repo.level(3).completed)
    }

    @Test
    fun essenceCarriesOverToTheSecondMap() {
        val repo = repo()
        repo.tap("a", 1) // +100 Essence on the first map
        repo.selectMap(2)

        assertTrue(repo.buyPerk("a", EssencePerks.StrongerHands.id))
    }

    @Test
    fun stageNumbersAreUniqueAcrossEveryMap() {
        val numbers = AvailableLevelMaps.flatMap { map -> map.levels.map { it.number } }

        assertEquals(numbers.size, numbers.toSet().size)
    }

    @Test
    fun frostpineOpensAfterThePinewoodsBoss() {
        assertEquals(PinewoodsLevelMap.levels.last().number, FrostpineLevelMap.unlockAfterStage)
        assertEquals(31, FrostpineLevelMap.levels.first().number)
    }

    // ---------- Stage-unlocked upgrades ----------

    @Test
    fun alembicCannotBeBoughtBeforeStage11() {
        val game = GameState(points = 10_000, stageNumber = 10)

        assertSame(game, game.afterBuyStageUpgrade(StageUpgrades.Alembic))
    }

    @Test
    fun alembicBrewsFiveSparksPerSecond() {
        val game = GameState(points = 400, stageNumber = 11).afterBuyStageUpgrade(StageUpgrades.Alembic)

        assertEquals(1, game.alembicCount)
        assertEquals(0, game.points)
        assertEquals(5, game.autoGain)
        assertEquals(1, game.stats.alembicsBuilt)
    }

    @Test
    fun alembicGoalCountsAlembicsBuilt() {
        val game = GameState(points = 400, stageNumber = 11).afterBuyStageUpgrade(StageUpgrades.Alembic)

        assertEquals(1, LevelProgress(game = game).goalProgress(StageGoal.BuyUpgrades(alembics = 2)))
    }

    @Test
    fun emberBellowsBoostsAllSparksByAQuarter() {
        val game = GameState(points = 1500, stageNumber = 21, alembicCount = 4)
            .afterBuyStageUpgrade(StageUpgrades.EmberBellows)

        assertEquals(25, game.autoGain) // 20 per second + 25%
    }

    @Test
    fun transmutationCircleAddsASecondOfBrewingToEveryTap() {
        val game = GameState(points = 4000, stageNumber = 35, apprenticeCount = 2)
            .afterBuyStageUpgrade(StageUpgrades.TransmutationCircle)

        assertEquals(3, game.clickGain) // 1 per tap + 2 per second of apprentices
    }

    @Test
    fun repositoryOnlySellsUnlockedUpgradesInTheirStage() {
        val repo = repo()
        repo.tap("a", 1)

        repo.buyStageUpgrade("a", 1, StageUpgrades.Alembic.id)

        assertEquals(0, repo.level(1).game.alembicCount)
    }
}
