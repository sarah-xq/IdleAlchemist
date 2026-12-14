package com.example.idlealchemist.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

/**
 * Everything saved for one alchemist on the trail.
 *
 * @property levels Saved progress keyed by stage number.
 * @property achievements Achievements earned across every stage.
 * @property lastStage Stage most recently played, which shop potions boost.
 * Null until the first stage is played.
 * @property perks Essence upgrades owned, as levels keyed by perk ID (see [EssencePerks]).
 * @property essenceSpent Essence already spent on [perks] and wardrobe cosmetics.
 * @property activePotions Potions bought in the shop. They belong to the alchemist, so they work
 * in every stage, and their time only runs while playing a stage that allows potions.
 * @property wardrobe Cosmetics this alchemist owns and wears.
 * @property rewardsClaimed IDs of achievements whose free potions have already been given.
 * @property shopSeen IDs of unlockable shop items already seen, so new ones can be flagged.
 * @property potionBag Potions bought (in the shop or the Royal Bundle) but not yet drunk, by potion ID.
 * @property tutorialsSeen IDs of the guided tours finished or skipped, or null before any record
 * exists (see [seenTutorials]).
 * @property musicVolume How loud this alchemist plays the background music, from 0 (silent)
 * to 1 (full).
 */
@Serializable
data class ProfileProgress(
    val levels: Map<Int, LevelProgress> = emptyMap(),
    val achievements: ProfileAchievements = ProfileAchievements(),
    val lastStage: Int? = null,
    val perks: Map<String, Int> = emptyMap(),
    val essenceSpent: Long = 0,
    val activePotions: List<ActivePotion> = emptyList(),
    val wardrobe: WardrobeState = WardrobeState(),
    val tutorialsSeen: Set<String>? = null,
    val potionBag: Map<String, Int> = emptyMap(),
    val shopSeen: Set<String> = emptySet(),
    val rewardsClaimed: Set<String> = emptySet(),
    val musicVolume: Float = DefaultMusicVolume,
)

/** Music loudness used until the player moves the volume slider in the ••• menu. */
const val DefaultMusicVolume = 0.6f

/**
 * Essence the alchemist can still spend on a level map: rewards earned minus what's been spent.
 *
 * @param stages Stages of the level map whose rewards count.
 */
fun ProfileProgress.availableEssence(stages: List<TrailStage>): Long =
    (earnedEssence(stages, levels) - essenceSpent).coerceAtLeast(0)

/**
 * Achievements belong to the alchemist, not to one stage. Their progress is
 * counted from every stage's stats added together, so clicks in stage 1 and
 * stage 2 both count toward "Click 100 Times".
 *
 * @property owned IDs of the achievements earned.
 * @property baselines Counter value at the moment an achievement was deleted.
 * @property notice "Achievement unlocked" message still being shown.
 */
@Serializable
data class ProfileAchievements(
    val owned: Set<String> = emptySet(),
    val baselines: Map<String, Int> = emptyMap(),
    @Transient val notice: UnlockNotice? = null,
)

/**
 * Every stage's counters added together, plus records that keep the best single stage (most
 * Extra Hands, most sparks brewed) and the furthest stage completed. Debug-map stages don't count
 * toward the stage records.
 */
fun ProfileProgress.totalStats(): GameStats {
    val realLevels = levels.filterKeys { it < FirstDebugStageNumber }
    val summed = levels.values.map { it.game.stats }.fold(GameStats()) { total, stats ->
        GameStats(
            manualClicks = total.manualClicks + stats.manualClicks,
            // Capped: across 150 stages the sparks brewed can pass Int's limit.
            brewed = (total.brewed.toLong() + stats.brewed).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
            apprenticesHired = total.apprenticesHired + stats.apprenticesHired,
            extraClicksBought = total.extraClicksBought + stats.extraClicksBought,
            potionsUsed = total.potionsUsed + stats.potionsUsed,
            alembicsBuilt = total.alembicsBuilt + stats.alembicsBuilt,
            extraHandsBought = total.extraHandsBought + stats.extraHandsBought,
            // A record for one stage, so it keeps the best stage rather than adding them up.
            mostExtraHandsInOneStage = maxOf(total.mostExtraHandsInOneStage, stats.mostExtraHandsInOneStage),
        )
    }
    return summed.copy(
        furthestStage = realLevels.filterValues { it.completed }.keys.maxOrNull() ?: 0,
        mostBrewedInOneStage = realLevels.values.maxOfOrNull { it.game.stats.brewed } ?: 0,
        upgradesMaxed = EssencePerks.all.count { perk -> perks.levelOf(perk) >= perk.maxLevel },
        wardrobeCollected = WardrobeItems.essenceItems.count { item -> item.id in wardrobe.owned },
    )
}

/**
 * The alchemist's achievements as a game state, so the achievement rules in
 * AchievementStatus.kt and the achievements screen work unchanged.
 */
fun ProfileProgress.achievementsGame(): GameState = GameState(
    stats = totalStats(),
    ownedAchievements = achievements.owned,
    baselines = achievements.baselines,
    unlockNotice = achievements.notice,
)

/**
 * Stores achievement changes made on [game] (from [achievementsGame]).
 *
 * @param game Achievement state after awarding, deleting, or ticking.
 */
fun ProfileProgress.withAchievements(game: GameState): ProfileProgress = copy(
    achievements = ProfileAchievements(
        owned = game.ownedAchievements,
        baselines = game.baselines,
        notice = game.unlockNotice,
    ),
)
