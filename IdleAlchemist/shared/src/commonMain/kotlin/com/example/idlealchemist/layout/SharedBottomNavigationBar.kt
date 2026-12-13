package com.example.idlealchemist.layout

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.navigation.AppRoute
import com.example.idlealchemist.feature.tutorial.tutorialTarget
import com.example.idlealchemist.model.TutorialTarget
import idlealchemist.shared.generated.resources.Res
import idlealchemist.shared.generated.resources.nav_achievements
import idlealchemist.shared.generated.resources.nav_shop
import idlealchemist.shared.generated.resources.nav_trail
import idlealchemist.shared.generated.resources.nav_wardrobe
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/**
 * Displays navigation for the game's main screens: Trail, Achievements, Shop and Wardrobe.
 *
 * Every account plays as one alchemist that is created automatically, so all four tabs are
 * always available. Contact and the Academy Codex live in the top bar's ••• menu.
 *
 * @param currentRoute Destination currently displayed.
 * @param onTrail Called when the trail is selected.
 * @param onAchievements Called when achievements are selected.
 * @param onShop Called when the shop is selected.
 * @param onWardrobe Called when the wardrobe is selected.
 * @param shopHasNew Shows a "NEW" badge on the Shop tab when something was just unlocked there.
 * @param modifier Configuration applied to the navigation bar.
 */
@Composable
fun SharedBottomNavigationBar(
    currentRoute: AppRoute?,
    onTrail: () -> Unit,
    onAchievements: () -> Unit,
    onShop: () -> Unit,
    onWardrobe: () -> Unit,
    modifier: Modifier = Modifier,
    shopHasNew: Boolean = false,
) {
    NavigationBar(
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Destination(
            selected = currentRoute is AppRoute.CrucibleTrail || currentRoute is AppRoute.Stage,
            icon = Res.drawable.nav_trail,
            label = "Trail",
            onClick = onTrail,
        )
        Destination(
            selected = currentRoute is AppRoute.Achievements,
            icon = Res.drawable.nav_achievements,
            label = "Achievements",
            onClick = onAchievements,
            target = TutorialTarget.NavAchievements,
        )
        Destination(
            selected = currentRoute is AppRoute.Shop,
            icon = Res.drawable.nav_shop,
            label = "Shop",
            onClick = onShop,
            target = TutorialTarget.NavShop,
            badge = if (shopHasNew) "NEW" else null,
        )
        Destination(
            selected = currentRoute == AppRoute.Wardrobe,
            icon = Res.drawable.nav_wardrobe,
            label = "Wardrobe",
            onClick = onWardrobe,
            target = TutorialTarget.NavWardrobe,
        )
    }
}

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
private fun RowScope.Destination(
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
