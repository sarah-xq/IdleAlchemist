package com.example.idlealchemist.feature.trail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.idlealchemist.model.StageStatus
import com.example.idlealchemist.model.TrailStage

/**
 * Item layout for Compact List View Mode.
 */
@Composable
internal fun LevelMapNodeItem(
    stage: TrailStage,
    status: StageStatus,
    isLast: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        Column(
            modifier = Modifier
                .width(58.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val (nodeBg, nodeBorder, nodeContentColor) = when {
                status == StageStatus.COMPLETED -> Triple(ColorWornLeather, ColorTransmutationGold, ColorTransmutationGold)
                status == StageStatus.UNLOCKED && stage.isBoss -> Triple(ColorWornLeather, ColorDragonEmber, ColorDragonEmber)
                status == StageStatus.UNLOCKED -> Triple(ColorWornLeather, ColorAetherCyan, ColorAetherCyan)
                else -> Triple(ColorIronKeep, ColorForgedSteel, ColorDustyAsh)
            }

            FilledTonalButton(
                onClick = onClick,
                modifier = Modifier
                    .size(52.dp)
                    .border(2.dp, nodeBorder, CircleShape)
                    .semantics {
                        contentDescription = "Level ${stage.roman}: ${stage.title}, ${statusLabel(status)}"
                    },
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = nodeBg,
                    contentColor = nodeContentColor,
                ),
            ) {
                Text(
                    text = when {
                        status == StageStatus.COMPLETED -> "✓"
                        status == StageStatus.LOCKED -> "🔒"
                        stage.isBoss -> "👑"
                        else -> stage.roman
                    },
                    fontSize = nodeLabelSize(stage.roman, 16f).sp,
                    maxLines = 1,
                    softWrap = false,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (!isLast) {
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .width(3.dp)
                        .weight(1f)
                        .background(
                            if (status == StageStatus.COMPLETED) ColorAetherCyan else ColorForgedSteel,
                        ),
                )
            }
        }

        Card(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp, bottom = 20.dp)
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(
                width = if (isSelected) 2.dp else 1.dp,
                color = when {
                    isSelected -> ColorAetherCyan
                    status == StageStatus.COMPLETED -> ColorTransmutationGold.copy(alpha = 0.6f)
                    stage.isBoss -> ColorDragonEmber.copy(alpha = 0.6f)
                    else -> ColorForgedSteel
                },
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) ColorWornLeather else ColorIronKeep,
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "TRIAL ${stage.roman} · ${stage.element.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorWitchHazel,
                        fontWeight = FontWeight.Bold,
                    )
                    if (stage.isBoss) {
                        Surface(
                            color = ColorDragonEmber.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(1.dp, ColorDragonEmber),
                        ) {
                            Text(
                                text = "BOSS SANCTUM",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ColorDragonEmber,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Text(
                    text = stage.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (status == StageStatus.LOCKED) ColorDustyAsh else ColorAgedVellum,
                )

                Text(
                    text = stage.objective,
                    style = MaterialTheme.typography.bodySmall,
                    color = ColorDustyAsh,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = statusLabel(status),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = when (status) {
                            StageStatus.COMPLETED -> ColorTransmutationGold
                            StageStatus.UNLOCKED -> ColorAetherCyan
                            StageStatus.LOCKED -> ColorDustyAsh
                        },
                    )

                    if (status == StageStatus.COMPLETED) {
                        Text(
                            text = "★★★",
                            color = ColorTransmutationGold,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Status text label for level node item.
 */
internal fun statusLabel(status: StageStatus): String = when (status) {
    StageStatus.COMPLETED -> "Completed · Tap to continue"
    StageStatus.UNLOCKED -> "Unlocked · Tap to play"
    StageStatus.LOCKED -> "Locked · Finish prior trials"
}

