/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.trail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.TrailRegion

/** How long a region's title stays up after the player scrolls into it. */
internal const val RegionBannerMillis = 2_200L

/**
 * A region's name that fades in briefly when the player scrolls into it, like entering a new area
 * in an adventure game.
 *
 * @param region The region just entered, or null to hide the banner.
 */
@Composable
internal fun RegionTitleBanner(region: TrailRegion?, modifier: Modifier = Modifier) {
    // Keep the last region so the banner still has text while it fades out.
    var shown by remember { mutableStateOf(region) }
    if (region != null) shown = region

    AnimatedVisibility(
        visible = region != null,
        modifier = modifier,
        enter = fadeIn(tween(400)) + scaleIn(tween(400), initialScale = 0.9f),
        exit = fadeOut(tween(600)),
    ) {
        val current = shown ?: return@AnimatedVisibility
        Surface(
            color = Color(0xF0120B24),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(2.dp, Color(0xFFEBB434)),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "ENTERING · STAGES ${current.firstStage}–${current.lastStage}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF38D6D1),
                )
                Text(
                    text = current.name.substringAfter(": "),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFEBB434),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
