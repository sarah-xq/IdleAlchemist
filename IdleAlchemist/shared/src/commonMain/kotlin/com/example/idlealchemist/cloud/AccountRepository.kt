/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.cloud

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * A signed-in player.
 *
 * @property userId Supabase user ID; also the key of the player's cloud save.
 * @property email Address the player signed in with.
 */
data class SignedInAccount(
    val userId: String,
    val email: String,
)

/** Where the player is in the sign-in process. */
sealed interface AccountState {
    /** Checking the device for a remembered session. */
    data object Loading : AccountState

    /** No one is signed in; show the sign-in screen. */
    data object SignedOut : AccountState

    /** A player is signed in. */
    data class SignedIn(val account: SignedInAccount) : AccountState

    /**
     * A player is remembered on this device, but their session couldn't be refreshed yet
     * (usually no internet right after the phone starts). Their cloud save can't be read until
     * the session is back, so the game must not load or save in this state.
     */
    data class Reconnecting(val account: SignedInAccount) : AccountState
}

/** Outcome of creating an account. */
sealed interface SignUpResult {
    /** The account was created and the player is now signed in. */
    data object SignedIn : SignUpResult

    /** The project requires email confirmation; the player must click the link first. */
    data object ConfirmEmail : SignUpResult
}

/**
 * Email and password accounts, backed by Supabase Auth.
 *
 * @param client Configured Supabase connection.
 */
class AccountRepository(private val client: SupabaseClient) {

    /** Current sign-in state, updated whenever the player signs in or out. */
    val state: Flow<AccountState> = client.auth.sessionStatus.map { status ->
        when (status) {
            is SessionStatus.Initializing -> AccountState.Loading
            is SessionStatus.Authenticated -> status.session.user
                ?.let { user -> AccountState.SignedIn(SignedInAccount(user.id, user.email.orEmpty())) }
                ?: AccountState.SignedOut
            is SessionStatus.NotAuthenticated -> AccountState.SignedOut
            // Couldn't refresh the session (usually offline right after the phone starts). Requests
            // made now would go out without a valid session, and the save table's security rules
            // would hide the player's save, making it look like a brand-new account. So wait.
            is SessionStatus.RefreshFailure -> client.auth.currentUserOrNull()
                ?.let { user -> AccountState.Reconnecting(SignedInAccount(user.id, user.email.orEmpty())) }
                ?: AccountState.SignedOut
        }
    }

    /** Signs in an existing player. Throws with a readable message on failure. */
    suspend fun signIn(email: String, password: String) {
        runAuth {
            client.auth.signInWith(Email) {
                this.email = email.trim()
                this.password = password
            }
        }
    }

    /** Creates an account. Throws with a readable message on failure. */
    suspend fun signUp(email: String, password: String): SignUpResult {
        runAuth {
            client.auth.signUpWith(Email) {
                this.email = email.trim()
                this.password = password
            }
        }
        // With "Confirm email" turned on in Supabase, sign-up succeeds but gives no session yet.
        return if (client.auth.currentSessionOrNull() == null) {
            SignUpResult.ConfirmEmail
        } else {
            SignUpResult.SignedIn
        }
    }

    /** Tries to refresh the remembered session now instead of waiting for the automatic retry. */
    suspend fun retryConnection() {
        runAuth { client.auth.refreshCurrentSession() }
    }

    /** Signs the player out on this device. */
    suspend fun signOut() {
        client.auth.signOut()
    }

    private suspend fun <T> runAuth(block: suspend () -> T): T =
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            // Throwable, not Exception: on web, network failures arrive as JsError.
            throw AccountException(friendlyAuthMessage(e), e)
        }
}

/** An account error with a message that can be shown to the player as-is. */
class AccountException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** Turns Supabase and network errors into short messages for the sign-in screen. */
internal fun friendlyAuthMessage(error: Throwable): String {
    val text = (error.message.orEmpty() + " " + error.cause?.message.orEmpty()).lowercase()
    return when {
        "invalid login credentials" in text || "invalid_credentials" in text ->
            "Wrong email or password."
        "email not confirmed" in text ->
            "Confirm your email first. Check your inbox for the link."
        "already registered" in text || "user_already_exists" in text ->
            "An account with this email already exists. Sign in instead."
        "password" in text && ("at least" in text || "weak" in text || "short" in text) ->
            "Use a password with at least 6 characters."
        "email" in text && ("invalid" in text || "validate" in text) ->
            "Enter a valid email address."
        "rate limit" in text || "too many" in text ->
            "Too many attempts. Wait a minute and try again."
        "unable to resolve" in text || "failed to connect" in text || "timeout" in text ||
            "network" in text || "fetch" in text ->
            "Can't reach the server. Check your internet connection."
        else -> "Something went wrong. Try again."
    }
}
