package com.example.idlealchemist.feature.trail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.idlealchemist.data.TrailProgressViewModel
import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.availableEssence
import com.example.idlealchemist.model.statuses

/**
 * Owns the active Level Map and selected level for the Crucible Trail screen.
 *
 * The profile comes directly from the navigation argument. Only the
 * selected stage number is saved; level map definitions remain in the catalog
 * and stage progress lives in [trailProgress].
 *
 * @param profile The player's alchemist.
 * @param trailProgress Session-wide progress for every alchemist and level map.
 * @param onPlayStage Called with a stage number when an unlocked stage is played.
 * @param sendResult True when a launcher app opened the game asking for a result back.
 * @param modifier Layout configuration supplied by the application.
 */
@Composable
fun CrucibleTrailRoute(
    profile: AlchemistProfile,
    trailProgress: TrailProgressViewModel,
    onPlayStage: (Int) -> Unit,
    /** Called with a new name when the player renames the alchemist on the profile card. */
    onRenameAlchemist: (String) -> Unit = {},
    sendResult: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var selectedStageNumber by rememberSaveable(profile.id) {
        mutableStateOf<Int?>(null)
    }

    val allProgress by trailProgress.progress.collectAsState()
    val levels = allProgress[profile.id]?.levels.orEmpty()
    // The card's portrait and the header's Essence total both come from the saved progress.
    val profileProgress = allProgress[profile.id] ?: ProfileProgress()
    val availableMaps = trailProgress.availableMaps
    // Observe the selected map ID so picking a map redraws the trail straight away.
    val currentMapId by trailProgress.currentMapId.collectAsState()
    val currentLevelMap = availableMaps.firstOrNull { it.id == currentMapId } ?: availableMaps.first()

    val selectedStage = currentLevelMap.levels.firstOrNull { stage ->
        stage.number == selectedStageNumber
    }

    Box(modifier = modifier) {
        CrucibleTrailScreen(
            profile = profile,
            levelMap = currentLevelMap,
            availableMaps = availableMaps,
            onSelectMap = { mapId ->
                trailProgress.selectMap(mapId)
            },
            levels = levels,
            statuses = currentLevelMap.statuses(levels),
            // Spendable Essence across every map, matching the shop.
            essenceCount = profileProgress.availableEssence(trailProgress.progressionStages),
            wardrobe = profileProgress.wardrobe,
            onRenameAlchemist = onRenameAlchemist,
            selectedStage = selectedStage,
            onStageSelected = { stage ->
                selectedStageNumber = stage.number
            },
            onDismissStage = {
                selectedStageNumber = null
            },
            onPlayStage = { stage ->
                selectedStageNumber = null
                onPlayStage(stage.number)
            },
        )

        if (sendResult) {
            LauncherResultButton(modifier = Modifier.align(Alignment.BottomCenter).padding(16.dp))
        }
    }
}
