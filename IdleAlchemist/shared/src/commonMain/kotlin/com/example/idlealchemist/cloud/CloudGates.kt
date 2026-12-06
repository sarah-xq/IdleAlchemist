/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.cloud

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.TrailStage
import com.example.idlealchemist.model.leaderboardStatsOf
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.data.TrailProgressViewModel
import com.example.idlealchemist.ui.LocalProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/** Where the account's username stands, checked once the save has loaded. */
private enum class UsernameStatus { Loading, Loaded, Missing, Failed, Skipped }

/** Longest the game waits between cloud saves while the player keeps playing. */
private const val AutosaveIntervalMillis = 5_000L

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

/**
 * Loads the player's cloud save into the game, then keeps it saved while they play.
 *
 * Must be placed inside the profile repository provider. Autosave starts only after the save has
 * loaded, so an empty game never overwrites a real save.
 *
 * @param cloud The signed-in player.
 * @param content The game, given a sign-out action and the latest save error (null when fine).
 */
@Composable
fun CloudSaveGate(
    cloud: CloudAccount,
    content: @Composable (onSignOut: () -> Unit, saveError: String?) -> Unit,
) {
    val userId = cloud.account.userId
    val profiles = LocalProfileRepository.current
    val trail: TrailProgressViewModel = viewModel { TrailProgressViewModel() }
    val saves = remember { CloudSaveRepository(Supabase.client) }
    val leaderboard = remember { LeaderboardRepository(Supabase.client) }
    val playerAccounts = remember { PlayerAccountRepository(Supabase.client) }
    val scope = rememberCoroutineScope()

    // Already loaded for this player (e.g. the screen rotated): don't reload over newer progress.
    var ready by remember(userId) { mutableStateOf(trail.loadedAccountId == userId) }
    var loadError by remember(userId) { mutableStateOf<String?>(null) }
    var loadAttempt by remember(userId) { mutableIntStateOf(0) }
    var saveError by remember(userId) { mutableStateOf<String?>(null) }
    var signingOut by remember(userId) { mutableStateOf(false) }
    // Set as soon as sign-out starts, so autosave never writes the cleared state to this account.
    var autosavePaused by remember(userId) { mutableStateOf(false) }
    // Unique username and leaderboard privacy (null until chosen).
    var playerAccount by remember(userId) { mutableStateOf<PlayerAccount?>(null) }
    var usernameStatus by remember(userId) { mutableStateOf(UsernameStatus.Loading) }
    var usernameError by remember(userId) { mutableStateOf<String?>(null) }
    var usernameAttempt by remember(userId) { mutableIntStateOf(0) }

    LaunchedEffect(userId, ready, usernameAttempt) {
        if (!ready || usernameStatus == UsernameStatus.Loaded) return@LaunchedEffect
        usernameStatus = UsernameStatus.Loading
        try {
            playerAccount = playerAccounts.load(userId)
            usernameStatus = if (playerAccount == null) UsernameStatus.Missing else UsernameStatus.Loaded
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            usernameError = friendlyAccountMessage(e)
            usernameStatus = UsernameStatus.Failed
        }
    }

    // Join (or refresh) the leaderboard as soon as the account has a username,
    // not only after the next change. The server fills in the name and privacy.
    LaunchedEffect(userId, ready, playerAccount?.username, playerAccount?.leaderboardVisible) {
        val account = playerAccount
        if (!ready || account == null) return@LaunchedEffect
        publishToLeaderboard(leaderboard, userId, snapshotOf(profiles.profiles.value, trail.progress.value), trail.progressionStages)
        // Leaderboard place achievements (top 10, top 3, #1): checked now, then every few minutes.
        while (true) {
            val earned = leaderboardPlaceAchievements(leaderboard, account)
            if (earned.isNotEmpty()) trail.awardAchievements(profiles.profiles.value.map { it.id }, earned)
            delay(LeaderboardPlaceCheckMillis)
        }
    }

    LaunchedEffect(userId, loadAttempt) {
        if (ready) return@LaunchedEffect
        loadError = null
        try {
            val save = saves.load(userId)
            profiles.replaceAll(save?.profiles.orEmpty())
            trail.restoreProgress(save?.progress.orEmpty())
            trail.loadedAccountId = userId
            ready = true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            loadError = friendlySaveMessage(e)
        }
    }

    LaunchedEffect(userId, ready) {
        if (!ready) return@LaunchedEffect
        combine(profiles.profiles, trail.progress) { list, progress -> snapshotOf(list, progress) }
            .distinctUntilChanged()
            .drop(1) // the state that was just loaded is already saved
            .conflate() // while a save is in flight, keep only the newest state
            .collect { save ->
                if (autosavePaused) return@collect
                saveError = try {
                    saves.save(userId, save)
                    if (playerAccount != null) publishToLeaderboard(leaderboard, userId, save, trail.progressionStages)
                    null
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    "Couldn't save to the cloud. Will retry: ${friendlySaveMessage(e)}"
                }
                delay(AutosaveIntervalMillis)
            }
    }

    val signOut: () -> Unit = {
        if (!signingOut) {
            signingOut = true
            autosavePaused = true
            scope.launch {
                try {
                    if (ready) {
                        // Best effort: save the very latest progress before leaving.
                        val latest = snapshotOf(profiles.profiles.value, trail.progress.value)
                        runCatching { saves.save(userId, latest) }
                        if (playerAccount != null) publishToLeaderboard(leaderboard, userId, latest, trail.progressionStages)
                    }
                    cloud.accounts.signOut()
                    // Only clear this account's progress once it is signed out, so nothing can save
                    // the empty state over its cloud save or leaderboard row.
                    trail.restoreProgress(emptyMap())
                    trail.loadedAccountId = null
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    // Still signed in: keep the progress and carry on saving.
                    autosavePaused = false
                    saveError = friendlyAuthMessage(e)
                } finally {
                    signingOut = false
                }
            }
        }
    }

    when {
        ready -> when (usernameStatus) {
            UsernameStatus.Loading -> CenteredMessage("Loading your account…", showSpinner = true)
            UsernameStatus.Missing -> ChooseUsernameScreen(
                accounts = playerAccounts,
                userId = userId,
                onClaimed = { claimed ->
                    playerAccount = claimed
                    usernameStatus = UsernameStatus.Loaded
                },
                onSignOut = signOut,
            )
            UsernameStatus.Failed -> CenteredMessage(
                message = usernameError.orEmpty(),
                primaryAction = "Try again" to { usernameAttempt++ },
                // The game still works without a username; only the leaderboard needs one.
                secondaryAction = "Skip for now" to { usernameStatus = UsernameStatus.Skipped },
            )
            UsernameStatus.Loaded, UsernameStatus.Skipped -> {
                val account = playerAccount
                val access = account?.let {
                    LeaderboardAccess(
                        repository = leaderboard,
                        account = it,
                        onSetVisible = { visible ->
                            val before = playerAccount
                            playerAccount = before?.copy(leaderboardVisible = visible)
                            scope.launch {
                                try {
                                    playerAccounts.setLeaderboardVisible(userId, visible)
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Throwable) {
                                    playerAccount = before // couldn't save the choice: show the real one
                                    saveError = "Couldn't change your leaderboard privacy: ${friendlyAccountMessage(e)}"
                                }
                            }
                        },
                    )
                }
                CompositionLocalProvider(LocalLeaderboard provides access) {
                    content(signOut, saveError)
                }
            }
        }
        loadError != null -> CenteredMessage(
            message = loadError.orEmpty(),
            primaryAction = "Try again" to { loadAttempt++ },
            secondaryAction = "Sign out" to signOut,
        )
        else -> CenteredMessage("Loading your alchemists…", showSpinner = true)
    }
}

