/* Main coding: William Domingue-Fraser / AI-generated code: ~90% */
package com.example.idlealchemist

import com.example.idlealchemist.cloud.LocalSaveBackup
import com.example.idlealchemist.cloud.SaveCheck
import com.example.idlealchemist.cloud.SaveGame
import com.example.idlealchemist.cloud.checkBeforeSave
import com.example.idlealchemist.cloud.chooseSaveToLoad
import com.example.idlealchemist.cloud.clearedStageCount
import com.example.idlealchemist.cloud.playerMessage
import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.FirstDebugStageNumber
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.mainAlchemistOf
import com.russhwolf.settings.Settings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SaveSafetyTest {

    private fun alchemist(id: String) = AlchemistProfile(
        id = id,
        alias = id,
        elementalAffinity = "Fire",
        motto = "",
        avatarUrl = "",
    )

    /** Progress with stages 1..[cleared] cleared, plus one started but unfinished stage. */
    private fun progress(cleared: Int) = ProfileProgress(
        levels = (1..cleared).associateWith { LevelProgress(completed = true) } +
            ((cleared + 1) to LevelProgress(completed = false)),
    )

    private fun save(cleared: Int, gameVersion: Int = AppVersion.CODE): SaveGame {
        val profile = alchemist("main")
        return SaveGame(
            profiles = listOf(profile),
            progress = mapOf(profile.id to progress(cleared)),
            gameVersion = gameVersion,
        )
    }

    @Test
    fun theAlchemistWithTheMostClearedStagesOpens_notTheNewestEmptyOne() {
        val veteran = alchemist("veteran")
        val empty = alchemist("empty")
        val chosen = mainAlchemistOf(
            profiles = listOf(veteran, empty),
            progress = mapOf(veteran.id to progress(cleared = 12)),
        )
        assertEquals(veteran, chosen)
    }

    @Test
    fun onATieTheNewestAlchemistOpens() {
        val first = alchemist("first")
        val second = alchemist("second")
        assertEquals(second, mainAlchemistOf(listOf(first, second), emptyMap()))
        assertNull(mainAlchemistOf(emptyList(), emptyMap()))
    }

    @Test
    fun debugStagesDontCountAsProgress() {
        val profile = alchemist("main")
        val withDebug = SaveGame(
            profiles = listOf(profile),
            progress = mapOf(
                profile.id to ProfileProgress(
                    levels = mapOf(
                        1 to LevelProgress(completed = true),
                        FirstDebugStageNumber to LevelProgress(completed = true),
                    ),
                ),
            ),
        )
        assertEquals(1, withDebug.clearedStageCount())
    }

    @Test
    fun savingMoreProgressOverTheCloudIsAllowed() {
        assertEquals(SaveCheck.Ok, checkBeforeSave(cloud = null, next = save(0)))
        assertEquals(SaveCheck.Ok, checkBeforeSave(cloud = save(5), next = save(5)))
        assertEquals(SaveCheck.Ok, checkBeforeSave(cloud = save(5), next = save(6)))
        assertNull(SaveCheck.Ok.playerMessage())
    }

    @Test
    fun aSaveWithFewerClearedStagesNeverOverwritesTheCloud() {
        val check = checkBeforeSave(cloud = save(30), next = save(0))
        assertEquals(SaveCheck.WouldLoseStages(cloudStages = 30, newStages = 0), check)
        assertNotNull(check.playerMessage())
    }

    @Test
    fun anOlderGameNeverOverwritesASaveFromANewerOne() {
        val check = checkBeforeSave(cloud = save(5, gameVersion = 9), next = save(6), ourGameVersion = 4)
        assertEquals(SaveCheck.NewerGameSaved(cloudGameVersion = 9), check)
        // Saves from before builds were recorded (version 0) are fine to overwrite.
        assertEquals(SaveCheck.Ok, checkBeforeSave(cloud = save(5, gameVersion = 0), next = save(6)))
    }

    @Test
    fun theDevicesBackupWinsOnlyWhenItHasMoreProgress() {
        val wiped = chooseSaveToLoad(cloud = save(0), local = save(20))
        assertEquals(20, wiped.save?.clearedStageCount())
        assertTrue(wiped.uploadToCloud)

        val normal = chooseSaveToLoad(cloud = save(20), local = save(20))
        assertEquals(save(20), normal.save)
        assertFalse(normal.uploadToCloud)

        val noBackup = chooseSaveToLoad(cloud = null, local = null)
        assertNull(noBackup.save)
        assertFalse(noBackup.uploadToCloud)

        val noCloud = chooseSaveToLoad(cloud = null, local = save(3))
        assertTrue(noCloud.uploadToCloud)
    }

    @Test
    fun theBackupKeepsOneSavePerAccount() {
        val store = MemorySettings()
        val backup = LocalSaveBackup(store)
        backup.write("player-a", save(7))
        backup.write("player-b", save(2))
        assertEquals(save(7), backup.read("player-a"))
        assertEquals(save(2), backup.read("player-b"))
        assertNull(backup.read("player-c"))
    }

    @Test
    fun aDamagedBackupIsIgnored() {
        val store = MemorySettings()
        store.putString("save_backup_player-a", "{not json")
        assertNull(LocalSaveBackup(store).read("player-a"))
    }
}

/** In-memory [Settings] for tests. */
private class MemorySettings : Settings {
    private val values = mutableMapOf<String, Any>()
    override val keys: Set<String> get() = values.keys
    override val size: Int get() = values.size
    override fun clear() = values.clear()
    override fun remove(key: String) { values.remove(key) }
    override fun hasKey(key: String) = key in values
    override fun putInt(key: String, value: Int) { values[key] = value }
    override fun getInt(key: String, defaultValue: Int) = values[key] as? Int ?: defaultValue
    override fun getIntOrNull(key: String) = values[key] as? Int
    override fun putLong(key: String, value: Long) { values[key] = value }
    override fun getLong(key: String, defaultValue: Long) = values[key] as? Long ?: defaultValue
    override fun getLongOrNull(key: String) = values[key] as? Long
    override fun putString(key: String, value: String) { values[key] = value }
    override fun getString(key: String, defaultValue: String) = values[key] as? String ?: defaultValue
    override fun getStringOrNull(key: String) = values[key] as? String
    override fun putFloat(key: String, value: Float) { values[key] = value }
    override fun getFloat(key: String, defaultValue: Float) = values[key] as? Float ?: defaultValue
    override fun getFloatOrNull(key: String) = values[key] as? Float
    override fun putDouble(key: String, value: Double) { values[key] = value }
    override fun getDouble(key: String, defaultValue: Double) = values[key] as? Double ?: defaultValue
    override fun getDoubleOrNull(key: String) = values[key] as? Double
    override fun putBoolean(key: String, value: Boolean) { values[key] = value }
    override fun getBoolean(key: String, defaultValue: Boolean) = values[key] as? Boolean ?: defaultValue
    override fun getBooleanOrNull(key: String) = values[key] as? Boolean
}
