package com.example.idlealchemist.model

/**
 * Represents a world map containing an ordered series of levels.
 *
 * @property id Internal ID of the map (int). It cannot be accessed or modified by the user.
 *              This design enables the creation of multiple world maps, making the system scalable
 *              for different themed maps as well as debug maps for testing purposes.
 * @property worldName Display name of the world map (string). For display purposes only;
 *                      cannot be modified by the user and does not have to be unique.
 * @property levels Ordered list of all levels in this map. Used to load levels into the world map.
 *                  Users can interact with individual levels but cannot modify the level order or
 *                  access locked levels.
 * @property shortName Name on the map picker button.
 * @property subtitle Line under the world name.
 * @property unlockAfterStage Stage (on another map) that must be completed before this map's
 *                            first stage opens; null when the map is open from the start.
 */
data class LevelMap(
    val id: Int,
    val worldName: String,
    val levels: List<TrailStage>,
    val shortName: String = worldName,
    val subtitle: String = "${levels.size} Arcane Trials",
    val unlockAfterStage: Int? = null,
)

/** Internal ID of the debug map, whose stages don't count toward Essence. */
const val DebugMapId = 999

/** Debug-map stages are numbered from here, so they never count as real progress. */
const val FirstDebugStageNumber = 900

/** Whether the player can reach this map yet. */
fun LevelMap.isOpen(levels: Map<Int, LevelProgress>): Boolean =
    unlockAfterStage == null || levels[unlockAfterStage]?.completed == true

/** Status of every stage on this map, honouring [LevelMap.unlockAfterStage]. */
fun LevelMap.statuses(levels: Map<Int, LevelProgress>): Map<Int, StageStatus> =
    stageStatuses(this.levels, levels, firstStageUnlocked = isOpen(levels))
