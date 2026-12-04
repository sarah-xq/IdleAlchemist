package com.example.idlealchemist

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.idlealchemist.cloud.AccountGate
import com.example.idlealchemist.cloud.CloudSaveGate
import com.example.idlealchemist.data.TrailProgressViewModel
import com.example.idlealchemist.designsystem.AlchemicalTheme
import com.example.idlealchemist.feature.stage.StageRoute
import com.example.idlealchemist.feature.codex.AcademyCodexScreen
import com.example.idlealchemist.feature.grimoire.GrimoireRoute
import com.example.idlealchemist.feature.trail.CrucibleTrailRoute
import com.example.idlealchemist.feature.wardrobe.WardrobeRoute
import com.example.idlealchemist.layout.OverflowMenu
import com.example.idlealchemist.layout.SharedBottomNavigationBar
import com.example.idlealchemist.navigation.AppBackStackConfiguration
import com.example.idlealchemist.navigation.AppRoute
import com.example.idlealchemist.navigation.profileOrNull
import com.example.idlealchemist.feature.onboarding.OnboardingRoute
import com.example.idlealchemist.feature.trail.CrucibleTrailStages
import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.model.ProfileProgress
import com.example.idlealchemist.model.availableEssence
import com.example.idlealchemist.model.achievementsGame
import com.example.idlealchemist.ui.screens.AchievementsScreen
import com.example.idlealchemist.ui.screens.ContactScreen
import com.example.idlealchemist.ui.screens.MessageDetailScreen
import com.example.idlealchemist.ui.screens.MessagesScreen
import com.example.idlealchemist.ui.screens.ShopScreen
import com.example.idlealchemist.ui.LocalProfileRepository
import com.example.idlealchemist.model.leaderboardStatsOf
import com.example.idlealchemist.ui.ProfileRepositoryProvider
import kotlin.collections.get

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

