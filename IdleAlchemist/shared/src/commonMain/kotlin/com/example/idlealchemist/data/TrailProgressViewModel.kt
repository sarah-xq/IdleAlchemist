package com.example.idlealchemist.data

import androidx.lifecycle.ViewModel
import com.example.idlealchemist.model.ContactMessage
import com.example.idlealchemist.model.LevelMap
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.TrailStage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * Keeps level map progress and sent messages alive across rotation. One instance is shared by the
 * trail/map, stage, achievements, shop and contact screens.
 */
class TrailProgressViewModel : ViewModel() {
    private val repository = TrailProgressRepository()

    /** Saved trail progress keyed by profile ID. */
    val progress: StateFlow<Map<String, ProfileProgress>> = repository.progress

    /** Currently active level map ID. */
    val currentMapId: StateFlow<Int> = repository.currentMapId

    /** Currently active level map. */
    val currentLevelMap: LevelMap get() = repository.currentLevelMap

    /** All available level maps. */
    val availableMaps: List<LevelMap> get() = repository.availableMaps

    /** Selects a level map by its internal ID. */
    fun selectMap(mapId: Int) = repository.selectMap(mapId)

    /** Stages of every real map; Essence is counted across all of them. */
    val progressionStages: List<TrailStage> get() = repository.progressionStages

    /** Any map's stage by its number. */
    fun stageByNumber(stageNumber: Int): TrailStage? = repository.stageByNumber(stageNumber)

    /** The map holding [stageNumber]. */
    fun mapContaining(stageNumber: Int): LevelMap? = repository.mapContaining(stageNumber)

    /** Remembers that the alchemist finished or skipped a guided tour. */
    fun markTutorialSeen(profileId: String, tutorialId: String) = repository.markTutorialSeen(profileId, tutorialId)

    /** Gives the alchemist the Royal Alchemist Bundle after its mock payment. */
    fun buyRoyalBundle(profileId: String) = repository.buyRoyalBundle(profileId)

    /** Clears the shop's "NEW" badge once the alchemist has looked at the shop. */
    fun markShopSeen(profileId: String) = repository.markShopSeen(profileId)

    /** Drinks one potion from the alchemist's potion bag. */
    fun drinkFromBag(profileId: String, potionId: String) = repository.drinkFromBag(profileId, potionId)

    /** Shows every guided tour again. */
    fun replayTutorials(profileId: String) = repository.replayTutorials(profileId)

    /** Turns the background music on or off for one alchemist. */
    fun setMusicVolume(profileId: String, volume: Float) =
        repository.setMusicVolume(profileId, volume)

    /** Awards achievements earned outside the stages (leaderboard places) to the account's alchemists. */
    fun awardAchievements(profileIds: Collection<String>, achievementIds: Set<String>) =
        repository.awardAchievements(profileIds, achievementIds)

    /** Buys an upgrade unlocked by later stages. */
    fun buyStageUpgrade(profileId: String, stageNumber: Int, upgradeId: String) =
        repository.buyStageUpgrade(profileId, stageNumber, upgradeId)

    fun tap(profileId: String, stageNumber: Int) = repository.tap(profileId, stageNumber)
    fun buyExtraClick(profileId: String, stageNumber: Int) = repository.buyExtraClick(profileId, stageNumber)
    fun buyApprentice(profileId: String, stageNumber: Int) = repository.buyApprentice(profileId, stageNumber)
    fun buyPotion(profileId: String, potionId: String) = repository.buyPotion(profileId, potionId)
    fun tick(profileId: String, stageNumber: Int) = repository.tick(profileId, stageNumber)
    fun deleteAchievement(profileId: String, achievementId: String) =
        repository.deleteAchievement(profileId, achievementId)
    fun shopStage(profileId: String): Int = repository.shopStage(profileId)
    fun removeProfile(profileId: String) = repository.removeProfile(profileId)

    /** Account whose cloud save is loaded into this view model, so rotation doesn't reload it. */
    var loadedAccountId: String? = null

    fun restoreProgress(progress: Map<String, ProfileProgress>) = repository.restoreProgress(progress)

    private val _messages = MutableStateFlow<List<ContactMessage>>(emptyList())
    /** Every message sent from the Contact form, oldest first. */
    val messages: StateFlow<List<ContactMessage>> = _messages

    private var nextMessageId = 1

    /** Mock send: stores the message and returns its id so the screen can open it. */
    fun sendMessage(name: String, email: String, subject: String, message: String, screenshotLink: String): Int {
        val id = nextMessageId++
        val sent = ContactMessage(id, name.trim(), email.trim(), subject.trim(), message.trim(), screenshotLink.trim())
        _messages.update { it + sent }
        return id
    }

    fun removeMessage(id: Int) = _messages.update { list -> list.filterNot { it.id == id } }

    fun buyExtraHand(profileId: String, stageNumber: Int) = repository.buyExtraHand(profileId, stageNumber)

    /** Restarts a stage after running out of taps or time. */
    fun retryStage(profileId: String, stageNumber: Int) = repository.retryStage(profileId, stageNumber)

    /** Buys the next level of an Essence upgrade; false when the alchemist can't afford it. */
    fun buyPerk(profileId: String, perkId: String): Boolean = repository.buyPerk(profileId, perkId)

    /** Buys a wardrobe cosmetic with Essence and wears it; false when it can't be bought. */
    fun buyWardrobeItem(profileId: String, itemId: String): Boolean =
        repository.buyWardrobeItem(profileId, itemId)

    /** Wears a wardrobe cosmetic the alchemist already owns. */
    fun equipWardrobeItem(profileId: String, itemId: String) =
        repository.equipWardrobeItem(profileId, itemId)
}
