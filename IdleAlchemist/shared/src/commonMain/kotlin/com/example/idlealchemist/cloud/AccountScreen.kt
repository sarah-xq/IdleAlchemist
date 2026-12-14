/*
 * Main coding: William Domingue-Fraser, with help from Claude (AI) on Supabase accounts and the global leaderboard.
 * AI-generated code: ~90% (part of the Supabase / global leaderboard AI level-up)
 */
package com.example.idlealchemist.cloud

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Minimum password length Supabase accepts by default. */
private const val MinPasswordLength = 6

/**
 * Sign-in and account creation screen shown before the game when Supabase is configured.
 *
 * @param accounts Account operations backed by Supabase Auth.
 * @param modifier Layout configuration supplied by the caller.
 */
@Composable
fun AccountScreen(
    accounts: AccountRepository,
    modifier: Modifier = Modifier,
) {
    var creatingAccount by rememberSaveable { mutableStateOf(false) }
    var email by rememberSaveable { mutableStateOf("") }
    // Kept out of saved state on purpose, so the password isn't written to disk.
    var password by remember { mutableStateOf("") }
    // Second copy of the password when creating an account, to catch typos.
    var confirmPassword by remember { mutableStateOf("") }
    // Hidden by default; the Show button lets players check what they typed.
    var passwordVisible by remember { mutableStateOf(false) }
    var working by rememberSaveable { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var info by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun submit() {
        val trimmedEmail = email.trim()
        error = accountFormError(trimmedEmail, password, confirmPassword, creatingAccount)
        if (error != null || working) return

        working = true
        info = null
        scope.launch {
            try {
                if (creatingAccount) {
                    if (accounts.signUp(trimmedEmail, password) == SignUpResult.ConfirmEmail) {
                        info = "Account created. Check $trimmedEmail for a confirmation link, then sign in."
                        creatingAccount = false
                        password = ""
                        confirmPassword = ""
                    }
                } else {
                    accounts.signIn(trimmedEmail, password)
                }
                // On success the account state changes and the game replaces this screen.
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                error = e.message ?: "Something went wrong. Try again."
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
                    text = "Idle Alchemist",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = if (creatingAccount) {
                        "Create an account to save your alchemists and progress."
                    } else {
                        "Sign in to continue your journey on any device."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (creatingAccount) {
                    // A new account starts empty: players coming back after an update or a
                    // reinstall must sign in to the account they already have.
                    Text(
                        text = "Played before? Sign in with the same email instead. " +
                            "A new account starts with no progress.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; error = null },
                    label = { Text("Email") },
                    singleLine = true,
                    enabled = !working,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; error = null },
                    label = { Text("Password") },
                    supportingText = if (creatingAccount) {
                        { Text("At least $MinPasswordLength characters") }
                    } else {
                        null
                    },
                    singleLine = true,
                    enabled = !working,
                    trailingIcon = {
                        TextButton(
                            onClick = { passwordVisible = !passwordVisible },
                            enabled = !working,
                        ) {
                            Text(if (passwordVisible) "Hide" else "Show")
                        }
                    },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        // Creating an account moves on to the confirm box; signing in submits.
                        imeAction = if (creatingAccount) ImeAction.Next else ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (creatingAccount) {
                    val mismatch = confirmPassword.isNotEmpty() && confirmPassword != password
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; error = null },
                        label = { Text("Confirm password") },
                        // Points out a typo as soon as the two passwords differ.
                        isError = mismatch,
                        supportingText = if (mismatch) {
                            { Text("Passwords don't match") }
                        } else {
                            null
                        },
                        singleLine = true,
                        enabled = !working,
                        // Follows the same Show / Hide choice as the password box.
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(onDone = { submit() }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                error?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                info?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                Button(
                    onClick = { submit() },
                    enabled = !working,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (working) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(if (creatingAccount) "Create account" else "Sign in")
                    }
                }

                TextButton(
                    onClick = {
                        creatingAccount = !creatingAccount
                        passwordVisible = false
                        confirmPassword = ""
                        error = null
                        info = null
                    },
                    enabled = !working,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (creatingAccount) {
                            "Already have an account? Sign in"
                        } else {
                            "New here? Create an account"
                        },
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

/**
 * Checks the sign-in / create-account form before anything is sent to Supabase.
 *
 * @param email Trimmed email address.
 * @param password Password as typed.
 * @param confirmPassword Second copy of the password (only checked when creating an account).
 * @param creatingAccount Whether the player is creating an account rather than signing in.
 * @return A message to show the player, or null when the form is ready to send.
 */
internal fun accountFormError(
    email: String,
    password: String,
    confirmPassword: String,
    creatingAccount: Boolean,
): String? = when {
    "@" !in email || "." !in email.substringAfter("@") ->
        "Enter a valid email address."
    password.length < MinPasswordLength ->
        "Use a password with at least $MinPasswordLength characters."
    creatingAccount && confirmPassword != password ->
        "Passwords don't match. Type the same password in both boxes."
    else -> null
}