/**
 * Assembles every screen with shared navigation and session data.
 *
 * Registration remains the root destination. The shared repository stays
 * alive while navigation entries change.
 *
 * @param onSignOut Signs the player out, or null when playing offline.
 * @param saveError Latest cloud save problem to show, or null when saving works.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GameContent(
    onSignOut: (() -> Unit)?,
    saveError: String?,
) {
    val repository = LocalProfileRepository.current
    val profiles by repository.profiles.collectAsState()

    // A returning player who already has alchemists opens on the trail of their most recent
    // one. Onboarding stays underneath, as after creating an alchemist, so Back and profile
    // removal behave the same. Read once: the saved back stack takes over after rotation.
    val startRoutes = remember {
        listOfNotNull(
            AppRoute.Onboarding(),
            profiles.lastOrNull()?.let { profile -> AppRoute.CrucibleTrail(profile) },
        )
    }
    val backStack = rememberNavBackStack(
        AppBackStackConfiguration,
        *startRoutes.toTypedArray(),
    )
    val deepLinkResolver = remember { RouterDeepLinkResolver() }

    val trailProgress = viewModel { TrailProgressViewModel() }

    val currentRoute = backStack.lastOrNull() as? AppRoute

    val allProgress by trailProgress.progress.collectAsState()
    val messages by trailProgress.messages.collectAsState()

    val previousTrailProfile = backStack
        .filterIsInstance<AppRoute>()
        .lastOrNull { route -> route.profileOrNull != null }
        ?.profileOrNull
        ?.takeIf { candidate ->
            profiles.any { profile ->
                profile.id == candidate.id
            }
        }

    DisposableEffect(Unit) {
        ExternalUriHandler.listener = { uri ->
            deepLinkResolver.resolve(uri)?.let { safeBackStackList ->
                // Clear the old stack and apply the safe new list atomically
                backStack.clear()
                backStack.addAll(safeBackStackList)
            }
        }
        onDispose {
            ExternalUriHandler.listener = null
        }
    }

    val trailProfile = previousTrailProfile
        ?: profiles.lastOrNull()

    val title = when (currentRoute) {
        is AppRoute.Onboarding -> "Alchemical Workshop"
        is AppRoute.CrucibleTrail -> "Crucible Trail"
        is AppRoute.Stage -> "Stage ${currentRoute.stageNumber}"
        is AppRoute.Achievements -> "Achievements"
        is AppRoute.Shop -> "Potion Shop"
        AppRoute.Grimoire -> "Grimoire"
        AppRoute.Wardrobe -> "Wizard Wardrobe"
        AppRoute.Contact -> "Contact"
        AppRoute.Messages -> "Sent Messages"
        is AppRoute.MessageDetail -> "Message"
        AppRoute.AcademyCodex -> "Academy Codex"
        null -> "Alchemical Workshop"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(title)
                    },
                    navigationIcon = {
                        // The trail is the player's home screen: no Back button there, so it
                        // never leads back to creating an alchemist (Create is in the nav bar).
                        if (backStack.size > 1 && currentRoute !is AppRoute.CrucibleTrail) {
                            TextButton(
                                onClick = {
                                    popDestination(backStack)
                                },
                            ) {
                                Text("Back")
                            }
                        }
                    },
                    actions = {
                        // Less-used destinations live here, keeping the bottom bar to four tabs.
                        OverflowMenu(
                            onCodex = {
                                navigateTo(
                                    backStack = backStack,
                                    destination = AppRoute.AcademyCodex,
                                )
                            },
                            onContact = {
                                navigateTo(
                                    backStack = backStack,
                                    destination = AppRoute.Contact,
                                )
                            },
                            onAlchemists = {
                                navigateTo(
                                    backStack = backStack,
                                    destination = AppRoute.Grimoire,
                                )
                            },
                            onSignOut = onSignOut,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor =
                            MaterialTheme.colorScheme.background,
                    ),
                )
                // Cloud save problems (e.g. offline) are shown here; playing continues normally.
                saveError?.let { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                }
            }
        },
        bottomBar = {
            SharedBottomNavigationBar(
                currentRoute = currentRoute,
                hasAlchemist = trailProfile != null,
                onCreate = {
                    navigateTo(
                        backStack = backStack,
                        destination = AppRoute.Onboarding(),
                    )
                },
                onTrail = {
                    trailProfile?.let { profile ->
                        navigateTo(
                            backStack = backStack,
                            destination =
                                AppRoute.CrucibleTrail(profile),
                        )
                    }
                },
                onAchievements = {
                    trailProfile?.let { profile ->
                        navigateTo(
                            backStack = backStack,
                            destination = AppRoute.Achievements(profile),
                        )
                    }
                },
                onShop = {
                    trailProfile?.let { profile ->
                        navigateTo(
                            backStack = backStack,
                            destination = AppRoute.Shop(profile),
                        )
                    }
                },
                onWardrobe = {
                    navigateTo(
                        backStack = backStack,
                        destination = AppRoute.Wardrobe,
                    )
                },
            )
        },
    ) { innerPadding ->
        NavDisplay(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            backStack = backStack,
            onBack = {
                popDestination(backStack)
            },
            entryProvider = entryProvider {
                entry<AppRoute.Onboarding> { route ->
                    OnboardingRoute(
                        onProfileCreated = { profile ->
                            navigateTo(
                                backStack = backStack,
                                destination =
                                    AppRoute.CrucibleTrail(profile),
                            )
                        },
                        name = route.name,
                        location = route.location,
                        sendResult = route.sendResult,
                    )
                }

                entry<AppRoute.CrucibleTrail> { route ->
                    CrucibleTrailRoute(
                        profile = route.profile,
                        trailProgress = trailProgress,
                        onPlayStage = { stageNumber ->
                            navigateTo(
                                backStack = backStack,
                                destination =
                                    AppRoute.Stage(route.profile, stageNumber),
                            )
                        },
                        onCreateAnother = {
                            navigateTo(
                                backStack = backStack,
                                destination = AppRoute.Onboarding(),
                            )
                        },
                    )
                }

                entry<AppRoute.Stage> { route ->
                    StageRoute(
                        profile = route.profile,
                        stageNumber = route.stageNumber,
                        trailProgress = trailProgress,
                        onOpenStage = { stageNumber ->
                            replaceDestination(
                                backStack = backStack,
                                destination =
                                    AppRoute.Stage(route.profile, stageNumber),
                            )
                        },
                        onBackToTrail = {
                            navigateTo(
                                backStack = backStack,
                                destination =
                                    AppRoute.CrucibleTrail(route.profile),
                            )
                        },
                    )
                }

                entry<AppRoute.Achievements> { route ->
                    val profileProgress =
                        allProgress[route.profile.id] ?: ProfileProgress()

                    val accountProfiles by LocalProfileRepository.current.profiles.collectAsState()

                    AchievementsScreen(
                        state = profileProgress.achievementsGame(),
                        // The whole account's numbers for the leaderboard tab.
                        leaderboardStats = leaderboardStatsOf(
                            accountProfiles,
                            allProgress,
                            trailProgress.progressionStages,
                        ),
                        onDelete = { achievementId ->
                            trailProgress.deleteAchievement(
                                route.profile.id,
                                achievementId,
                            )
                        },
                    )
                }

                entry<AppRoute.Shop> { route ->
                    val stageNumber = trailProgress.shopStage(route.profile.id)
                    val stage = trailProgress.stageByNumber(stageNumber)
                        ?: trailProgress.progressionStages.first()
                    val profileProgress = allProgress[route.profile.id] ?: ProfileProgress()
                    val stageGame = profileProgress.levels[stageNumber]?.game ?: GameState()

                    ShopScreen(
                        state = stageGame,
                        subtitle = if (stage.allowsPotions) {
                            "Potions boost stage ${stage.number}: ${stage.title}"
                        } else {
                            "Stage ${stage.number} forbids potions"
                        },
                        potionsAllowed = stage.allowsPotions,
                        onBuy = { potionId ->
                            trailProgress.buyPotion(route.profile.id, potionId)
                        },
                        // Essence section: permanent upgrades paid with stage rewards.
                        essenceAvailable = profileProgress.availableEssence(trailProgress.progressionStages),
                        perks = profileProgress.perks,
                        onBuyPerk = { perkId ->
                            trailProgress.buyPerk(route.profile.id, perkId)
                        },
                    )
                }

                entry<AppRoute.Contact> {
                    ContactScreen(
                        sentCount = messages.size,
                        onSend = trailProgress::sendMessage,
                        onPreview = { id ->
                            backStack.add(AppRoute.MessageDetail(id))
                        },
                        onOpenList = {
                            backStack.add(AppRoute.Messages)
                        },
                    )
                }

                entry<AppRoute.Messages> {
                    MessagesScreen(
                        messages = messages,
                        onOpen = { id ->
                            backStack.add(AppRoute.MessageDetail(id))
                        },
                        onRemove = trailProgress::removeMessage,
                        onBack = {
                            popDestination(backStack)
                        },
                    )
                }

                entry<AppRoute.MessageDetail> { route ->
                    MessageDetailScreen(
                        message = messages.firstOrNull { message ->
                            message.id == route.id
                        },
                        onBack = {
                            popDestination(backStack)
                        },
                    )
                }

                entry<AppRoute.Wardrobe> {
                    // The wardrobe belongs to the alchemist whose trail is open; before the first
                    // one exists the screen offers to create them.
                    val wardrobeProfile = trailProfile
                    val wardrobeProgress = wardrobeProfile
                        ?.let { profile -> allProgress[profile.id] }
                        ?: ProfileProgress()

                    WardrobeRoute(
                        profile = wardrobeProfile,
                        progress = wardrobeProgress,
                        essenceAvailable = wardrobeProgress.availableEssence(
                            trailProgress.progressionStages,
                        ),
                        onBuyItem = { itemId ->
                            wardrobeProfile?.let { profile ->
                                trailProgress.buyWardrobeItem(profile.id, itemId)
                            } ?: false
                        },
                        onEquipItem = { itemId ->
                            wardrobeProfile?.let { profile ->
                                trailProgress.equipWardrobeItem(profile.id, itemId)
                            }
                        },
                        onCreateAlchemist = {
                            navigateTo(
                                backStack = backStack,
                                destination = AppRoute.Onboarding(),
                            )
                        },
                    )
                }

                entry<AppRoute.Grimoire> {
                    GrimoireRoute(
                        onCreateProfile = {
                            navigateTo(
                                backStack = backStack,
                                destination = AppRoute.Onboarding(),
                            )
                        },
                        onProfileRemoved = { profileId ->
                            trailProgress.removeProfile(profileId)
                            removeProfileRoutes(
                                backStack = backStack,
                                profileId = profileId,
                            )
                        },
                    )
                }

                entry<AppRoute.AcademyCodex> {
                    AcademyCodexScreen()
                }
            },
        )
    }
}

/**
 * Opens a destination without adding another copy of an existing entry.
 *
 * Existing destinations are revealed by removing entries above them.
 * New destinations are appended to the current history.
 *
 * @param backStack Application-owned navigation history.
 * @param destination Destination and any associated profile argument.
 */
