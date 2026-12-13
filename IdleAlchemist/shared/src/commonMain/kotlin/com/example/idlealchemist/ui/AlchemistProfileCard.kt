package com.example.idlealchemist.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.AlchemistProfile
import com.example.idlealchemist.model.WardrobeItem
import com.example.idlealchemist.model.WardrobeSlot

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
