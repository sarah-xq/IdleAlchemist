/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.cloud

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * An account's public identity: its unique username and whether it shows on the leaderboard.
 * One row of the `accounts` table.
 */
@Serializable
data class PlayerAccount(
    @SerialName("user_id") val userId: String,
    val username: String,
    @SerialName("leaderboard_visible") val leaderboardVisible: Boolean = true,
)

/** Thrown when someone else already has the username. */
class UsernameTakenException : Exception("That username is taken.")

/**
 * Usernames and leaderboard privacy, stored in Supabase (see `supabase/accounts.sql`).
 *
 * The server keeps usernames unique (ignoring case) and copies the username and privacy choice
 * onto the account's leaderboard row, so the app can't fake either.
 *
 * @param client Configured Supabase connection.
 */
class PlayerAccountRepository(private val client: SupabaseClient) {

    /** The account's username row, or null if it hasn't chosen one yet. */
    suspend fun load(userId: String): PlayerAccount? =
        client.from(Table)
            .select { filter { eq("user_id", userId) } }
            .decodeSingleOrNull<PlayerAccount>()

    /** Whether nobody else has [username] (ignoring case). Doesn't reveal anyone's details. */
    suspend fun isAvailable(username: String): Boolean =
        client.postgrest
            .rpc("is_username_available", buildJsonObject { put("candidate", username) })
            .data.trim() == "true"

    /**
     * Claims [username] for the account.
     *
     * @throws UsernameTakenException when someone else got it first.
     */
    suspend fun claim(userId: String, username: String, leaderboardVisible: Boolean): PlayerAccount {
        val account = PlayerAccount(userId, username, leaderboardVisible)
        try {
            client.from(Table).insert(account)
        } catch (e: Exception) {
            if (e.isUniqueViolation()) throw UsernameTakenException()
            throw e
        }
        return account
    }

    /** Shows or hides the account on the global leaderboard. */
    suspend fun setLeaderboardVisible(userId: String, visible: Boolean) {
        client.from(Table).update({ set("leaderboard_visible", visible) }) {
            filter { eq("user_id", userId) }
        }
    }

    private companion object {
        const val Table = "accounts"
    }
}

/** Postgres reports a duplicate username as error 23505. */
private fun Throwable.isUniqueViolation(): Boolean {
    val text = (message.orEmpty() + " " + cause?.message.orEmpty()).lowercase()
    return "23505" in text || "duplicate key" in text || "accounts_username_unique" in text
}

/** Turns account-table errors into messages the player (or developer) can act on. */
internal fun friendlyAccountMessage(error: Throwable): String {
    val text = (error.message.orEmpty() + " " + error.cause?.message.orEmpty()).lowercase()
    return when {
        "accounts" in text && ("does not exist" in text || "could not find" in text) ||
            "is_username_available" in text || "42p01" in text || "pgrst205" in text || "pgrst202" in text ->
            "Usernames aren't set up yet. Run supabase/accounts.sql in your Supabase project."
        else -> friendlyAuthMessage(error)
    }
}