private fun navigateTo(
    backStack: NavBackStack<NavKey>,
    destination: AppRoute,
) {
    if (backStack.lastOrNull() == destination) {
        return
    }

    val existingIndex = backStack.indexOfLast { route ->
        route == destination
    }

    if (existingIndex >= 0) {
        while (backStack.lastIndex > existingIndex) {
            backStack.removeAt(backStack.lastIndex)
        }
    } else {
        backStack.add(destination)
    }
}

/**
 * Swaps the current destination for another, so moving from one stage
 * to the next does not stack every stage in the history.
 *
 * @param backStack Application-owned navigation history.
 * @param destination Destination shown in place of the current one.
 */
private fun replaceDestination(
    backStack: NavBackStack<NavKey>,
    destination: AppRoute,
) {
    if (backStack.size > 1) {
        backStack[backStack.lastIndex] = destination
    } else {
        backStack.add(destination)
    }
}

/**
 * Removes the current destination while preserving the root entry.
 *
 * @param backStack Application-owned navigation history.
 */
private fun popDestination(
    backStack: NavBackStack<NavKey>,
) {
    if (backStack.size > 1) {
        backStack.removeAt(backStack.lastIndex)
    }
}

/**
 * Removes every destination snapshot belonging to a deleted profile.
 *
 * @param backStack Application-owned navigation history.
 * @param profileId Identifier removed from the shared repository.
 */
private fun removeProfileRoutes(
    backStack: NavBackStack<NavKey>,
    profileId: String,
) {
    for (index in backStack.lastIndex downTo 1) {
        val route = backStack[index] as? AppRoute

        if (route?.profileOrNull?.id == profileId) {
            backStack.removeAt(index)
        }
    }
}
