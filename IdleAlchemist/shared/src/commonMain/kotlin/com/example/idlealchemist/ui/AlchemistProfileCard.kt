package com.example.idlealchemist.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.feature.wardrobe.WizardPortrait
import com.example.idlealchemist.model.AlchemistNameMaxLength
import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.WardrobeItem
import com.example.idlealchemist.model.WardrobeSlot
import com.example.idlealchemist.model.alchemistNameProblem

/**
 * Displays the active alchemist received through navigation, wearing their current outfit.
 *
 * The outfit portrait and identity stack vertically when the card becomes narrow.
 *
 * @param profile Profile snapshot passed from Screen 1.
 * @param equipped Worn cosmetic per slot, drawn as the card's still portrait.
 * @param onRename Called with the trimmed new name when the player saves a rename.
 * @param modifier Layout configuration applied to the card.
 */
@Composable
fun AlchemistProfileCard(
    profile: AlchemistProfile,
    equipped: Map<WardrobeSlot, WardrobeItem?> = emptyMap(),
    onRename: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var renaming by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "ACTIVE ALCHEMIST",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
            )

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (maxWidth < 340.dp) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        OutfitPortrait(equipped = equipped)

                        ProfileIdentity(
                            profile = profile,
                            onRename = { renaming = true },
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        OutfitPortrait(equipped = equipped)

                        ProfileIdentity(
                            profile = profile,
                            onRename = { renaming = true },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Text(
                text = profile.motto,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (renaming) {
        RenameAlchemistDialog(
            currentName = profile.alias,
            onDismiss = { renaming = false },
            onSave = { newName ->
                renaming = false
                onRename(newName)
            },
        )
    }
}

/**
 * The still portrait of the worn outfit in the space the remote avatar used to take.
 *
 * @param equipped Worn cosmetic per slot.
 */
@Composable
private fun OutfitPortrait(
    equipped: Map<WardrobeSlot, WardrobeItem?>,
) {
    WizardPortrait(
        equipped = equipped,
        modifier = Modifier.size(width = 84.dp, height = 104.dp),
    )
}

/**
 * Displays a player's name, a rename control and their elemental affinity.
 *
 * @param profile Player identity to display.
 * @param onRename Called when the player asks to change the name.
 * @param modifier Layout configuration applied to the identity column.
 */
@Composable
private fun ProfileIdentity(
    profile: AlchemistProfile,
    onRename: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = profile.alias,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            TextButton(
                onClick = onRename,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
            ) {
                Text(
                    text = "Rename",
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            shape = MaterialTheme.shapes.small,
        ) {
            Text(
                text = profile.elementalAffinity,
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 8.dp,
                ),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

/**
 * Asks for a new alchemist name and validates it before handing it back.
 *
 * @param currentName Name the field starts with.
 * @param onDismiss Called when the player cancels or taps outside the dialog.
 * @param onSave Called with the trimmed name once it passes [alchemistNameProblem].
 */
@Composable
private fun RenameAlchemistDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    var name by rememberSaveable(currentName) { mutableStateOf(currentName) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename alchemist") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { typed ->
                    name = typed
                    error = null
                },
                singleLine = true,
                label = { Text("Alchemist name") },
                isError = error != null,
                supportingText = {
                    Text(
                        text = error ?: "Up to $AlchemistNameMaxLength characters.",
                    )
                },
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val problem = alchemistNameProblem(name)
                    if (problem == null) {
                        onSave(name.trim())
                    } else {
                        error = problem
                    }
                },
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
