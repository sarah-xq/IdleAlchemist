/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist

import com.example.idlealchemist.data.TrailProgressRepository
import com.example.idlealchemist.feature.trail.AvailableLevelMaps
import com.example.idlealchemist.feature.trail.CrucibleTrailStages
import com.example.idlealchemist.model.Achievements
import com.example.idlealchemist.model.ActivePotion
import com.example.idlealchemist.model.WardrobeState
import com.example.idlealchemist.model.DebugMapId
import com.example.idlealchemist.model.EssencePerks
import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.RoyalBundle
import com.example.idlealchemist.model.WardrobeItems
import com.example.idlealchemist.model.WardrobeSlot
import com.example.idlealchemist.model.at
import com.example.idlealchemist.model.continuousTrail
import com.example.idlealchemist.model.equippedItem
import com.example.idlealchemist.model.ownsRoyalBundle
import com.example.idlealchemist.model.regionsCleared
import com.example.idlealchemist.model.newShopItems
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Checks the 150-stage continuous trail, the growing Essence upgrades, and the Royal Alchemist
 * Bundle with its potion bag and exclusive crown.
 */
class RoyalBundleAndTrailTest {

    private val profileId = "alchemist-1"

    /** Every achievement reward marked as given, so these tests see only the bag changes they make. */
    private val allRewards = Achievements.all.map { it.id }.toSet()

    private fun repository(): TrailProgressRepository = TrailProgressRepository().apply {
        restoreProgress(mapOf(profileId to ProfileProgress(levels = mapOf(1 to LevelProgress()))))
    }

    private fun progressOf(repository: TrailProgressRepository): ProfileProgress =
        repository.progress.value.getValue(profileId)

    @Test
    fun theTrailRunsOneThroughOneHundredFiftyWithoutGaps() {
        val (trail, regions) = continuousTrail(AvailableLevelMaps.filter { it.id != DebugMapId })

        assertEquals((1..150).toList(), trail.levels.map { it.number })
        assertEquals(5, regions.size)
        assertEquals(listOf(1, 31, 61, 91, 121), regions.map { it.firstStage })
        // Stage 1 sits at the bottom, so it has the largest y; every stage is higher than the last.
        assertTrue(trail.levels.zipWithNext().all { (a, b) -> b.yPx < a.yPx })
        // Every stage's y lands inside its own region's band.
        trail.levels.forEach { stage ->
            val region = regions.at(stage.yPx)
            assertTrue(region != null && stage.number in region.firstStage..region.lastStage, "stage ${stage.number}")
        }
    }

    @Test
    fun newEssenceUpgradesGrowInPriceAndStopAtTheirMaximum() {
        val infusion = EssencePerks.EssenceInfusion
        val costs = (0 until infusion.maxLevel).map { level -> infusion.costOf(level)!! }

        assertEquals(infusion.baseCost, costs.first())
        assertTrue(costs.zipWithNext().all { (a, b) -> b > a }, "each level costs more than the last")
        assertNull(infusion.costOf(infusion.maxLevel))
    }

    @Test
    fun upgradeCapsRiseWithEachRegionBossBeaten() {
        val hands = EssencePerks.StrongerHands
        assertEquals(listOf(10, 20, 30, 40, 50, 60), (0..5).map { regions -> hands.capAt(regions) })
        assertNull(hands.costOf(10, hands.capAt(0)), "capped at 10 before stage 30 is beaten")
        assertEquals(EssencePerks.CheaperUpgrades.maxLevel, EssencePerks.CheaperUpgrades.capAt(5))
        // Infusion appears after stage 60 with its first 10 levels, then 10 more per region.
        assertEquals(listOf(10, 20, 30, 40), (2..5).map { EssencePerks.EssenceInfusion.capAt(it) })
    }

