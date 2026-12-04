package com.example.idlealchemist.layout

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.navigation.AppRoute
import idlealchemist.shared.generated.resources.Res
import idlealchemist.shared.generated.resources.nav_achievements
import idlealchemist.shared.generated.resources.nav_create
import idlealchemist.shared.generated.resources.nav_shop
import idlealchemist.shared.generated.resources.nav_trail
import idlealchemist.shared.generated.resources.nav_wardrobe
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** How faded a disabled destination's icon is (it has no alchemist to show yet). */
private const val DisabledIconAlpha = 0.35f

/**
 * Displays navigation for the game's main screens: four tabs, so every label fits on a phone.
 *
 * Before the player has an alchemist, the first tab is Create (the trail, achievements and
 * shop have nothing to show yet). Afterwards it becomes Trail; more alchemists are created from
 * the Wardrobe's overflow menu entry. Contact and the Academy Codex live in the top bar's ••• menu.
 *
 * @param currentRoute Destination currently displayed.
 * @param hasAlchemist Whether the player has an alchemist to show on the trail, achievements,
 * and shop.
 * @param onCreate Called when registration is selected.
 * @param onTrail Called when the trail is selected.
 * @param onAchievements Called when achievements are selected.
 * @param onShop Called when the potion shop is selected.
 * @param onWardrobe Called when the wardrobe is selected.
 * @param modifier Configuration applied to the navigation bar.
 */
@Composable
fun SharedBottomNavigationBar(
    currentRoute: AppRoute?,
    hasAlchemist: Boolean,
    onCreate: () -> Unit,
    onTrail: () -> Unit,
    onAchievements: () -> Unit,
    onShop: () -> Unit,
    onWardrobe: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier.border(1.dp, MaterialTheme.colorScheme.outline),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        if (hasAlchemist) {
            Destination(
                selected = currentRoute is AppRoute.CrucibleTrail ||
                        currentRoute is AppRoute.Stage,
                icon = Res.drawable.nav_trail,
                label = "Trail",
                onClick = onTrail,
            )
        } else {
            Destination(
                selected = currentRoute is AppRoute.Onboarding,
                icon = Res.drawable.nav_create,
                label = "Create",
                onClick = onCreate,
            )
        }

        Destination(
            selected = currentRoute is AppRoute.Achievements,
            enabled = hasAlchemist,
            icon = Res.drawable.nav_achievements,
            label = "Achievements",
            onClick = onAchievements,
        )

        Destination(
            selected = currentRoute is AppRoute.Shop,
            enabled = hasAlchemist,
            icon = Res.drawable.nav_shop,
            label = "Shop",
            onClick = onShop,
        )

        Destination(
            selected = currentRoute == AppRoute.Wardrobe,
            icon = Res.drawable.nav_wardrobe,
            label = "Wardrobe",
            onClick = onWardrobe,
        )
    }
}

/**
 * One navigation bar destination with a pixel-art icon.
 *
 * The icons are full-colour art in the game palette, so they are not tinted; a disabled
 * destination is shown faded instead.
 *
 * @param selected Whether this destination is currently displayed.
 * @param icon Pixel-art icon; decorative, since the label names the destination.
 * @param label Destination name, always shown.
 * @param onClick Called when the destination is selected.
 * @param enabled Whether the destination can be opened.
 */
@Composable
private fun RowScope.Destination(
    selected: Boolean,
    icon: DrawableResource,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    NavigationBarItem(
        selected = selected,
        enabled = enabled,
        onClick = onClick,
        icon = {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                alpha = if (enabled) 1f else DisabledIconAlpha,
            )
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
