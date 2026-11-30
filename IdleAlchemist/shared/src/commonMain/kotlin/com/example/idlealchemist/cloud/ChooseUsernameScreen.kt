/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.cloud

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.UsernameMaxLength
import com.example.idlealchemist.model.usernameProblem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Result of checking whether a username is free. */
private enum class Availability { Unchecked, Checking, Available, Taken, Failed }

/** Wait after the last keystroke before asking the server, so typing doesn't spam it. */
private const val AvailabilityCheckDelayMillis = 400L

/**
 * Shown once per account, after sign-in: pick a unique username and decide whether to appear on
 * the global leaderboard. Availability is checked live while typing, and again by the server
 * when the name is claimed, in case someone takes it in between.
 *
 * @param accounts Username storage.
 * @param userId The signed-in account.
 * @param onClaimed Called with the account once its username is saved.
 * @param onSignOut Signs out instead of choosing a name.
 */
@Composable
fun ChooseUsernameScreen(
    accounts: PlayerAccountRepository,
    userId: String,
    onClaimed: (PlayerAccount) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var username by rememberSaveable { mutableStateOf("") }
    var visible by rememberSaveable { mutableStateOf(true) }
    var availability by rememberSaveable { mutableStateOf(Availability.Unchecked) }
    var working by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val name = username.trim()
    val problem = usernameProblem(name)

    // Live availability check, restarted on every keystroke.
    LaunchedEffect(name) {
        if (problem != null) {
            availability = Availability.Unchecked
            return@LaunchedEffect
        }
        availability = Availability.Checking
        delay(AvailabilityCheckDelayMillis)
        availability = try {
            if (accounts.isAvailable(name)) Availability.Available else Availability.Taken
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            error = friendlyAccountMessage(e)
            Availability.Failed
        }
    }

    fun claim() {
        if (problem != null || availability != Availability.Available || working) return
        working = true
        error = null
        scope.launch {
            try {
                onClaimed(accounts.claim(userId, name, visible))
            } catch (e: CancellationException) {
                throw e
            } catch (_: UsernameTakenException) {
                availability = Availability.Taken
            } catch (e: Throwable) {
                error = friendlyAccountMessage(e)
            } finally {
                working = false
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Choose a username",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "This is how other players see you on the global leaderboard. It must be unique.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                OutlinedTextField(
                    value = username,
                    onValueChange = { if (it.length <= UsernameMaxLength) { username = it; error = null } },
                    label = { Text("Username") },
                    singleLine = true,
                    enabled = !working,
                    isError = name.isNotEmpty() && (problem != null || availability == Availability.Taken),
                    supportingText = {
                        val (text, isError) = when {
                            name.isEmpty() -> "3-20 letters, numbers or underscores." to false
                            problem != null -> problem to true
                            availability == Availability.Checking -> "Checking…" to false
                            availability == Availability.Available -> "✓ $name is available" to false
                            availability == Availability.Taken -> "$name is taken. Try another." to true
                            availability == Availability.Failed -> "Couldn't check right now." to true
                            else -> "" to false
                        }
                        Text(
                            text = text,
                            color = when {
                                isError -> MaterialTheme.colorScheme.error
                                availability == Availability.Available -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { claim() }),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Show me on the global leaderboard", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = if (visible) "Other players can see your username and stats."
                            else "Your stats stay private. You can change this later.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = visible, onCheckedChange = { visible = it }, enabled = !working)
                }

                error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }

                Button(
                    onClick = { claim() },
                    enabled = !working && problem == null && availability == Availability.Available,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (working) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Continue")
                    }
                }
                TextButton(onClick = onSignOut, enabled = !working, modifier = Modifier.fillMaxWidth()) {
                    Text("Sign out")
                }
            }
        }
    }
}
