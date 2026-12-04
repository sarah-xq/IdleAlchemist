/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.stage

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.idlealchemist.theme.ClickerTheme
import com.example.idlealchemist.ui.components.chunky

/**
 * The frame shared by the stage pop-ups: a centred chunky panel in the game's colours.
 *
 * @param onDismissRequest Called on Back or a tap outside, only when [dismissible].
 * @param dismissible False while the pop-up's buttons are locked, or when a choice is required.
 * @param content The pop-up's contents, stacked and centred.
 */
@Composable
fun StagePopupPanel(
    onDismissRequest: () -> Unit,
    dismissible: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = ClickerTheme.colors
    Dialog(
        onDismissRequest = { if (dismissible) onDismissRequest() },
        properties = DialogProperties(dismissOnBackPress = dismissible, dismissOnClickOutside = dismissible),
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .padding(bottom = 6.dp) // room for the panel's ledge
                .chunky(c.panel, c.panelEdge, radius = 10.dp, depth = 6.dp)
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content,
        )
    }
}
