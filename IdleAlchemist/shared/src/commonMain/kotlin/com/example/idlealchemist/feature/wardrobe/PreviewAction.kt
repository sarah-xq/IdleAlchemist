package com.example.idlealchemist.feature.wardrobe

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Small toggle that tries the piece on the wizard without buying or wearing it. */
@Composable
internal fun PreviewAction(
    previewing: Boolean,
    onClick: () -> Unit,
) {
    val accent = if (previewing) WardrobeColors.Lavender else WardrobeColors.Muted

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(5.dp))
            .border(1.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(5.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Text(
            text = if (previewing) "[ EXIT ]" else "[ PREVIEW ]",
            color = accent,
            fontFamily = FontFamily.Monospace,
            fontSize = 8.sp,
            letterSpacing = 0.4.sp,
        )
    }
}
