/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.tutorial

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.Tutorial
import com.example.idlealchemist.theme.ClickerTheme

/** How much the screen around the spotlight is darkened. */
private const val DimAlpha = 0.72f

/** Space left around a spotlighted element, in dp. */
private const val SpotlightPaddingDp = 6

/**
 * Runs a guided tour over the whole app: darkens the screen except for the step's target (taken
 * from [LocalTutorialTargets]), outlines it in gold, and shows the step's card on the opposite half
 * of the screen. Taps outside the card are blocked while the tour runs.
 *
 * @param tutorial The tour to run.
 * @param onFinish Called when the player finishes or skips it.
 */
@Composable
fun TutorialOverlay(tutorial: Tutorial, onFinish: () -> Unit, modifier: Modifier = Modifier) {
    val targets = LocalTutorialTargets.current
    val gold = ClickerTheme.colors.gold
    var index by rememberSaveable(tutorial.id) { mutableIntStateOf(0) }
    var overlay by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val step = tutorial.steps[index.coerceIn(0, tutorial.steps.lastIndex)]

    // Where the target sits inside the overlay, or null for a centred card.
    val spotlight: Rect? = run {
        val target = step.target?.let { targets?.get(it) } ?: return@run null
        val self = overlay?.takeIf { it.isAttached } ?: return@run null
        self.localBoundingBoxOf(target, clipBounds = false)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { overlay = it }
            // Swallow taps, so the game can't be played underneath the tour.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
    ) {
        Canvas(Modifier.fillMaxSize().graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)) {
            drawRect(Color.Black.copy(alpha = DimAlpha))
            if (spotlight != null) {
                val pad = SpotlightPaddingDp.dp.toPx()
                val topLeft = Offset(spotlight.left - pad, spotlight.top - pad)
                val size = Size(spotlight.width + 2 * pad, spotlight.height + 2 * pad)
                val corner = CornerRadius(12.dp.toPx())
                drawRoundRect(Color.Transparent, topLeft, size, corner, blendMode = BlendMode.Clear)
                drawRoundRect(gold, topLeft, size, corner, style = Stroke(width = 3.dp.toPx()))
            }
        }

        // The card goes on the half of the screen away from the spotlight.
        val overlayHeight = overlay?.size?.height ?: 0
        val cardAlignment = when {
            spotlight == null -> Alignment.Center
            spotlight.center.y < overlayHeight / 2f -> Alignment.BottomCenter
            else -> Alignment.TopCenter
        }
        TutorialCard(
            step = step,
            index = index,
            count = tutorial.steps.size,
            onNext = { if (index < tutorial.steps.lastIndex) index++ else onFinish() },
            onSkip = onFinish,
            modifier = Modifier.align(cardAlignment).padding(horizontal = 16.dp, vertical = 24.dp),
        )
    }
}
