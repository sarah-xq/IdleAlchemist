package com.example.idlealchemist.cloud

import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.ProfileProgress
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Everything saved for one account: the alchemists and each one's trail progress.
 *
 * @property profiles The account's alchemists, in creation order.
 * @property progress Trail progress keyed by alchemist ID.
 * @property version Save format version, for future changes to this structure.
 */
@Serializable
data class SaveGame(
    val profiles: List<AlchemistProfile> = emptyList(),
    val progress: Map<String, ProfileProgress> = emptyMap(),
    val version: Int = 1,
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

    /** Returns the account's save, or null if it has never saved. */
    suspend fun load(userId: String): SaveGame? =
        client.from(Table)
            .select {
                filter { eq("user_id", userId) }
            }
            .decodeSingleOrNull<PlayerSaveRow>()
            ?.save

    /** Creates or replaces the account's save. */
    suspend fun save(userId: String, save: SaveGame) {
        client.from(Table).upsert(PlayerSaveRow(userId, save)) {
            onConflict = "user_id"
        }
    }

    private companion object {
        const val Table = "player_saves"
    }
}
