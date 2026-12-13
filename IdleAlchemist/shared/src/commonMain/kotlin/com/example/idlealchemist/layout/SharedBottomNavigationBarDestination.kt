package com.example.idlealchemist.layout

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.feature.tutorial.tutorialTarget
import com.example.idlealchemist.model.TutorialTarget
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * One navigation bar destination with a pixel-art icon.
 *
 * The icons are full-colour art in the game palette, so they are not tinted.
 *
 * @param selected Whether this destination is currently displayed.
 * @param icon Pixel-art icon; decorative, since the label names the destination.
 * @param label Destination name, always shown.
 * @param onClick Called when the destination is selected.
 */
@Composable
internal fun RowScope.Destination(
    selected: Boolean,
    icon: DrawableResource,
    label: String,
    onClick: () -> Unit,
    target: TutorialTarget? = null,
    badge: String? = null,
) {
    NavigationBarItem(
        // Lets the guided tour spotlight this tab.
        modifier = if (target != null) Modifier.tutorialTarget(target) else Modifier,
        selected = selected,
        onClick = onClick,
        icon = {
            BadgedBox(
                badge = {
                    if (badge != null) {
                        Badge(containerColor = MaterialTheme.colorScheme.tertiary) { Text(badge) }
                    }
                },
            ) {
                Image(
                    painter = painterResource(icon),
                    contentDescription = if (badge != null) "$label, $badge" else null,
                    modifier = Modifier.size(24.dp),
                )
            }
        },
        label = {
            Text(
                text = label,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}
