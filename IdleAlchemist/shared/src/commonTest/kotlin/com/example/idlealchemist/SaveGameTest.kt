/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist

import com.example.idlealchemist.cloud.SaveGame
import com.example.idlealchemist.cloud.friendlyAuthMessage
import com.example.idlealchemist.model.ActivePotion
import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.ProfileAchievements
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.UnlockNotice
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.json.Json

/**
 * Checks that an account's save survives being turned into JSON for Supabase and back,
 * on every platform (runs in jvmTest, Android host tests and the web tests).
 */
class SaveGameTest {

    /** Same settings the Supabase client uses. */
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val profile = AlchemistProfile(
        id = "alchemist-1",
        alias = "Morgana",
        elementalAffinity = "Fire",
        motto = "From embers, discovery.",
        avatarUrl = "https://example.com/sigil.png",
    )

    private val progress = ProfileProgress(
        levels = mapOf(
            1 to LevelProgress(
                game = GameState(
                    points = 42,
                    clickPower = 3,
                    activePotions = listOf(ActivePotion("double_tap", 12)),
                    ownedAchievements = setOf("click_100"),
                    unlockNotice = UnlockNotice("Click 100 Times", 3),
                ),
                recentTapTimes = listOf(1_000L, 2_000L),
                bestCombo = 7,
                completed = true,
            ),
        ),
        achievements = ProfileAchievements(
            owned = setOf("click_100"),
            notice = UnlockNotice("Click 100 Times", 3),
        ),
        lastStage = 1,
        musicVolume = 0.25f,
    )

    private val save = SaveGame(
        profiles = listOf(profile),
        progress = mapOf(profile.id to progress),
    )

    @Test
    fun saveSurvivesJsonRoundTrip() {
        val restored = json.decodeFromString<SaveGame>(json.encodeToString(save))

        assertEquals(save.profiles, restored.profiles)
        val level = restored.progress.getValue(profile.id).levels.getValue(1)
        assertEquals(42, level.game.points)
        assertEquals(3, level.game.clickPower)
        assertEquals(listOf(ActivePotion("double_tap", 12)), level.game.activePotions)
        assertEquals(7, level.bestCombo)
        assertTrue(level.completed)
        assertEquals(1, restored.progress.getValue(profile.id).lastStage)
        assertEquals(0.25f, restored.progress.getValue(profile.id).musicVolume)
    }

    @Test
    fun temporaryValuesAreNotSaved() {
        val restored = json.decodeFromString<SaveGame>(json.encodeToString(save))
        val restoredProgress = restored.progress.getValue(profile.id)
        val level = restoredProgress.levels.getValue(1)

        // Pop-up notices and combo tap times only make sense during one play session.
        assertNull(level.game.unlockNotice)
        assertNull(restoredProgress.achievements.notice)
        assertTrue(level.recentTapTimes.isEmpty())
    }

    @Test
    fun emptySaveLoadsAsEmptyGame() {
        // A brand-new row in Supabase starts as {}.
        val restored = json.decodeFromString<SaveGame>("{}")

        assertTrue(restored.profiles.isEmpty())
        assertTrue(restored.progress.isEmpty())
    }

    @Test
    fun unknownFieldsFromNewerVersionsAreIgnored() {
        val restored = json.decodeFromString<SaveGame>(
            """{"profiles":[],"progress":{},"version":2,"futureField":true}""",
        )

        assertEquals(2, restored.version)
    }

    @Test
    fun signInErrorsBecomeReadableMessages() {
        assertEquals(
            "Wrong email or password.",
            friendlyAuthMessage(Exception("Invalid login credentials")),
        )
        assertEquals(
            "An account with this email already exists. Sign in instead.",
            friendlyAuthMessage(Exception("User already registered")),
        )
    }
}
