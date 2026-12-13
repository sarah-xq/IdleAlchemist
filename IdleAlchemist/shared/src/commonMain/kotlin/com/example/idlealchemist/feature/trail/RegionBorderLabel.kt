/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.trail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.TrailRegion

/**
 * The name of a region written across the trail where it begins, so players see where one region
 * ends and the next starts as they scroll.
 *
 * @param region The region that begins here.
 */
@Composable
internal fun RegionBorderLabel(region: TrailRegion, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            // The region's bottom edge is the border with the region below it.
            .offset(y = (region.bottomY - 14f).dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "▲ ${region.name.substringAfter(": ").uppercase()} ▲",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFEBB434).copy(alpha = 0.75f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
    }
}
