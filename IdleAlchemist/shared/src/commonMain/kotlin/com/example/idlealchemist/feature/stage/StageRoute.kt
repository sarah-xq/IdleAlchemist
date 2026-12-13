package com.example.idlealchemist.feature.stage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.idlealchemist.data.TrailProgressViewModel
import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.StageStatus
import com.example.idlealchemist.model.statuses
import kotlinx.coroutines.delay

/**
 * Connects one level's saved game to the stage screen.
 *
 * The level's game ticks once per second only while this screen is
 * showing, so apprentices in other levels do not keep brewing.
 *
 * @param profile Alchemist playing the stage, passed through navigation.
 * @param stageNumber Stage passed through navigation.
 * @param trailProgress Session-wide progress for every alchemist and stage.
 * @param onOpenStage Called with a stage number to play another stage.
 * @param onBackToTrail Called to return to the stage map.
 * @param modifier Layout configuration supplied by the application.
 */
@Composable
fun StageRoute(
    profile: AlchemistProfile,
    stageNumber: Int,
    trailProgress: TrailProgressViewModel,
    onOpenStage: (Int) -> Unit,
    onBackToTrail: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val allProgress by trailProgress.progress.collectAsState()
    val profileProgress = allProgress[profile.id] ?: ProfileProgress()
    val levels = profileProgress.levels
    // Stage numbers are unique across maps, so the stage's own map is found from its number.
    val stageMap = trailProgress.mapContaining(stageNumber)
    val currentStages = stageMap?.levels.orEmpty()
    val stageIndex = currentStages.indexOfFirst { it.number == stageNumber }
    val stage = currentStages.getOrNull(stageIndex)
    val status = stageMap?.statuses(levels)?.get(stageNumber)

    if (stage == null || status == null) {
        StageUnavailable("This level does not exist.", onBackToTrail, modifier)
        return
    }

    if (status == StageStatus.LOCKED) {
        StageUnavailable(
            message = currentStages.getOrNull(stageIndex - 1)
                ?.let { "Complete level ${it.number} to unlock this level." }
                ?: "Complete level ${stageMap?.unlockAfterStage} to open this map.",
            onBackToTrail = onBackToTrail,
            modifier = modifier,
        )
        return
    }

    LaunchedEffect(profile.id, stageNumber) {
        while (true) {
            delay(1000L)
            trailProgress.tick(profile.id, stageNumber)
        }
    }

    // The trail is continuous, so after a region's final boss the next stage is in the next region.
    val allStages = trailProgress.progressionStages
    val trailIndex = allStages.indexOfFirst { it.number == stageNumber }
    val nextStage = if (trailIndex >= 0) allStages.getOrNull(trailIndex + 1) else currentStages.getOrNull(stageIndex + 1)
    val progress = levels[stageNumber] ?: LevelProgress()

    StageScreen(
        stage = stage,
        // Achievements are earned across all stages, so their message comes from the profile.
        progress = progress.copy(
            // Potions belong to the alchemist, so the stage shows the alchemist's current ones.
            game = progress.game.copy(
                unlockNotice = profileProgress.achievements.notice,
                activePotions = profileProgress.activePotions,
            ),
        ),
        nextStage = nextStage,
        onTap = { trailProgress.tap(profile.id, stageNumber) },
        onBuyExtraClick = { trailProgress.buyExtraClick(profile.id, stageNumber) },
        onBuyApprentice = { trailProgress.buyApprentice(profile.id, stageNumber) },
        onBuyExtraHand = { trailProgress.buyExtraHand(profile.id, stageNumber) },
        onBuyStageUpgrade = { upgradeId -> trailProgress.buyStageUpgrade(profile.id, stageNumber, upgradeId) },
        onOpenNextStage = { nextStage?.let { onOpenStage(it.number) } },
        onBackToTrail = onBackToTrail,
        onRetry = { trailProgress.retryStage(profile.id, stageNumber) },
        modifier = modifier,
    )
}
