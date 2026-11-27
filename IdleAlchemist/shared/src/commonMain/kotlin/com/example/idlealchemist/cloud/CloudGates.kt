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
import com.example.idlealchemist.model.AlchemistProfile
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

    when (val current = state) {
        AccountState.Loading -> CenteredMessage("Checking your account…", showSpinner = true)
        AccountState.SignedOut -> AccountScreen(accounts)
        is AccountState.SignedIn -> content(CloudAccount(current.account, accounts))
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
    val scope = rememberCoroutineScope()

    // Already loaded for this player (e.g. the screen rotated): don't reload over newer progress.
    var ready by remember(userId) { mutableStateOf(trail.loadedAccountId == userId) }
    var loadError by remember(userId) { mutableStateOf<String?>(null) }
    var loadAttempt by remember(userId) { mutableIntStateOf(0) }
    var saveError by remember(userId) { mutableStateOf<String?>(null) }
    var signingOut by remember(userId) { mutableStateOf(false) }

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
                saveError = try {
                    saves.save(userId, save)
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
            scope.launch {
                try {
                    if (ready) {
                        // Best effort: save the very latest progress before leaving.
                        runCatching {
                            saves.save(userId, snapshotOf(profiles.profiles.value, trail.progress.value))
                        }
                    }
                    trail.restoreProgress(emptyMap())
                    trail.loadedAccountId = null
                    cloud.accounts.signOut()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    saveError = friendlyAuthMessage(e)
                } finally {
                    signingOut = false
                }
            }
        }
    }

    when {
        ready -> content(signOut, saveError)
        loadError != null -> CenteredMessage(
            message = loadError.orEmpty(),
            primaryAction = "Try again" to { loadAttempt++ },
            secondaryAction = "Sign out" to signOut,
        )
        else -> CenteredMessage("Loading your alchemists…", showSpinner = true)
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
