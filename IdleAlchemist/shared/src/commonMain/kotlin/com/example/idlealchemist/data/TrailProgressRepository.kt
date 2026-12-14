package com.example.idlealchemist.data

import com.example.idlealchemist.feature.trail.AvailableLevelMaps
import com.example.idlealchemist.feature.trail.CrucibleTrailStages
import com.example.idlealchemist.model.DebugMapId
import com.example.idlealchemist.model.LevelMap
import com.example.idlealchemist.model.StageUpgrades
import com.example.idlealchemist.model.afterBuyStageUpgrade
import com.example.idlealchemist.model.statuses
import com.example.idlealchemist.model.withPerks
import com.example.idlealchemist.model.levelOf
import com.example.idlealchemist.model.regionsCleared
import com.example.idlealchemist.model.newShopItems
import com.example.idlealchemist.model.withAchievementRewards
import com.example.idlealchemist.model.headStartSparks
import com.example.idlealchemist.model.evaluated
import com.example.idlealchemist.model.afterSecond
import com.example.idlealchemist.model.startTimer
import com.example.idlealchemist.model.availableEssence
import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.EssencePerks
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.StageStatus
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.model.WardrobeItems
import com.example.idlealchemist.model.achievementsGame
import com.example.idlealchemist.model.afterBuyApprentice
import com.example.idlealchemist.model.afterBuyExtraClick
import com.example.idlealchemist.model.afterBuyExtraHand
import com.example.idlealchemist.model.Potions
import com.example.idlealchemist.model.Potion
import com.example.idlealchemist.model.RoyalBundle
import com.example.idlealchemist.model.ownsRoyalBundle
import com.example.idlealchemist.model.withAwarded
import com.example.idlealchemist.model.seenTutorials
import com.example.idlealchemist.model.Tutorials
import com.example.idlealchemist.model.countedDown
import com.example.idlealchemist.model.plusPotion
import com.example.idlealchemist.model.afterDeleteAchievement
import com.example.idlealchemist.model.afterTap
import com.example.idlealchemist.model.afterTick
import com.example.idlealchemist.model.owns
import com.example.idlealchemist.model.withAchievements
import com.example.idlealchemist.model.withUnlocks
import kotlin.time.TimeSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Keeps every alchemist's progress through level maps for the session.
 *
 * Progress is stored per profile and per stage, so each stage is a
 * separate clicker game that resumes where the player left it.
 * Achievements are earned per profile from every stage combined. Actions
 * on a locked or unknown stage are ignored.
 *
 * @property availableMaps All loaded level maps available in the application.
 * @param nowMillis Clock used for combo windows; replaceable in tests.
 */
