package com.example.idlealchemist.ui.screens

import com.example.idlealchemist.theme.ClickerTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.GameState
import com.example.idlealchemist.feature.tutorial.tutorialTarget
import com.example.idlealchemist.model.TutorialTarget
import com.example.idlealchemist.ui.components.ActivePotionsRow
import com.example.idlealchemist.ui.components.ApprenticeUpgrade
import com.example.idlealchemist.ui.components.ClickArea
import com.example.idlealchemist.ui.components.DisplayCurrentPoints
import com.example.idlealchemist.ui.components.ExtraClickUpgrade
import com.example.idlealchemist.ui.components.UnlockBanner
import com.example.idlealchemist.ui.components.UpgradeCard
import org.jetbrains.compose.resources.DrawableResource
import idlealchemist.shared.generated.resources.Res
import idlealchemist.shared.generated.resources.icon_stir
import org.jetbrains.compose.resources.painterResource
import androidx.compose.foundation.lazy.items
import idlealchemist.shared.generated.resources.icon_apprentice
import idlealchemist.shared.generated.resources.cauldron
import idlealchemist.shared.generated.resources.icon_potion
import idlealchemist.shared.generated.resources.nav_grimoire
import com.example.idlealchemist.model.AlembicSparksPerSecond
import com.example.idlealchemist.model.BellowsPercentPerLevel
import com.example.idlealchemist.model.StageUpgrade
import com.example.idlealchemist.model.StageUpgrades
import com.example.idlealchemist.model.isUnlocked

data class Upgrade(
    val id: Int,
    val icon: DrawableResource,
    val name: String,
    val description: String,
    val level: Int,
    val cost: Int,
    val actionLevel: String,
    val onClick: () -> Unit
)

fun upgrade(
    state: GameState,
    onBuyExtraClick: () -> Unit,
    onBuyApprentice: () -> Unit,
    onBuyExtraHand: () -> Unit
) : List<Upgrade> = listOf(
    Upgrade(
       id = 0,
        icon = Res.drawable.icon_stir,
        name = "Stronger Grip",
        description = stirDescription(state),
        level = state.clickPower - 1,
        cost = state.stirPrice,
        actionLevel = "Tap",
        onClick = onBuyExtraClick
    ),
    Upgrade(
        id = 1,
        icon = Res.drawable.icon_apprentice,
        name = "Apprentice",
        description = apprenticeDescription(state),
        level = state.apprenticeCount,
        cost = state.apprenticePrice,
        actionLevel = "Recruit",
        onClick = onBuyApprentice
    ),
    Upgrade(
        id = 2,
        icon = Res.drawable.icon_stir,
        name = "Extra Hand",
        description = "x${state.extraHandCount} per tap",
        level = state.extraHandCount - 1,
        cost = state.extraHandPrice,
        actionLevel = "Hire",
        onClick = onBuyExtraHand
    )
)

/**
 * Upgrades that later stages unlock (Alembic from stage 11, Ember Bellows from 21,
 * Transmutation Circle from 35). Only the ones this stage has unlocked are listed.
 */
fun stageUpgrades(state: GameState, onBuy: (upgradeId: String) -> Unit): List<Upgrade> =
    StageUpgrades.all.filter { state.isUnlocked(it) }.map { upgrade ->
        val level = state.levelOf(upgrade)
        Upgrade(
            id = 3 + StageUpgrades.all.indexOf(upgrade),
            icon = when (upgrade) {
                StageUpgrades.Alembic -> Res.drawable.icon_potion
                StageUpgrades.EmberBellows -> Res.drawable.cauldron
                else -> Res.drawable.nav_grimoire
            },
            name = upgrade.name,
            description = when (upgrade) {
                StageUpgrades.Alembic -> "+ ${level * AlembicSparksPerSecond} per second"
                StageUpgrades.EmberBellows -> "+ ${level * BellowsPercentPerLevel}% all sparks"
                else -> "Taps add ${level}s of brewing"
            },
            level = level,
            cost = state.priceOf(upgrade),
            actionLevel = when (upgrade) {
                StageUpgrades.Alembic -> "Build"
                StageUpgrades.EmberBellows -> "Fan"
                else -> "Draw"
            },
            onClick = { onBuy(upgrade.id) },
        )
    }

/** The next upgrade this stage hasn't unlocked yet, if it is on the trail at all. */
private fun nextLockedUpgrade(state: GameState): StageUpgrade? =
    if (state.stageNumber <= 0) null else StageUpgrades.all.firstOrNull { !state.isUnlocked(it) }

/** Sparks per tap from Stronger Grip, including the Stronger Hands Essence bonus. */
private fun stirDescription(state: GameState): String =
    "+ ${state.clickPower + state.bonusClickPower} per tap"

/** Sparks per second from apprentices, including the Swift Apprentices Essence bonus. */
private fun apprenticeDescription(state: GameState): String =
    "+ ${state.apprenticeCount * (1 + state.bonusApprenticePower)} per second"