    @Test
    fun newUpgradesStayHiddenAndUnbuyableUntilUnlocked() {
        assertFalse(EssencePerks.MasterAlembics.isUnlocked(0))
        assertTrue(EssencePerks.MasterAlembics.isUnlocked(1))
        assertFalse(EssencePerks.EssenceInfusion.isUnlocked(1))
        assertTrue(EssencePerks.EssenceInfusion.isUnlocked(2))

        // Plenty of Essence from the first 29 stages, but stage 30's boss is not beaten yet.
        val levels = (1..29).associateWith { LevelProgress(completed = true) }
        val repository = TrailProgressRepository().apply {
            restoreProgress(mapOf(profileId to ProfileProgress(levels = levels)))
        }
        assertEquals(0, levels.regionsCleared())
        assertFalse(repository.buyPerk(profileId, EssencePerks.MasterAlembics.id))
        assertTrue(repository.buyPerk(profileId, EssencePerks.HeadStart.id))
    }

    @Test
    fun infusionAndMasterAlembicsRaiseSparks() {
        val base = GameState(alembicCount = 4)
        val boosted = base.copy(bonusPercent = 50, bonusAlembicPower = 2)

        assertEquals(base.autoGain * 3 / 2 + 4 * 2 * 3 / 2, boosted.autoGain)
        assertTrue(boosted.clickGain >= base.clickGain * 3 / 2)
    }

    @Test
    fun philosophersBrewDoublesTapsAndBrewing() {
        val base = GameState(clickPower = 3, apprenticeCount = 5)
        val brewed = base.copy(activePotions = listOf(ActivePotion("philosophers_brew", 60)))

        assertEquals(base.clickGain * 2, brewed.clickGain)
        assertEquals(base.autoGain * 2, brewed.autoGain)
        assertEquals(base.clickGain, brewed.copy(potionsBlocked = true).clickGain)
    }

    @Test
    fun bundleFillsThePotionBagAndWearsTheCrown() {
        val repository = repository()

        repository.buyRoyalBundle(profileId)

        val progress = progressOf(repository)
        // A starter deal: only the first three potions.
        assertEquals(mapOf("double_tap" to 2, "haste" to 2, "mega_tap" to 1), progress.potionBag)
        assertTrue(progress.activePotions.isEmpty(), "bundle potions wait in the bag until drunk")
        assertEquals(WardrobeItems.FortuneCrown.id, progress.wardrobe.equippedItem(WardrobeSlot.HATS)?.id)
        assertTrue(progress.ownsRoyalBundle())
    }

    @Test
    fun bundleCanOnlyBeBoughtOnce() {
        val repository = repository()
        repository.buyRoyalBundle(profileId)
        repository.buyRoyalBundle(profileId)

        assertEquals(RoyalBundle.potions, progressOf(repository).potionBag, "the second purchase gives nothing")
    }

    @Test
    fun bundleCostsLessThanItsContents() {
        // 2 Double Tap ($1.98) + 2 Haste ($3.98) + 1 Mega Tap ($2.99) + the crown ($4.99) = $13.94.
        assertEquals(1394, RoyalBundle.valueCents)
        assertTrue(RoyalBundle.PRICE_CENTS < RoyalBundle.valueCents)
        assertEquals(64, RoyalBundle.discountPercent)
    }

    @Test
    fun boughtPotionsWaitInTheBagUntilDrunk() {
        val repository = repository()

        repository.buyPotion(profileId, "double_tap")
        repository.buyPotion(profileId, "double_tap")

        assertEquals(mapOf("double_tap" to 2), progressOf(repository).potionBag)
        assertTrue(progressOf(repository).activePotions.isEmpty())
        assertTrue(repository.drinkFromBag(profileId, "double_tap"))
        assertEquals(30, progressOf(repository).activePotions.single().secondsLeft)
    }

    @Test
    fun lockedPotionsCantBeBoughtAndNewOnesAreFlaggedOnce() {
        val repository = repository()
        repository.buyPotion(profileId, "alembic_overdrive")
        assertTrue(progressOf(repository).potionBag.isEmpty(), "Overdrive isn't sold before stage 30")
        assertTrue(progressOf(repository).newShopItems().isEmpty())

        // Beating stage 30 unlocks Master Alembics and Alembic Overdrive.
        val cleared = (1..30).associateWith { LevelProgress(completed = true) }
        repository.restoreProgress(mapOf(profileId to ProfileProgress(levels = cleared, rewardsClaimed = allRewards)))
        assertEquals(setOf("master_alembics", "alembic_overdrive"), progressOf(repository).newShopItems())

        repository.markShopSeen(profileId)
        assertTrue(progressOf(repository).newShopItems().isEmpty(), "seen once, no longer new")
        repository.buyPotion(profileId, "alembic_overdrive")
        assertEquals(1, progressOf(repository).potionBag["alembic_overdrive"])
    }

