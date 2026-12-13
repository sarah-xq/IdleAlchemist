/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.cloud

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch

/**
 * A signed-in player together with the account operations, handed to the game.
 *
 * @property account Who is signed in.
 * @property accounts Account operations, used to sign out.
 */
class CloudAccount(
    val account: SignedInAccount,
    val accounts: AccountRepository,
)

/**
 * Shows the sign-in screen until a player is signed in, then the game.
 *
 * When Supabase isn't configured, the game is shown straight away with `null` (offline play).
 *
 * @param content The game, given the signed-in player or null when playing offline.
 */
@Composable
fun AccountGate(content: @Composable (CloudAccount?) -> Unit) {
    if (!Supabase.isConfigured) {
        content(null)
        return
    }

    val accounts = remember { AccountRepository(Supabase.client) }
    val state by accounts.state.collectAsState(AccountState.Loading)
    val scope = rememberCoroutineScope()
    // The player whose save is already loaded in this session. If their connection drops mid-game
    // they keep playing (saves wait and retry); only a fresh start waits for the connection.
    var playingUserId by remember { mutableStateOf<String?>(null) }

    when (val current = state) {
        AccountState.Loading -> CenteredMessage("Checking your account…", showSpinner = true)
        AccountState.SignedOut -> {
            SideEffect { playingUserId = null }
            AccountScreen(accounts)
        }
        is AccountState.SignedIn -> {
            SideEffect { playingUserId = current.account.userId }
            content(CloudAccount(current.account, accounts))
        }
        is AccountState.Reconnecting ->
            if (playingUserId == current.account.userId) {
                content(CloudAccount(current.account, accounts))
            } else {
                // Never load the save without a live session: it would look empty.
                CenteredMessage(
                    message = "Reconnecting to your account… Your progress is safe in the cloud. " +
                        "Check your internet connection.",
                    showSpinner = true,
                    primaryAction = "Try again" to {
                        scope.launch { runCatching { accounts.retryConnection() } }
                    },
                    secondaryAction = "Sign out" to {
                        scope.launch { runCatching { accounts.signOut() } }
                    },
                )
            }
    }
}