/**
 * Main page for the Clicker Game. Stateless: the game lives in GameRepository, this page only
 * draws [state] and reports taps and purchases upward.
 *
 * AI -> restyled the layout with the alchemy theme, moved the game state into GameRepository so the
 * achievements and shop screens can share it, all original game logic was written by me
 */
@Composable
fun ClickerPage(
    state: GameState,
    onTap: () -> Unit,
    onBuyExtraClick: () -> Unit,
    onBuyApprentice: () -> Unit,
    onBuyExtraHand: () -> Unit,
    apprenticesAllowed: Boolean = true,
    /** False when the caller shows achievement notices somewhere else (e.g. a stage's objective card). */
    showUnlockBanner: Boolean = true,
    /** Buys an upgrade unlocked by later stages, by its [StageUpgrades] ID. */
    onBuyStageUpgrade: (upgradeId: String) -> Unit = {},
    modifier: Modifier = Modifier
) {

    // Stages with the "no apprentices" restriction hide the Apprentice upgrade (id 1).
    val upgrades = upgrade(state, onBuyExtraClick, onBuyApprentice, onBuyExtraHand)
        .filter { apprenticesAllowed || it.id != 1 } +
        stageUpgrades(state, onBuyStageUpgrade)
    val nextLocked = nextLockedUpgrade(state)
    BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        // Phones stack the cauldron above the upgrades; wide windows (browser, tablet) put the
        // cauldron beside the list so neither column becomes a long empty strip.
        val wide = maxWidth >= WideLayoutBreakpoint

        if (wide) {
            Row(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                BrewColumn(
                    state = state,
                    showUnlockBanner = showUnlockBanner,
                    onTap = onTap,
                    // Wide windows have height to spare: the cauldron sits in the middle of the space
                    // under the sparks banner, so both columns start at the same line.
                    stretch = true,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    UpgradesTitle(nextLocked)
                    UpgradeList(state, upgrades, Modifier.weight(1f))
                }
            }
        } else {
            Column(
                Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                BrewColumn(state = state, showUnlockBanner = showUnlockBanner, onTap = onTap)
                UpgradesTitle(nextLocked)
                UpgradeList(state, upgrades, Modifier.weight(1f))
            }
        }
    }
}

/** Sparks counter over the tappable cauldron. */
@Composable
private fun BrewColumn(
    state: GameState,
    showUnlockBanner: Boolean,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
    /** True when the cauldron should fill the space under the sparks banner instead of a fixed height. */
    stretch: Boolean = false,
) {
    Column(modifier) {
        DisplayCurrentPoints(
            state.points,
            state.autoGain,
            Modifier.tutorialTarget(TutorialTarget.SparksCounter),
        )

        if (stretch) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                CauldronArea(state, showUnlockBanner, onTap)
            }
        } else {
            CauldronArea(state, showUnlockBanner, onTap)
        }
    }
}

/** The cauldron itself, with the unlock banners and active potions floating over its top edge. */
@Composable
private fun CauldronArea(
    state: GameState,
    showUnlockBanner: Boolean,
    onTap: () -> Unit,
) {
    // The cauldron area has a fixed height; unlock banners and active potions float over its top
    // edge instead of taking space from it, so the cauldron never changes size.
    Box(Modifier.fillMaxWidth().tutorialTarget(TutorialTarget.Cauldron)) {
        ClickArea(clickPower = state.clickGain, onClick = onTap)
        Column(Modifier.align(Alignment.TopCenter).fillMaxWidth()) {
            state.unlockNotice?.takeIf { showUnlockBanner }?.let {
                UnlockBanner(it, Modifier.padding(top = 6.dp))
            }
            if (state.activePotions.isNotEmpty()) ActivePotionsRow(state.activePotions)
        }
    }
}

/** "UPGRADES" heading, plus a hint about the next upgrade the trail unlocks. */
@Composable
private fun UpgradesTitle(nextLocked: StageUpgrade?) {
    Text(
        text = "UPGRADES",
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
        color = ClickerTheme.colors.vellum,
        modifier = Modifier.padding(start = 4.dp, bottom = if (nextLocked == null) 8.dp else 2.dp)
    )
    if (nextLocked != null) {
        Text(
            text = "New upgrade at stage ${nextLocked.unlockStage}: ${nextLocked.name}",
            style = MaterialTheme.typography.labelSmall,
            color = ClickerTheme.colors.vellum.copy(alpha = 0.7f),
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
    }
}

/** Scrollable list of the upgrades this stage can buy. */
@Composable
private fun UpgradeList(
    state: GameState,
    upgrades: List<Upgrade>,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.tutorialTarget(TutorialTarget.Upgrades)) {
        items(upgrades, key = { it.id }) { upgrade ->
            UpgradeCard(
                icon = painterResource(upgrade.icon),
                name = upgrade.name,
                description = upgrade.description,
                level = upgrade.level,
                cost = upgrade.cost,
                points = state.points,
                actionLabel = upgrade.actionLevel,
                onClick = upgrade.onClick
            )
        }
    }
}

/** Width from which the cauldron and the upgrade list sit side by side. */
private val WideLayoutBreakpoint = 840.dp
