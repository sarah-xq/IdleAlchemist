package com.example.idlealchemist.layout

import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.TutorialTarget
import com.example.idlealchemist.navigation.AppRoute
import idlealchemist.shared.generated.resources.Res
import idlealchemist.shared.generated.resources.nav_achievements
import idlealchemist.shared.generated.resources.nav_shop
import idlealchemist.shared.generated.resources.nav_trail
import idlealchemist.shared.generated.resources.nav_wardrobe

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
