package com.example.idlealchemist.feature.trail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.idlealchemist.model.LevelMap
import com.example.idlealchemist.model.LevelProgress
import com.example.idlealchemist.model.isOpen

/**
 * Fixed Top HUD matching the RPG Panel header in the HTML design.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TopFixedHUDHeader(
    worldName: String,
    subtitle: String,
    essenceCount: Long,
    levels: Map<Int, LevelProgress>,
    isListView: Boolean,
    availableMaps: List<LevelMap>,
    currentMapId: Int,
    onSelectMap: (Int) -> Unit,
    onToggleView: () -> Unit,
    onCurrentNodeClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = ColorIronKeep.copy(alpha = 0.95f),
        border = BorderStroke(2.dp, ColorForgedSteel),
        shadowElevation = 8.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = worldName.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ColorTransmutationGold,
                        letterSpacing = 1.sp,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorDustyAsh,
                    )
                }

                // Essence Counter
                Surface(
                    color = ColorAbyssalSlate,
                    shape = RoundedCornerShape(4.dp),
                    border = BorderStroke(1.dp, ColorForgedSteel),
                    modifier = Modifier.padding(start = 8.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("★", color = ColorTransmutationGold, fontSize = 12.sp)
                        Text(essenceCount.toString(), color = ColorTransmutationGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("ESSENCE", color = ColorDustyAsh, fontSize = 9.sp)
                    }
                }
            }

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!isListView) {
                    OutlinedButton(
                        onClick = onCurrentNodeClick,
                        shape = RoundedCornerShape(4.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
                        border = BorderStroke(1.dp, ColorAetherCyan),
                        modifier = Modifier.padding(end = 6.dp),
                    ) {
                        Text("[ CURRENT NODE ]", fontSize = 10.sp, color = ColorAetherCyan, fontWeight = FontWeight.Bold)
                    }
                }

                OutlinedButton(
                    onClick = onToggleView,
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 3.dp),
                    border = BorderStroke(1.dp, ColorForgedSteel),
                ) {
                    Text(if (isListView) "[ MAP VIEW ]" else "[ LIST VIEW ]", fontSize = 10.sp, color = ColorAgedVellum)
                }
            }

            // World Map Selector if multiple maps exist
            if (availableMaps.size > 1) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("MAP:", fontSize = 10.sp, color = ColorDustyAsh, fontWeight = FontWeight.Bold)
                    availableMaps.forEach { map ->
                        FilterChip(
                            selected = map.id == currentMapId,
                            onClick = { onSelectMap(map.id) },
                            label = {
                                Text(
                                    text = if (map.isOpen(levels)) map.shortName else "${map.shortName} · Locked",
                                    fontSize = 10.sp,
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}