    @Test
    fun drinkingFromTheBagActivatesOneAndEmptiesTheSlot() {
        val cleared = (1..60).associateWith { LevelProgress(completed = true) }
        val repository = TrailProgressRepository().apply {
            restoreProgress(mapOf(profileId to ProfileProgress(levels = cleared, rewardsClaimed = allRewards)))
        }
        repeat(2) { repository.buyPotion(profileId, "philosophers_brew") }

        repeat(2) { assertTrue(repository.drinkFromBag(profileId, "philosophers_brew")) }
        assertFalse(repository.drinkFromBag(profileId, "philosophers_brew"), "the bag had only two")

        val progress = progressOf(repository)
        assertFalse("philosophers_brew" in progress.potionBag)
        assertEquals(120, progress.activePotions.single { it.potionId == "philosophers_brew" }.secondsLeft)
    }

    @Test
    fun achievementRewardsGoInTheBagOnlyOnce() {
        val repository = repository()
        // Clearing stage 10 earns Sanctum Conqueror, which gives a Double Tap Potion.
        val cleared = (1..10).associateWith { LevelProgress(completed = true) }
        repository.restoreProgress(mapOf(profileId to ProfileProgress(levels = cleared)))
        repository.markShopSeen(profileId)

        assertEquals(1, progressOf(repository).potionBag["double_tap"])
        assertTrue("reach_10" in progressOf(repository).rewardsClaimed)

        // Deleting and re-earning it doesn't pay out again.
        repository.deleteAchievement(profileId, "reach_10")
        repository.markShopSeen(profileId)
        assertEquals(1, progressOf(repository).potionBag["double_tap"])
    }

    @Test
    fun lockedRewardPotionsBecomeMegaTaps() {
        val repository = repository()
        // Top of the Charts gives a Philosopher's Brew, which isn't sold before stage 60,
        // so a Mega Tap stands in for it.
        val profile = ProfileProgress(
            levels = mapOf(1 to LevelProgress()),
            achievements = com.example.idlealchemist.model.ProfileAchievements(owned = setOf("number_one")),
        )
        repository.restoreProgress(mapOf(profileId to profile))
        repository.markShopSeen(profileId)

        assertEquals(mapOf("mega_tap" to 1), progressOf(repository).potionBag)
    }

    @Test
    fun maxingUpgradesAndCollectingTheWardrobeEarnAchievements() {
        val maxed = EssencePerks.all.associate { it.id to it.maxLevel }
        val wardrobe = WardrobeState(owned = WardrobeItems.starterIds + WardrobeItems.essenceItems.map { it.id })
        val repository = TrailProgressRepository().apply {
            restoreProgress(mapOf(profileId to ProfileProgress(levels = mapOf(1 to LevelProgress()), perks = maxed, wardrobe = wardrobe)))
        }
        repository.markShopSeen(profileId)

        val owned = progressOf(repository).achievements.owned
        assertTrue(setOf("max_one_upgrade", "max_three_upgrades", "max_all_upgrades").all { it in owned })
        assertTrue(setOf("wardrobe_first", "wardrobe_half", "wardrobe_all").all { it in owned })
        assertFalse(WardrobeItems.FortuneCrown in WardrobeItems.essenceItems, "the crown doesn't count")
    }

    @Test
    fun theCrownCannotBeBoughtWithEssence() {
        val cleared = CrucibleTrailStages.associate { stage -> stage.number to LevelProgress(completed = true) }
        val repository = TrailProgressRepository().apply {
            restoreProgress(mapOf(profileId to ProfileProgress(levels = cleared, rewardsClaimed = allRewards)))
        }

        assertFalse(repository.buyWardrobeItem(profileId, WardrobeItems.FortuneCrown.id))
        assertFalse(WardrobeItems.FortuneCrown.id in progressOf(repository).wardrobe.owned)
    }
}
