package com.example.idlealchemist.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.example.idlealchemist.theme.ClickerTheme
import com.example.idlealchemist.ui.components.FloatingPop
import com.example.idlealchemist.ui.components.Pop
import org.jetbrains.compose.resources.painterResource
import idlealchemist.shared.generated.resources.Res
import idlealchemist.shared.generated.resources.cauldron

/**
 * The big tappable image in the middle of the page. Shrinks while pressed and spawns floating
 * "+N" numbers on every tap.
 *
 * @param clickPower Points gained per click (shown in the floating numbers).
 * @param onClick Called on every tap.
 * @param image What to tap. Defaults to the cauldron; later this can be the user's own image.
 */
@Composable
fun ClickArea(
    modifier: Modifier = Modifier,
    clickPower: Int,
    onClick: () -> Unit,
    image: Painter = painterResource(Res.drawable.cauldron)
) {
    val pops = remember { mutableStateListOf<Pop>() }
    var nextPopId by remember { mutableStateOf(0L) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f)

    BoxWithConstraints(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        // The cauldron follows the width it gets: smaller on narrow phones, larger on a browser.
        val cauldronSize = (maxWidth * CauldronWidthShare)
            .coerceIn(MinCauldronSize, MaxCauldronSize)

        // The caption sits under the cauldron. Its height is fixed for a given width, so banners
        // and potions float over the top edge without ever resizing the cauldron.
        val c = ClickerTheme.colors
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(cauldronSize + CaptionSpace)
                // A soft glow under the cauldron, so the space around it reads as lit air and not
                // as an empty gap on a wide screen.
                .drawBehind {
                    val radius = size.minDimension * GlowRadiusShare
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(c.gold.copy(alpha = GlowAlpha), Color.Transparent),
                            center = center,
                            radius = radius,
                        ),
                        radius = radius,
                        center = center,
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(
                    painter = image,
                    contentDescription = "Tap to brew",
                    modifier = Modifier
                        .requiredSize(cauldronSize)
                        .scale(scale)
                        .clickable(interactionSource = interaction, indication = null) {
                            onClick()
                            pops.add(Pop(nextPopId++, clickPower, (-40..40).random()))
                        }
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Click to Brew!",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.vellum,
                    modifier = Modifier
                        .background(c.panel.copy(alpha = 0.85f), RoundedCornerShape(50))
                        .border(2.dp, c.panelEdge, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 2.dp),
                )
            }

            for (pop in pops.toList()) {
                key(pop.id) { FloatingPop(pop) { pops.remove(pop) } }
            }
        }
    }
}

/** Share of the available width the cauldron takes. */
private const val CauldronWidthShare = 0.62f

/** Limits for the cauldron size, so it stays tappable on phones and tidy on big screens. */
private val MinCauldronSize = 150.dp
private val MaxCauldronSize = 300.dp

/** Room under the cauldron for the "Click to Brew!" caption. */
private val CaptionSpace = 44.dp

/** Glow radius, as a share of the shorter side of the cauldron area. */
private const val GlowRadiusShare = 0.78f

/** How strong the glow under the cauldron is. */
private const val GlowAlpha = 0.18f
