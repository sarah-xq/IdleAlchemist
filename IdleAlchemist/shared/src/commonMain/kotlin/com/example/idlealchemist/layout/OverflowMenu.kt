/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.layout

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import idlealchemist.shared.generated.resources.Res
import idlealchemist.shared.generated.resources.nav_more
import org.jetbrains.compose.resources.painterResource

/**
 * The top bar's ••• menu: destinations players open rarely, plus signing out.
 *
 * Keeping these here lets the bottom bar hold just the four main tabs on a phone.
 *
 * @param onCodex Opens the Academy Codex (game information).
 * @param onContact Opens the contact form.
 * @param onSignOut Signs the player out, or null when playing offline (item hidden).
 * @param musicOn Whether the background music plays now; the item offers the opposite action.
 * @param onToggleMusic Turns the background music on or off.
 */
@Composable
fun OverflowMenu(
    onCodex: () -> Unit,
    onContact: () -> Unit,
    onSignOut: (() -> Unit)?,
    /** Replays the guided tours; null hides the item (no alchemist yet). */
    onReplayTutorial: (() -> Unit)? = null,
    musicOn: Boolean = true,
    onToggleMusic: () -> Unit = {},
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Image(
                painter = painterResource(Res.drawable.nav_more),
                contentDescription = "More options",
                modifier = Modifier.size(24.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text("Information") },
                onClick = {
                    expanded = false
                    onCodex()
                },
            )
            DropdownMenuItem(
                text = { Text("Contact") },
                onClick = {
                    expanded = false
                    onContact()
                },
            )
            if (onReplayTutorial != null) {
                DropdownMenuItem(
                    text = { Text("Show tutorial") },
                    onClick = {
                        expanded = false
                        onReplayTutorial()
                    },
                )
            }
            DropdownMenuItem(
                text = { Text(if (musicOn) "Mute music" else "Play music") },
                onClick = {
                    expanded = false
                    onToggleMusic()
                },
            )
            if (onSignOut != null) {
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text("Sign out", color = MaterialTheme.colorScheme.error) },
                    onClick = {
                        expanded = false
                        onSignOut()
                    },
                )
            }
        }
    }
}
