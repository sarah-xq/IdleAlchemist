/* Main coding: William Domingue-Fraser / AI-generated code: ~90% */
package com.example.idlealchemist.cloud

import com.example.idlealchemist.AppVersion
import com.example.idlealchemist.model.clearedStageCount

/** Stages cleared across every alchemist in the save. Only grows in normal play. */
fun SaveGame.clearedStageCount(): Int =
    profiles.sumOf { profile -> progress[profile.id].clearedStageCount() }

/** Whether it's safe to write a save over the one in the cloud. */
sealed interface SaveCheck {
    /** Nothing would be lost. */
    data object Ok : SaveCheck

    /** A newer build of the game made the cloud save; this build might drop what it added. */
    data class NewerGameSaved(val cloudGameVersion: Int) : SaveCheck

    /** The cloud save has cleared stages that this save doesn't (another device got further). */
    data class WouldLoseStages(val cloudStages: Int, val newStages: Int) : SaveCheck
}

/**
 * Checks a save against the one currently in the cloud before overwriting it.
 *
 * @param cloud The save in the cloud right now, or null when the account has none.
 * @param next The save about to be written.
 * @param ourGameVersion This build's [AppVersion.CODE].
 */
fun checkBeforeSave(cloud: SaveGame?, next: SaveGame, ourGameVersion: Int = AppVersion.CODE): SaveCheck =
    when {
        cloud == null -> SaveCheck.Ok
        cloud.gameVersion > ourGameVersion -> SaveCheck.NewerGameSaved(cloud.gameVersion)
        next.clearedStageCount() < cloud.clearedStageCount() ->
            SaveCheck.WouldLoseStages(cloud.clearedStageCount(), next.clearedStageCount())
        else -> SaveCheck.Ok
    }

/** What a [SaveCheck] means for the player, or null when the save went ahead. */
fun SaveCheck.playerMessage(): String? = when (this) {
    SaveCheck.Ok -> null
    is SaveCheck.NewerGameSaved ->
        "A newer version of Idle Alchemist saved this account. Update the game to keep saving; " +
            "your progress in the cloud is safe."
    is SaveCheck.WouldLoseStages ->
        "Your cloud save has more cleared stages ($cloudStages) than this device ($newStages), " +
            "so it wasn't overwritten. Restart the game to load it."
}

/** Which save to start from, and whether the cloud needs the device's copy. */
data class LoadChoice(val save: SaveGame?, val uploadToCloud: Boolean)

/**
 * Picks the save to load: the cloud's, unless this device's backup has cleared more stages
 * (for example when an older copy of the game overwrote the cloud save). Ties go to the cloud.
 *
 * @param cloud The account's cloud save, or null when it has none.
 * @param local This device's last backup for the account, or null.
 */
fun chooseSaveToLoad(cloud: SaveGame?, local: SaveGame?): LoadChoice =
    if (local != null && local.clearedStageCount() > (cloud?.clearedStageCount() ?: 0)) {
        LoadChoice(local, uploadToCloud = true)
    } else {
        LoadChoice(cloud, uploadToCloud = false)
    }