class TrailProgressRepository(
    val availableMaps: List<LevelMap> = AvailableLevelMaps,
    initialMapId: Int = 1,
    private val nowMillis: () -> Long = monotonicMillis(),
) {
    /** Secondary constructor allowing stage list initialization for tests. */
    constructor(
        stages: List<TrailStage>,
        nowMillis: () -> Long = monotonicMillis(),
    ) : this(
        availableMaps = listOf(LevelMap(id = 1, worldName = "The Alchemist's Tome: Pinewoods", levels = stages)),
        initialMapId = 1,
        nowMillis = nowMillis,
    )

    private val mutableProgress =
        MutableStateFlow<Map<String, ProfileProgress>>(emptyMap())

    /** Saved trail progress keyed by profile ID. */
    val progress: StateFlow<Map<String, ProfileProgress>> =
        mutableProgress.asStateFlow()

    private val _currentMapId = MutableStateFlow(initialMapId)

    /** Currently active internal level map ID. */
    val currentMapId: StateFlow<Int> = _currentMapId.asStateFlow()

    /** Currently active level map. */
    val currentLevelMap: LevelMap
        get() = availableMaps.firstOrNull { it.id == _currentMapId.value } ?: availableMaps.first()

    /** Stages of the currently active level map. */
    val stages: List<TrailStage>
        get() = currentLevelMap.levels

    /**
     * Stages of every real map (not the debug map), in play order. Essence is earned and spent
     * across all of them, so it carries from one map to the next.
     */
    val progressionStages: List<TrailStage>
        get() = availableMaps.filter { it.id != DebugMapId }.flatMap { it.levels }

    /** The map holding [stageNumber]; stage numbers are unique across maps. */
    fun mapContaining(stageNumber: Int): LevelMap? =
        availableMaps.firstOrNull { map -> map.levels.any { it.number == stageNumber } }

    /** Any map's stage by its number. */
    fun stageByNumber(stageNumber: Int): TrailStage? =
        mapContaining(stageNumber)?.levels?.firstOrNull { it.number == stageNumber }

    /** Switches the active level map by its internal level map ID. */
    fun selectMap(mapId: Int) {
        if (availableMaps.any { it.id == mapId }) {
            _currentMapId.value = mapId
        }
    }

    /**
     * Applies a tap to the stage's game and checks its goal.
     *
     * @param profileId Alchemist playing the stage.
     * @param stageNumber Stage being played.
     */
    fun tap(profileId: String, stageNumber: Int) {
        val stage = stageByNumber(stageNumber) ?: return
        val now = nowMillis()
        updateLevel(profileId, stageNumber) { level -> level.afterTap(stage, now).startTimer() }
    }

    /** Buys an extra click inside one stage's game. */
    fun buyExtraClick(profileId: String, stageNumber: Int) =
        updateLevel(profileId, stageNumber) { level ->
            level.copy(game = level.game.afterBuyExtraClick()).startTimer()
        }

    /** Hires an apprentice inside one stage's game, unless the stage forbids apprentices. */
    fun buyApprentice(profileId: String, stageNumber: Int) {
        val stage = stageByNumber(stageNumber) ?: return
        if (!stage.allowsApprentices) return
        updateLevel(profileId, stageNumber) { level ->
            level.copy(game = level.game.afterBuyApprentice()).startTimer()
        }
    }

    fun buyExtraHand(profileId: String, stageNumber: Int) =
        updateLevel(profileId, stageNumber) { level ->
            level.copy(game = level.game.afterBuyExtraHand()).startTimer()
        }

    /**
     * Buys an upgrade that later stages unlock (see [StageUpgrades]). Ignored in stages before
     * its unlock stage.
     *
     * @param upgradeId ID of the [StageUpgrades] entry.
     */
    fun buyStageUpgrade(profileId: String, stageNumber: Int, upgradeId: String) {
        val upgrade = StageUpgrades.byId(upgradeId) ?: return
        updateLevel(profileId, stageNumber) { level ->
            level.copy(game = level.game.afterBuyStageUpgrade(upgrade)).startTimer()
        }
    }

    /**
     * Puts a potion bought in the shop into the alchemist's potion bag, to drink whenever they
     * like ([drinkFromBag]). Potions not unlocked yet can't be bought.
     *
     * @param profileId Alchemist who bought the potion.
     * @param potionId Potion handed out after the mock payment.
     */
    fun buyPotion(profileId: String, potionId: String) {
        val potion = Potions.byId(potionId) ?: return
        updateProfile(profileId) { profile ->
            if (!potion.isUnlocked(profile.levels.regionsCleared())) {
                profile
            } else {
                profile.copy(potionBag = profile.potionBag + (potion.id to (profile.potionBag[potion.id] ?: 0) + 1))
            }
        }
    }

    /** Remembers that the alchemist has seen every unlocked shop item, clearing the "NEW" badge. */
    fun markShopSeen(profileId: String) =
        updateProfile(profileId) { profile ->
            val fresh = profile.newShopItems()
            if (fresh.isEmpty()) profile else profile.copy(shopSeen = profile.shopSeen + fresh)
        }

    /**
     * Gives the alchemist the Royal Alchemist Bundle, once its mock payment has gone through: its
     * potions go into the potion bag to drink later, and the exclusive Crown of Fortune is unlocked
     * and worn straight away.
     */
    fun buyRoyalBundle(profileId: String) =
        updateProfile(profileId) { profile ->
            // A one-time deal: buying it again does nothing.
            if (profile.ownsRoyalBundle()) return@updateProfile profile
            val bag = RoyalBundle.potions.entries.fold(profile.potionBag) { bag, (id, count) ->
                bag + (id to (bag[id] ?: 0) + count)
            }
            val crown = WardrobeItems.FortuneCrown
            profile.copy(
                potionBag = bag,
                wardrobe = profile.wardrobe.copy(
                    owned = profile.wardrobe.owned + crown.id,
                    equipped = profile.wardrobe.equipped + (crown.slot.name to crown.id),
                ),
            )
        }

    /**
     * Drinks one potion from the potion bag. Potions belong to the alchemist, not to one stage:
     * they work in every stage that allows potions, and their time is paused everywhere else
     * (on the map, in the shop, and in "no potions" stages), so none of it is wasted.
     *
     * @return Whether there was one to drink.
     */
    fun drinkFromBag(profileId: String, potionId: String): Boolean {
        val potion = Potions.byId(potionId) ?: return false
        if ((progress.value[profileId]?.potionBag?.get(potionId) ?: 0) <= 0) return false
        updateProfile(profileId) { profile ->
            val left = (profile.potionBag[potionId] ?: 0) - 1
            profile.copy(potionBag = if (left > 0) profile.potionBag + (potionId to left) else profile.potionBag - potionId)
        }
        drink(profileId, potion)
        return true
    }

    /** Activates [potion] for the alchemist and counts it toward the potion achievements. */
    private fun drink(profileId: String, potion: Potion) {
        updateProfile(profileId) { profile ->
            profile.copy(activePotions = profile.activePotions.plusPotion(potion))
        }
        // Counted toward the potion achievements in the stage the shop is showing.
        updateLevel(profileId, shopStage(profileId), allowWhenFailed = true) { level ->
            val stats = level.game.stats
            level.copy(game = level.game.copy(stats = stats.copy(potionsUsed = stats.potionsUsed + 1)))
        }
    }

    /**
     * Advances one second inside the stage currently being played; the
     * achievement message counts down at the same time. Play time only counts
     * toward a time limit after the player's first move and until the stage is complete.
     */
    fun tick(profileId: String, stageNumber: Int) {
        updateLevel(profileId, stageNumber) { level ->
            level.copy(game = level.game.afterTick()).afterSecond()
        }
        updateProfile(profileId) { profile ->
            val notice = profile.achievements.notice
            profile.copy(
                activePotions = if (potionsRunIn(profile, stageNumber)) {
                    profile.activePotions.countedDown()
                } else {
                    profile.activePotions
                },
                achievements = profile.achievements.copy(
                    notice = notice?.takeIf { it.secondsLeft > 1 }
                        ?.copy(secondsLeft = notice.secondsLeft - 1),
                ),
            )
        }
    }

    /**
     * Remembers that the alchemist finished or skipped a guided tour, so it isn't shown again.
     *
     * @param tutorialId ID of the tour (see [Tutorials]).
     */
    fun markTutorialSeen(profileId: String, tutorialId: String) =
        updateProfile(profileId) { profile ->
            profile.copy(tutorialsSeen = profile.seenTutorials() + tutorialId)
        }

    /** Shows every guided tour again, the next time the player reaches each screen. */
    fun replayTutorials(profileId: String) =
        updateProfile(profileId) { profile -> profile.copy(tutorialsSeen = emptySet()) }

    /**
     * Sets the background music volume for one alchemist, from 0 (silent) to 1 (full). The choice
     * is saved with the rest of their progress, so it survives a restart.
     */
    fun setMusicVolume(profileId: String, volume: Float) =
        updateProfile(profileId) { profile ->
            profile.copy(musicVolume = volume.coerceIn(0f, 1f))
        }

    /**
     * Awards achievements earned outside the stages, such as global leaderboard places, to every
     * alchemist of the account. Already-owned ones are left alone.
     *
     * @param profileIds The account's alchemists.
     * @param achievementIds Achievements to award.
     */
    fun awardAchievements(profileIds: Collection<String>, achievementIds: Set<String>) {
        for (profileId in profileIds) {
            updateProfile(profileId) { profile ->
                profile.copy(achievements = profile.achievements.withAwarded(achievementIds))
            }
        }
    }

    /**
     * Removes an owned achievement so it can be earned again from zero.
     *
     * @param profileId Alchemist who owns the achievement.
     * @param achievementId Achievement to remove.
     */
    fun deleteAchievement(profileId: String, achievementId: String) =
        updateProfile(profileId) { profile ->
            profile.withAchievements(profile.achievementsGame().afterDeleteAchievement(achievementId))
        }

    /**
     * Stage that shop potions boost for an alchemist.
     *
     * @param profileId Alchemist using the shop.
     */
    fun shopStage(profileId: String): Int =
        mutableProgress.value[profileId]?.lastStage ?: stages.first().number

    /**
     * Forgets everything saved for a removed alchemist.
     *
     * @param profileId Identifier removed from the profile repository.
     */
    fun removeProfile(profileId: String) =
        mutableProgress.update { all -> all - profileId }

    /**
     * Replaces every alchemist's progress, e.g. with an account's cloud save after signing in.
     *
     * @param progress Saved progress keyed by alchemist ID.
     */
    fun restoreProgress(progress: Map<String, ProfileProgress>) {
        mutableProgress.value = progress
    }

    /**
     * Starts a stage again from scratch after running out of taps or time.
     *
     * A stage completed earlier stays completed, so the next stage never locks again.
     *
     * @param profileId Alchemist playing the stage.
     * @param stageNumber Stage to restart.
     */
    fun retryStage(profileId: String, stageNumber: Int) {
        val stage = stageByNumber(stageNumber) ?: return
        updateProfile(profileId) { profile ->
            val wasCompleted = profile.levels[stageNumber]?.completed == true
            profile.copy(
                levels = profile.levels +
                    (stageNumber to newLevel(profile, stage).copy(completed = wasCompleted)),
            )
        }
    }

    /**
     * Buys the next level of an Essence upgrade, if the alchemist has enough Essence.
     *
     * Essence comes from completed stages' rewards on every map.
     *
     * @param profileId Alchemist buying the upgrade.
     * @param perkId Upgrade to buy (see [EssencePerks]).
     * @return Whether the purchase went through.
     */
    fun buyPerk(profileId: String, perkId: String): Boolean {
        val perk = EssencePerks.byId(perkId) ?: return false
        var bought = false
        updateProfile(profileId) { profile ->
            val regions = profile.levels.regionsCleared()
            val cost = perk.costOf(profile.perks.levelOf(perk), perk.capAt(regions))
            if (!perk.isUnlocked(regions) || cost == null || profile.availableEssence(progressionStages) < cost) {
                profile
            } else {
                bought = true
                profile.copy(
                    perks = profile.perks + (perk.id to profile.perks.levelOf(perk) + 1),
                    essenceSpent = profile.essenceSpent + cost,
                )
            }
        }
        return bought
    }

    /**
     * Whether potion time passes this second: only while actually playing [stageNumber], when
     * it allows potions and the attempt hasn't failed. Otherwise the time is saved.
     */
    private fun potionsRunIn(profile: ProfileProgress, stageNumber: Int): Boolean {
        val stage = stageByNumber(stageNumber) ?: return false
        val status = mapContaining(stageNumber)?.statuses(profile.levels)?.get(stageNumber)
        val level = profile.levels[stageNumber]
        return stage.allowsPotions && status != StageStatus.LOCKED && level != null && !level.failed
    }

    /**
     * Buys a wardrobe cosmetic, wearing it straight away like the mockup's unlock button.
     *
     * Essence is earned by clearing stages and shared with the shop's upgrades, so a cosmetic is
     * only bought when the alchemist can still afford it.
     *
     * @param profileId Alchemist buying the cosmetic.
     * @param itemId Cosmetic to buy (see [WardrobeItems]).
     * @return Whether the purchase went through.
     */
    fun buyWardrobeItem(profileId: String, itemId: String): Boolean {
        val item = WardrobeItems.byId(itemId) ?: return false
        var bought = false

        updateProfile(profileId) { profile ->
            when {
                profile.wardrobe.owns(item) -> profile

                // Royal Bundle exclusives can't be bought with Essence.
                item.exclusive -> profile

                profile.availableEssence(progressionStages) < item.cost -> profile

                else -> {
                    bought = true
                    profile.copy(
                        wardrobe = profile.wardrobe.copy(
                            owned = profile.wardrobe.owned + item.id,
                            equipped = profile.wardrobe.equipped +
                                (item.slot.name to item.id),
                        ),
                        essenceSpent = profile.essenceSpent + item.cost,
                    )
                }
            }
        }

        return bought
    }

    /**
     * Wears an owned cosmetic.
     *
     * @param profileId Alchemist changing outfit.
     * @param itemId Cosmetic to wear; ignored when they do not own it.
     */
    fun equipWardrobeItem(profileId: String, itemId: String) {
        val item = WardrobeItems.byId(itemId) ?: return

        updateProfile(profileId) { profile ->
            if (!profile.wardrobe.owns(item)) {
                profile
            } else {
                profile.copy(
                    wardrobe = profile.wardrobe.copy(
                        equipped = profile.wardrobe.equipped +
                            (item.slot.name to item.id),
                    ),
                )
            }
        }
    }

    /** A fresh attempt at [stage]: Head Start sparks and the alchemist's upgrades applied. */
    private fun newLevel(profile: ProfileProgress, stage: TrailStage): LevelProgress =
        LevelProgress(
            game = GameState(points = headStartSparks(profile.perks)).withPerks(profile.perks, stage),
        )

    private fun updateLevel(
        profileId: String,
        stageNumber: Int,
        allowWhenFailed: Boolean = false,
        change: (LevelProgress) -> LevelProgress,
    ) = updateProfile(profileId) { profile ->
        val status = mapContaining(stageNumber)?.statuses(profile.levels)?.get(stageNumber)
        val stage = stageByNumber(stageNumber)

        if (status == null || status == StageStatus.LOCKED || stage == null) {
            profile
        } else {
            val saved = profile.levels[stageNumber] ?: newLevel(profile, stage)
            if (saved.failed && !allowWhenFailed) {
                // Out of taps or time: nothing happens until the player retries.
                profile
            } else {
                // Apply current Essence upgrades and the alchemist's potions first, so newly
                // bought perks and potions work straight away.
                val level = saved.copy(game = saved.game.withPerks(profile.perks, stage).withPotions(profile))
                val result = change(level).evaluated(stage)
                val changed = profile.copy(
                    levels = profile.levels + (stageNumber to result.copy(game = result.game.withPotions(profile))),
                    lastStage = stageNumber,
                )
                changed.withAchievements(changed.achievementsGame().withUnlocks())
            }
        }
    }

    private fun updateProfile(
        profileId: String,
        change: (ProfileProgress) -> ProfileProgress,
    ) = mutableProgress.update { all ->
        // Checks achievements after every change, including ones outside a stage (maxing an
        // Essence upgrade, buying a wardrobe piece), then hands out any free potions they give.
        val changed = change(all[profileId] ?: ProfileProgress())
        all + (profileId to changed.withAchievements(changed.achievementsGame().withUnlocks()).withAchievementRewards())
    }
}

/** Milliseconds since this clock was created, unaffected by changes to the device time. */
private fun monotonicMillis(): () -> Long {
    val start = TimeSource.Monotonic.markNow()
    return { start.elapsedNow().inWholeMilliseconds }
}

/** The stage's game with the alchemist's potions, which belong to the alchemist, not the stage. */
private fun GameState.withPotions(profile: ProfileProgress): GameState = copy(activePotions = profile.activePotions)
