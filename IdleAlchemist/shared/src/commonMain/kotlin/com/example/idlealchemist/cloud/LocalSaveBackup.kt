/* Main coding: William Domingue-Fraser / AI-generated code: ~90% */
package com.example.idlealchemist.cloud

import com.russhwolf.settings.Settings
import kotlinx.serialization.json.Json

/**
 * Keeps a copy of each account's latest save on this device (Android preferences, desktop
 * preferences, browser local storage), so progress survives a cloud save being overwritten.
 *
 * It doesn't survive uninstalling the app. Every failure is swallowed: the backup must never stop
 * the game or the cloud save.
 *
 * @param settings Where the copies are stored; the platform default unless a test passes its own.
 */
class LocalSaveBackup(private val settings: Settings = Settings()) {

    /** This device's last copy of [userId]'s save, or null when there is none or it can't be read. */
    fun read(userId: String): SaveGame? = runCatching {
        settings.getStringOrNull(keyFor(userId))?.let { text -> json.decodeFromString<SaveGame>(text) }
    }.getOrNull()

    /** Stores [save] as this device's copy of [userId]'s save. */
    fun write(userId: String, save: SaveGame) {
        runCatching { settings.putString(keyFor(userId), json.encodeToString(SaveGame.serializer(), save)) }
    }

    private fun keyFor(userId: String) = "save_backup_$userId"

    private companion object {
        val json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    }
}
