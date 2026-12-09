/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.stage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.idlealchemist.model.UnlockNotice
import com.example.idlealchemist.ui.components.UnlockBanner

/**
 * Slides an "achievement unlocked" banner in from the left over the top of the objective card,
 * then out to the right when the notice expires. It floats over the card, so nothing moves.
 *
 * @param notice The achievement message to show, or null when there is none.
 */
@Composable
fun AchievementToast(notice: UnlockNotice?, modifier: Modifier = Modifier) {
    // Keep the last notice so the banner still has text while it slides out.
    var lastNotice by remember { mutableStateOf(notice) }
    if (notice != null) lastNotice = notice

    AnimatedVisibility(
        visible = notice != null,
        modifier = modifier,
        enter = slideInHorizontally(tween(350)) { fullWidth -> -fullWidth } + fadeIn(tween(350)),
        exit = slideOutHorizontally(tween(350)) { fullWidth -> fullWidth } + fadeOut(tween(350)),
    ) {
        lastNotice?.let { UnlockBanner(it) }
    }
}
