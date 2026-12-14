/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.cloud

import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.ProfileProgress
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Everything saved for one account: the alchemists and each one's trail progress.
 *
 * @property profiles The account's alchemists, in creation order.
 * @property progress Trail progress keyed by alchemist ID.
 * @property version Save format version, for future changes to this structure.
 * @property gameVersion Build of the game that made this save ([AppVersion.CODE]); 0 for saves made
 * before builds were recorded. An older build never overwrites a save from a newer one.
 */
@Serializable
data class SaveGame(
    val profiles: List<AlchemistProfile> = emptyList(),
    val progress: Map<String, ProfileProgress> = emptyMap(),
    val version: Int = 1,
    val gameVersion: Int = 0,
)

/** One row of the `player_saves` table. */
@Serializable
private data class PlayerSaveRow(
    @SerialName("user_id") val userId: String,
    val save: SaveGame,
)

/**
 * Loads and stores each account's [SaveGame] in the Supabase `player_saves` table.
 *
 * Row Level Security on the table (see `supabase/player_saves.sql`) makes sure a player can only
 * read and write their own row.
 *
 * @param client Configured Supabase connection.
 */
class CloudSaveRepository(private val client: SupabaseClient) {

    /**
     * Returns the account's save, or null if it has never saved.
     *
     * @throws CloudSessionNotReadyException when there is no live session for [userId]. Without
     * one, the table's security rules hide the row, and "hidden" would look exactly like "no save".
     */
    suspend fun load(userId: String): SaveGame? {
        requireLiveSession(userId)
        return client.from(Table)
            .select {
                filter { eq("user_id", userId) }
            }
            .decodeSingleOrNull<PlayerSaveRow>()
            ?.save
    }

    /** Creates or replaces the account's save. */
    suspend fun save(userId: String, save: SaveGame) {
        requireLiveSession(userId)
        client.from(Table).upsert(PlayerSaveRow(userId, save)) {
            onConflict = "user_id"
        }
    }

    private fun requireLiveSession(userId: String) {
        val status = client.auth.sessionStatus.value
        if (status !is SessionStatus.Authenticated || status.session.user?.id != userId) {
            throw CloudSessionNotReadyException()
        }
    }

    private companion object {
        const val Table = "player_saves"
    }
}

/** The account's session isn't live yet (e.g. still reconnecting), so its save can't be trusted. */
class CloudSessionNotReadyException : Exception("Still reconnecting to your account.")
