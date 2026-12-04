/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.stage

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember

/**
 * How long a stage pop-up's buttons stay locked after it appears. Players are usually tapping
 * the cauldron quickly when a stage ends, and without a pause their next tap could land on a
 * button and leave the stage by accident.
 */
const val StagePopupLockMillis = 1_500

/**
 * Progress of a pop-up's button lock: climbs from 0 to 1 over [lockMillis], starting when the
 * pop-up first appears. Buttons should be enabled only once it reaches 1.
 *
 * @param lockMillis How long the buttons stay locked.
 * @return The fraction of the lock that has passed, for a progress bar.
 */
@Composable
fun rememberButtonLockProgress(lockMillis: Int = StagePopupLockMillis): Float {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = lockMillis, easing = LinearEasing))
    }
    return progress.value
}
