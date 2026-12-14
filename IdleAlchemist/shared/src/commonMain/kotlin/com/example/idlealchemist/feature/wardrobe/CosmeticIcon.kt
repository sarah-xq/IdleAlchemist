package com.example.idlealchemist.feature.wardrobe

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import com.example.idlealchemist.model.HatStyle
import com.example.idlealchemist.model.RelicShape
import com.example.idlealchemist.model.WardrobeItem
import com.example.idlealchemist.model.WardrobeSlot

/** Blocky pixel-art silhouette for one cosmetic, tinted with its own palette. */
@Composable
internal fun CosmeticIcon(
    item: WardrobeItem,
    locked: Boolean,
    modifier: Modifier = Modifier,
) {
    val primary = if (locked) Color(0xFF4A3D63) else Color(item.palette.primary)
    val trim = if (locked) Color(0xFF6B5C86) else Color(item.palette.trim)
    val accent = if (locked) Color(0xFF6B5C86) else Color(item.palette.accent)

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        when (item.slot) {
            WardrobeSlot.HATS -> {
                if (item.hatStyle == HatStyle.HOOD) {
                    val hood = Path().apply {
                        moveTo(width * 0.5f, height * 0.14f)
                        lineTo(width * 0.78f, height * 0.62f)
                        lineTo(width * 0.68f, height * 0.86f)
                        lineTo(width * 0.32f, height * 0.86f)
                        lineTo(width * 0.22f, height * 0.62f)
                        close()
                    }
                    drawPath(hood, primary)
                    drawCircle(
                        color = accent,
                        radius = width * 0.09f,
                        center = Offset(width * 0.5f, height * 0.6f),
                    )
                } else {
                    val cone = Path().apply {
                        moveTo(width * 0.5f, height * 0.12f)
                        lineTo(width * 0.76f, height * 0.7f)
                        lineTo(width * 0.24f, height * 0.7f)
                        close()
                    }
                    drawPath(cone, primary)
                    drawRect(
                        color = trim,
                        topLeft = Offset(width * 0.27f, height * 0.6f),
                        size = Size(width * 0.46f, height * 0.1f),
                    )
                    drawRect(
                        color = primary,
                        topLeft = Offset(width * 0.12f, height * 0.72f),
                        size = Size(width * 0.76f, height * 0.1f),
                    )
                    drawRect(
                        color = accent,
                        topLeft = Offset(width * 0.46f, height * 0.16f),
                        size = Size(width * 0.08f, height * 0.08f),
                    )
                }
            }

            WardrobeSlot.ROBES -> {
                val robe = Path().apply {
                    moveTo(width * 0.36f, height * 0.14f)
                    lineTo(width * 0.64f, height * 0.14f)
                    lineTo(width * 0.8f, height * 0.88f)
                    lineTo(width * 0.2f, height * 0.88f)
                    close()
                }
                drawPath(robe, primary)
                drawRect(
                    color = trim,
                    topLeft = Offset(width * 0.47f, height * 0.14f),
                    size = Size(width * 0.06f, height * 0.74f),
                )
                drawRect(
                    color = accent,
                    topLeft = Offset(width * 0.3f, height * 0.44f),
                    size = Size(width * 0.4f, height * 0.08f),
                )
            }

            WardrobeSlot.STAFFS -> {
                drawLine(
                    color = primary,
                    start = Offset(width * 0.3f, height * 0.9f),
                    end = Offset(width * 0.62f, height * 0.34f),
                    strokeWidth = width * 0.08f,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = accent,
                    radius = width * 0.15f,
                    center = Offset(width * 0.66f, height * 0.24f),
                )
                drawRect(
                    color = trim,
                    topLeft = Offset(width * 0.58f, height * 0.34f),
                    size = Size(width * 0.11f, height * 0.08f),
                )
            }

            WardrobeSlot.RELICS -> {
                when (item.relicShape) {
                    RelicShape.TOME -> {
                        drawRect(
                            color = primary,
                            topLeft = Offset(width * 0.28f, height * 0.16f),
                            size = Size(width * 0.48f, height * 0.7f),
                        )
                        drawRect(
                            color = trim,
                            topLeft = Offset(width * 0.28f, height * 0.16f),
                            size = Size(width * 0.08f, height * 0.7f),
                        )
                        drawRect(
                            color = accent,
                            topLeft = Offset(width * 0.44f, height * 0.38f),
                            size = Size(width * 0.18f, height * 0.16f),
                        )
                    }

                    RelicShape.PHIAL -> {
                        drawRect(
                            color = trim,
                            topLeft = Offset(width * 0.44f, height * 0.14f),
                            size = Size(width * 0.12f, height * 0.22f),
                        )
                        drawCircle(
                            color = accent,
                            radius = width * 0.24f,
                            center = Offset(width * 0.5f, height * 0.6f),
                        )
                    }

                    RelicShape.LANTERN -> {
                        drawRect(
                            color = trim,
                            topLeft = Offset(width * 0.3f, height * 0.2f),
                            size = Size(width * 0.4f, height * 0.6f),
                        )
                        drawRect(
                            color = accent,
                            topLeft = Offset(width * 0.4f, height * 0.34f),
                            size = Size(width * 0.2f, height * 0.32f),
                        )
                    }

                    RelicShape.ORB -> {
                        drawCircle(
                            color = primary,
                            radius = width * 0.28f,
                            center = Offset(width * 0.5f, height * 0.42f),
                        )
                        drawRect(
                            color = trim,
                            topLeft = Offset(width * 0.34f, height * 0.7f),
                            size = Size(width * 0.32f, height * 0.12f),
                        )
                    }
                }
            }
        }
    }
}
