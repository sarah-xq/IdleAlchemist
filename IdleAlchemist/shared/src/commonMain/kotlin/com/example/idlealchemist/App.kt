package com.example.idlealchemist

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.tooling.preview.Preview
import com.example.idlealchemist.cloud.AccountGate
import com.example.idlealchemist.cloud.CloudSaveGate
import com.example.idlealchemist.designsystem.AlchemicalTheme
import com.example.idlealchemist.ui.ProfileRepositoryProvider

/**
 * Application root: theme, account sign-in, the player's cloud save, then the game.
 *
 * When Supabase isn't configured (blank keys in local.properties) the game runs offline
 * with no sign-in, exactly as before.
 */
@Composable
@Preview
fun App() {
    AlchemicalTheme {
        AccountGate { cloud ->
            // Each account gets a fresh profile list and navigation history.
            key(cloud?.account?.userId) {
                ProfileRepositoryProvider {
                    if (cloud == null) {
                        GameContent(onSignOut = null, saveError = null)
                    } else {
                        CloudSaveGate(cloud) { onSignOut, saveError ->
                            GameContent(onSignOut = onSignOut, saveError = saveError)
                        }
                    }
                }
            }
        }
    }
}
