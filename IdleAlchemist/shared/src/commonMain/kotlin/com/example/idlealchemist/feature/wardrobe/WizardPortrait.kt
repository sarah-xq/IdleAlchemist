package com.example.idlealchemist.feature.wardrobe

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.model.WardrobeItem
import com.example.idlealchemist.model.WardrobeSlot

/**
 * A still picture of the alchemist wearing [equipped], for the trail's profile card.
 *
 * It reuses the wardrobe's software renderer at a fixed three-quarter turn: no spin, no idle bob
 * and no floating motes, so it costs one draw and only changes when the outfit does.
 *
 * @param equipped Worn cosmetic per slot; missing slots fall back to the starter outfit.
 * @param modifier Size and layout applied to the portrait.
 */
@Composable
internal fun WizardPortrait(
    equipped: Map<WardrobeSlot, WardrobeItem?>,
    modifier: Modifier = Modifier,
) {
    val wizard = remember(equipped) { buildWizard(equipped) }
    val transform = remember { portraitTransform() }
    val shape = RoundedCornerShape(12.dp)

    Canvas(
        modifier = modifier
            .clip(shape)
            .background(WardrobeColors.Card)
            .border(1.dp, WardrobeColors.Cyan.copy(alpha = 0.45f), shape)
            .semantics { contentDescription = "Wizard wearing the current outfit" },
    ) {
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0x668B5CF6),
                    Color(0x33120B1E),
                    Color(0xFF120B1E),
                ),
                center = Offset(size.width / 2f, size.height * 0.45f),
                radius = size.width,
            ),
        )

        drawWizardPortrait(wizard, transform)
    }
}
