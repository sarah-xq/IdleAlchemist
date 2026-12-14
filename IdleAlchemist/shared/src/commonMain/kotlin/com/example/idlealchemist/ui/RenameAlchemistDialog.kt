package com.example.idlealchemist.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.idlealchemist.model.AlchemistNameMaxLength
import com.example.idlealchemist.model.alchemistNameProblem

/**
 * Asks for a new alchemist name and validates it before handing it back.
 *
 * @param currentName Name the field starts with.
 * @param onDismiss Called when the player cancels or taps outside the dialog.
 * @param onSave Called with the trimmed name once it passes [alchemistNameProblem].
 */
@Composable
internal fun RenameAlchemistDialog(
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
