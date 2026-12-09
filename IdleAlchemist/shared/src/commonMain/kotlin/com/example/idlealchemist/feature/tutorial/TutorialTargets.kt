/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.tutorial

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.runtime.DisposableEffect
import com.example.idlealchemist.model.TutorialTarget

/**
 * Where each tutorial target currently is on screen, so the tour's spotlight can find it.
 * Screens register their parts with [tutorialTarget]; the overlay reads them.
 */
class TutorialTargets {
    private val positions = mutableStateMapOf<TutorialTarget, LayoutCoordinates>()

    /** The layout of [target], or null when it isn't on screen. */
    operator fun get(target: TutorialTarget): LayoutCoordinates? = positions[target]?.takeIf { it.isAttached }

    internal fun place(target: TutorialTarget, coordinates: LayoutCoordinates) {
        positions[target] = coordinates
    }

    internal fun remove(target: TutorialTarget) {
        positions.remove(target)
    }
}

/** The app's tutorial targets; null where no tour can run (it then registers nothing). */
val LocalTutorialTargets = compositionLocalOf<TutorialTargets?> { null }

/** Marks this element as [target], so a guided tour can spotlight it. */
fun Modifier.tutorialTarget(target: TutorialTarget): Modifier = composed {
    val targets = LocalTutorialTargets.current ?: return@composed this
    DisposableEffect(targets, target) {
        onDispose { targets.remove(target) }
    }
    onGloballyPositioned { coordinates -> targets.place(target, coordinates) }
}
