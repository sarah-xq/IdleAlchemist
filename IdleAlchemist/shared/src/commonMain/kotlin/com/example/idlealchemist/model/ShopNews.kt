/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.model

/**
 * IDs of shop items (Essence upgrades and potions) that unlock partway through the trail, have
 * been unlocked, and haven't been seen in the shop yet. Drives the Shop tab's "NEW" badge.
 */
fun ProfileProgress.newShopItems(): Set<String> {
    val regions = levels.regionsCleared()
    val perks = EssencePerks.all.filter { it.unlockAfterStage > 0 && it.isUnlocked(regions) }.map { it.id }
    val potions = Potions.all.filter { it.unlockAfterStage > 0 && it.isUnlocked(regions) }.map { it.id }
    return (perks + potions).toSet() - shopSeen
}