/**
 * Best effort: updates the account's public leaderboard row. A missing leaderboard table must not
 * stop cloud saves, so failures are ignored here; the leaderboard tab reports them instead.
 */
private suspend fun publishToLeaderboard(
    leaderboard: LeaderboardRepository,
    userId: String,
    save: SaveGame,
    stages: List<TrailStage>,
) {
    val stats = leaderboardStatsOf(save.profiles, save.progress, stages) ?: return
    try {
        leaderboard.publish(userId, stats)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Throwable) {
    }
}

/** The account's current save: its alchemists and the progress of those alchemists only. */
private fun snapshotOf(
    profiles: List<AlchemistProfile>,
    progress: Map<String, ProfileProgress>,
): SaveGame {
    val ids = profiles.map { it.id }.toSet()
    return SaveGame(profiles = profiles, progress = progress.filterKeys { it in ids })
}

/** Turns cloud save errors into messages the player (or developer) can act on. */
internal fun friendlySaveMessage(error: Throwable): String {
    if (error is CloudSessionNotReadyException) {
        return "Still reconnecting to your account. Check your internet connection and try again."
    }
    val text = (error.message.orEmpty() + " " + error.cause?.message.orEmpty()).lowercase()
    return when {
        "player_saves" in text && ("does not exist" in text || "could not find" in text) ||
            "42p01" in text || "pgrst205" in text ->
            "The cloud save table is missing. Run supabase/player_saves.sql in your Supabase project."
        "row-level security" in text || "42501" in text ->
            "The cloud save rules are blocking access. Re-run supabase/player_saves.sql."
        else -> friendlyAuthMessage(error)
    }
}

/** A centred message with an optional spinner and up to two buttons. */
@Composable
private fun CenteredMessage(
    message: String,
    showSpinner: Boolean = false,
    primaryAction: Pair<String, () -> Unit>? = null,
    secondaryAction: Pair<String, () -> Unit>? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showSpinner) CircularProgressIndicator()
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.widthIn(max = 420.dp),
        )
        primaryAction?.let { (label, onClick) -> Button(onClick = onClick) { Text(label) } }
        secondaryAction?.let { (label, onClick) -> OutlinedButton(onClick = onClick) { Text(label) } }
    }
}
