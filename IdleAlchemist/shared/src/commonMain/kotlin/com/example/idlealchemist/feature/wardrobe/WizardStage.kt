package com.example.idlealchemist.feature.wardrobe

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.idlealchemist.model.WardrobeItem
import com.example.idlealchemist.model.WardrobeSlot
import kotlin.math.sin

/**
 * Shrinks the wizard a little so the tallest mitre and its floating shard stay in frame.
 */
internal const val WizardScale = 0.82f

/**
 * The 3D character stage: the alchemist's low-poly wizard on a rune pedestal, with a slot pill
 * on each flank, an auto-spin toggle, and a footer with the Essence total and the drag hint.
 *
 * @param equipped Worn cosmetic per slot; drives the model.
 * @param essence Essence the alchemist can spend, shown in the footer.
 * @param ownedCount Pieces owned, for the footer's collection count.
 * @param totalCount Catalogue size, for the footer's collection count.
 * @param loadoutTitle Flavour title for the current outfit.
 * @param autoSpin Whether the wizard turns by itself.
 * @param onToggleAutoSpin Called when the stage's spin toggle is pressed.
 * @param onSlotClick Called with a slot when its equipment pill is pressed.
 * @param height Height of the stage card.
 * @param modifier Configuration applied to the stage.
 */
@Composable
internal fun WizardStage(
    equipped: Map<WardrobeSlot, WardrobeItem?>,
    essence: Long,
    ownedCount: Int,
    totalCount: Int,
    loadoutTitle: String,
    autoSpin: Boolean,
    onToggleAutoSpin: () -> Unit,
    onSlotClick: (WardrobeSlot) -> Unit,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val pedestal = remember { buildPedestal() }
    val wizard = remember(equipped) { buildWizard(equipped) }

    var spin by remember { mutableFloatStateOf(0.35f) }
    var dragging by remember { mutableStateOf(false) }
    var time by remember { mutableFloatStateOf(0f) }
    val spinning = rememberUpdatedState(autoSpin)

    LaunchedEffect(Unit) {
        var lastFrame = 0L
        while (true) {
            withFrameNanos { frame ->
                if (lastFrame != 0L) {
                    val delta = ((frame - lastFrame) / 1_000_000_000f).coerceAtMost(0.05f)
                    time += delta
                    if (spinning.value && !dragging) spin += 0.6f * delta
                }
                lastFrame = frame
            }
        }
    }

    val shape = RoundedCornerShape(10.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(WardrobeColors.Card)
            .border(1.dp, WardrobeColors.Border, shape),
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragging = true },
                        onDragEnd = { dragging = false },
                        onDragCancel = { dragging = false },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            spin += dragAmount * 0.014f
                        },
                    )
                },
        ) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0x338B5CF6),
                        Color(0x0D2CE6D6),
                        Color(0xCC120B1E),
                    ),
                    center = Offset(size.width / 2f, size.height * 0.5f),
                    radius = size.width * 0.85f,
                ),
            )

            drawWizardScene(
                pedestal = pedestal,
                wizard = wizard,
                wizardXf = Xf.Id
                    .rotY(spin)
                    .scale(WizardScale)
                    .translate(0f, 0.28f + sin(time * 2.4f) * 0.025f, 0f),
                time = time,
            )
        }

        // Stage title, top left.
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = "ARCANE ATTIRE · LOADOUT",
                color = WardrobeColors.Cyan,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                letterSpacing = 1.3.sp,
            )
            Text(
                text = loadoutTitle,
                color = WardrobeColors.Text,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
            )
        }

        // Auto-spin toggle, top right.
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 10.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xD9120B1E))
                .border(1.dp, WardrobeColors.Cyan.copy(alpha = 0.4f), RoundedCornerShape(5.dp))
                .clickable(onClick = onToggleAutoSpin)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        ) {
            Text(
                text = if (autoSpin) "[ AUTO-SPIN: ON ]" else "[ AUTO-SPIN: OFF ]",
                color = WardrobeColors.Cyan,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                letterSpacing = 0.6.sp,
            )
        }

        // Equipment pills on the flanks.
        SlotPill(
            slot = WardrobeSlot.HATS,
            item = equipped[WardrobeSlot.HATS],
            dotColor = Color(0xFF8B5CF6),
            textAlignEnd = false,
            onClick = onSlotClick,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 8.dp, top = 62.dp),
        )
        SlotPill(
            slot = WardrobeSlot.STAFFS,
            item = equipped[WardrobeSlot.STAFFS],
            dotColor = WardrobeColors.Gold,
            textAlignEnd = false,
            onClick = onSlotClick,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 8.dp, bottom = 44.dp),
        )
        SlotPill(
            slot = WardrobeSlot.ROBES,
            item = equipped[WardrobeSlot.ROBES],
            dotColor = WardrobeColors.Cyan,
            textAlignEnd = true,
            onClick = onSlotClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 8.dp, top = 62.dp),
        )
        SlotPill(
            slot = WardrobeSlot.RELICS,
            item = equipped[WardrobeSlot.RELICS],
            dotColor = Color(0xFFA78BFA),
            textAlignEnd = true,
            onClick = onSlotClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 8.dp, bottom = 44.dp),
        )

        // Footer: Essence and the collection count, then the drag hint.
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xE6140D22))
                .border(1.dp, WardrobeColors.Border.copy(alpha = 0.7f))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "★ $essence",
                    color = WardrobeColors.Gold,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                )
                Text(
                    text = "· $ownedCount / $totalCount",
                    color = WardrobeColors.Muted,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                )
            }

            Text(
                text = "[ DRAG TO ROTATE ]",
                color = WardrobeColors.Muted,
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                letterSpacing = 0.6.sp,
            )
        }
    }
}

/** One equipment slot badge overlapping the stage, jumping the wardrobe to that category. */
@Composable
private fun SlotPill(
    slot: WardrobeSlot,
    item: WardrobeItem?,
    dotColor: Color,
    textAlignEnd: Boolean,
    onClick: (WardrobeSlot) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(7.dp)

    Row(
        modifier = modifier
            .clip(shape)
            .background(Color(0xD1120B1E))
            .border(1.dp, WardrobeColors.Border, shape)
            .clickable { onClick(slot) }
            .padding(horizontal = 7.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (!textAlignEnd) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(dotColor),
            )
        }

        Column(horizontalAlignment = if (textAlignEnd) Alignment.End else Alignment.Start) {
            Text(
                text = slot.slotLabel,
                color = WardrobeColors.Muted,
                fontFamily = FontFamily.Monospace,
                fontSize = 8.sp,
                letterSpacing = 0.8.sp,
            )
            Text(
                text = item?.shortLabel ?: "None",
                color = WardrobeColors.Text,
                fontFamily = FontFamily.Serif,
                fontSize = 10.sp,
                maxLines = 1,
            )
        }

        if (textAlignEnd) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(dotColor),
            )
        }
    }
}
