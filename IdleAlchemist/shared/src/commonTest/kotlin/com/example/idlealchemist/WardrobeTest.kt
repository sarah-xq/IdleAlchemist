package com.example.idlealchemist

import com.example.idlealchemist.data.TrailProgressRepository
import com.example.idlealchemist.feature.trail.CrucibleTrailStages
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.WardrobeItems
import com.example.idlealchemist.model.WardrobeSlot
import com.example.idlealchemist.model.availableEssence
import com.example.idlealchemist.model.equippedItem
import com.example.idlealchemist.model.isEquipped
import com.example.idlealchemist.model.loadoutTitle
import com.example.idlealchemist.model.owns
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Checks the wardrobe rules: the starter outfit is free, cosmetics cost Essence that has been
 * earned on the trail, buying wears the piece, and unowned pieces cannot be worn.
 */
class WardrobeTest {

    private val profileId = "alchemist-1"

    /** Repository whose alchemist has cleared every stage, so Essence is plentiful. */
    private fun richRepository(): TrailProgressRepository {
        val repository = TrailProgressRepository()
        val cleared = CrucibleTrailStages.associate { stage ->
            stage.number to LevelProgress(completed = true)
        }

        repository.restoreProgress(
            mapOf(profileId to ProfileProgress(levels = cleared)),
        )

        return repository
    }

    private fun progressOf(repository: TrailProgressRepository): ProfileProgress =
        repository.progress.value.getValue(profileId)

    @Test
    fun starterOutfitIsOwnedAndWorn() {
        val wardrobe = ProfileProgress().wardrobe

        assertEquals(5, WardrobeItems.all.count { item -> wardrobe.owns(item) })
        WardrobeSlot.entries.forEach { slot ->
            val worn = wardrobe.equippedItem(slot)
            assertTrue(worn != null, "every slot starts with a piece")
            assertTrue(wardrobe.owns(worn), "${worn?.name} is a starter piece")
        }
        assertEquals("Apprentice Alchemist", wardrobe.loadoutTitle())
    }

    @Test
    fun buyingACosmeticSpendsEarnedEssenceAndWearsIt() {
        val repository = richRepository()
        val item = WardrobeItems.StarweaverVestments
        val before = progressOf(repository).availableEssence(CrucibleTrailStages)

        assertTrue(before >= item.cost, "the test alchemist has enough Essence")
        assertTrue(repository.buyWardrobeItem(profileId, item.id))

        val after = progressOf(repository)
        assertTrue(after.wardrobe.owns(item))
        assertTrue(after.wardrobe.isEquipped(item))
        assertEquals(wardrobeItemCost(item.id), after.essenceSpent)
        assertEquals(
            before - item.cost,
            after.availableEssence(CrucibleTrailStages),
        )
    }

    @Test
    fun owningAPieceTwiceIsRejected() {
        val repository = richRepository()
        val item = WardrobeItems.GrimoireTome

        assertTrue(repository.buyWardrobeItem(profileId, item.id))
        val spent = progressOf(repository).essenceSpent

        assertFalse(repository.buyWardrobeItem(profileId, item.id))
        assertEquals(spent, progressOf(repository).essenceSpent)
    }

    @Test
    fun cosmeticsCostEarnedEssence() {
        val repository = TrailProgressRepository()

        assertFalse(
            repository.buyWardrobeItem(profileId, WardrobeItems.ArchmageMitre.id),
            "no stage has been cleared, so nothing can be bought",
        )
        assertFalse(progressOf(repository).wardrobe.owns(WardrobeItems.ArchmageMitre))
    }

    @Test
    fun unownedPiecesCannotBeWorn() {
        val repository = TrailProgressRepository()

        repository.equipWardrobeItem(profileId, WardrobeItems.GildedCoat.id)

        val wardrobe = progressOf(repository).wardrobe
        assertFalse(wardrobe.owns(WardrobeItems.GildedCoat))
        assertEquals(
            WardrobeItems.AcolyteRobes.id,
            wardrobe.equippedItem(WardrobeSlot.ROBES)?.id,
        )
    }

    @Test
    fun catalogueOffersVarietyInEverySlot() {
        assertEquals(
            WardrobeItems.all.size,
            WardrobeItems.all.map { item -> item.id }.distinct().size,
            "every cosmetic needs its own id",
        )

        WardrobeSlot.entries.forEach { slot ->
            val pieces = WardrobeItems.inSlot(slot)
            assertTrue(pieces.size >= 4, "${slot.label} has only ${pieces.size} pieces")
            assertTrue(
                pieces.any { item -> item.cost > 0 },
                "${slot.label} needs at least one piece to unlock",
            )
        }

        assertEquals(
            5,
            WardrobeItems.all.count { item -> item.cost == 0 },
            "only the starter outfit is free",
        )
    }

    @Test
    fun relicInTheOutfitRaisesTheLoadoutTitle() {
        val repository = richRepository()
        val mitre = WardrobeItems.ArchmageMitre

        assertTrue(repository.buyWardrobeItem(profileId, mitre.id))
        assertEquals(
            "High Archmage of the Crucible",
            progressOf(repository).wardrobe.loadoutTitle(),
        )
    }
}

private fun wardrobeItemCost(id: String): Long =
    (WardrobeItems.byId(id)?.cost ?: 0).toLong()
