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
 * @property theme Colours the trail is drawn in for this region.
 */
data class LevelMap(
    val id: Int,
    val worldName: String,
    val levels: List<TrailStage>,
    val shortName: String = worldName,
    val subtitle: String = "${levels.size} Arcane Trials",
    val unlockAfterStage: Int? = null,
    val theme: RegionTheme = RegionTheme.Forest,
)

/** The look of a region of the trail: its sky, trees and floating motes. */
enum class RegionTheme { Forest, Frost, Ember, Sky, Astral }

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

/** Vertical space between neighbouring stages on the continuous trail, in dp. */
const val TrailStageSpacing = 250f

/**
 * One region of the continuous trail, e.g. stages 31-60 of Frostpine Heights.
 *
 * @property name Full region name, shown in the header and the title banner.
 * @property subtitle Line under the name.
 * @property theme Colours the region is drawn in.
 * @property firstStage Lowest stage number in the region.
 * @property lastStage Highest stage number in the region.
 * @property topY Top edge of the region on the trail canvas, in dp (the trail climbs upward).
 * @property bottomY Bottom edge of the region on the trail canvas, in dp.
 */
data class TrailRegion(
    val name: String,
    val subtitle: String,
    val theme: RegionTheme,
    val firstStage: Int,
    val lastStage: Int,
    val topY: Float,
    val bottomY: Float,
)

/**
 * Joins [maps] into one continuous trail: every stage in order, stage 1 at the bottom, each
 * [TrailStageSpacing] above the last, so the player just scrolls from region to region instead of
 * picking a map. Each stage keeps its own sideways position; its height is recomputed.
 *
 * @param maps The regions in play order (not the debug map).
 * @return The whole trail as one map, and where each region sits on it.
 */
fun continuousTrail(maps: List<LevelMap>): Pair<LevelMap, List<TrailRegion>> {
    val all = maps.flatMap { it.levels }
    val count = all.size
    fun yOf(index: Int) = TrailStageSpacing + (count - 1 - index) * TrailStageSpacing
    val stages = all.mapIndexed { index, stage -> stage.copy(yPx = yOf(index)) }

    var index = 0
    val regions = maps.filter { it.levels.isNotEmpty() }.map { map ->
        val first = index
        val last = index + map.levels.size - 1
        index += map.levels.size
        TrailRegion(
            name = map.worldName,
            subtitle = map.subtitle,
            theme = map.theme,
            firstStage = map.levels.first().number,
            lastStage = map.levels.last().number,
            topY = yOf(last) - TrailStageSpacing / 2,
            bottomY = yOf(first) + TrailStageSpacing / 2,
        )
    }
    val trail = LevelMap(
        id = ContinuousTrailId,
        worldName = "The Crucible Trail",
        levels = stages,
        subtitle = "${stages.size} Arcane Trials",
    )
    return trail to regions
}

/** Internal ID of the joined, continuous trail. */
const val ContinuousTrailId = 0

/** The region containing [y] (dp from the top of the trail), or null outside every region. */
fun List<TrailRegion>.at(y: Float): TrailRegion? = firstOrNull { y >= it.topY && y < it.bottomY }
