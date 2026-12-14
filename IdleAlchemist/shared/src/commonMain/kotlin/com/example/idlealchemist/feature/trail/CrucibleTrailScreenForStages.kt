package com.example.idlealchemist.feature.trail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.LevelMap
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.StageStatus
import com.example.idlealchemist.model.TrailStage

/**
 * Secondary constructor overload for backwards compatibility.
 */
@Composable
fun CrucibleTrailScreenForStages(
    profile: AlchemistProfile,
    stages: List<TrailStage>,
    levels: Map<Int, LevelProgress>,
    statuses: Map<Int, StageStatus>,
    selectedStage: TrailStage?,
    onStageSelected: (TrailStage) -> Unit,
    onDismissStage: () -> Unit,
    onPlayStage: (TrailStage) -> Unit,
    modifier: Modifier = Modifier,
) {
    val defaultLevelMap = remember(stages) {
        LevelMap(
            id = 1,
            worldName = "The Alchemist's Tome: Pinewoods",
            levels = stages,
        )
    }

    CrucibleTrailScreen(
        profile = profile,
        levelMap = defaultLevelMap,
        availableMaps = listOf(defaultLevelMap),
        onSelectMap = {},
        levels = levels,
        statuses = statuses,
        selectedStage = selectedStage,
        onStageSelected = onStageSelected,
        onDismissStage = onDismissStage,
        onPlayStage = onPlayStage,
        modifier = modifier,
    )
}

