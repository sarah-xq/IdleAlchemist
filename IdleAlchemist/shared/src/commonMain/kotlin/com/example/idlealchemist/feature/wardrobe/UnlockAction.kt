package com.example.idlealchemist.feature.wardrobe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Unlock button with the Essence price; greyed out when the alchemist cannot afford it. */
@Composable
internal fun UnlockAction(
    cost: Int,
    affordable: Boolean,
    onClick: () -> Unit,
) {
    val accent = if (affordable) WardrobeColors.Gold else WardrobeColors.Muted

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF160F24))
            .border(1.dp, if (affordable) WardrobeColors.Gold.copy(alpha = 0.7f) else WardrobeColors.Border, RoundedCornerShape(6.dp))
            .clickable(enabled = affordable, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "UNLOCK",
            color = WardrobeColors.Muted,
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp,
            letterSpacing = 0.9.sp,
        )
        Text(
            text = "★ $cost",
            color = accent,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
        )
    }
}
