/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 */
package com.example.idlealchemist.feature.trail

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.example.idlealchemist.model.TrailRegion
import com.example.idlealchemist.model.at
import com.example.idlealchemist.model.RegionTheme

/**
 * The colours one region of the trail is drawn in: its sky, its two tree shades, its floating
 * motes, and whether trees get snow caps.
 */
internal data class RegionPalette(
    val sky: List<Color>,
    val treeDark: Color,
    val treeLight: Color,
    val moteA: Color,
    val moteB: Color,
    val snowCaps: Boolean = false,
)

/** The palette for each region theme. Forest and Frost match the original Pinewoods and Frostpine art. */
internal fun paletteOf(theme: RegionTheme): RegionPalette = when (theme) {
    RegionTheme.Forest -> RegionPalette(
        sky = listOf(Color(0xFF07040E), Color(0xFF0E091B), Color(0xFF130C24), Color(0xFF18102E), Color(0xFF0E091B)),
        treeDark = Color(0xFF090512),
        treeLight = Color(0xFF120B24),
        moteA = Color(0xFF38D6D1),
        moteB = Color(0xFF9F5DE2),
    )
    RegionTheme.Frost -> RegionPalette(
        sky = listOf(Color(0xFF050A14), Color(0xFF0A1424), Color(0xFF102036), Color(0xFF142A44), Color(0xFF0A1424)),
        treeDark = Color(0xFF0B1B2E),
        treeLight = Color(0xFF1A3350),
        moteA = Color(0xFFEAF4FF),
        moteB = Color(0xFF38D6D1),
        snowCaps = true,
    )
    RegionTheme.Ember -> RegionPalette(
        sky = listOf(Color(0xFF0A0302), Color(0xFF1E0806), Color(0xFF2A0C08), Color(0xFF3A1208), Color(0xFF1E0806)),
        treeDark = Color(0xFF1A0604),
        treeLight = Color(0xFF3A1008),
        moteA = Color(0xFFFF7A2E),
        moteB = Color(0xFFEBB434),
    )
    RegionTheme.Sky -> RegionPalette(
        sky = listOf(Color(0xFF0E1630), Color(0xFF1E2E56), Color(0xFF2E4274), Color(0xFF3A5088), Color(0xFF1E2E56)),
        treeDark = Color(0xFF26345F),
        treeLight = Color(0xFF3B4C80),
        moteA = Color(0xFFEAF4FF),
        moteB = Color(0xFF8FD8FF),
    )
    RegionTheme.Astral -> RegionPalette(
        sky = listOf(Color(0xFF020108), Color(0xFF08051A), Color(0xFF0F0A2E), Color(0xFF160F3E), Color(0xFF08051A)),
        treeDark = Color(0xFF0A0720),
        treeLight = Color(0xFF1A1240),
        moteA = Color(0xFFFFFFFF),
        moteB = Color(0xFFC79BFF),
    )
}

/** How far (dp) either side of a region border the two regions' colours blend into each other. */
internal const val RegionBlendDp = 450f

/**
 * Colour stops for one sky gradient down the whole trail: each region's own sky inside it, fading
 * smoothly into the next region's across [RegionBlendDp] either side of the border.
 *
 * @param regions Trail regions, in any order.
 * @param heightDp Total height of the trail canvas, in dp.
 */
internal fun trailSkyStops(regions: List<TrailRegion>, heightDp: Float): Array<Pair<Float, Color>> {
    val stops = mutableListOf<Pair<Float, Color>>()
    for (region in regions.sortedBy { it.topY }) {
        val sky = paletteOf(region.theme).sky
        val top = region.topY + RegionBlendDp
        val bottom = region.bottomY - RegionBlendDp
        sky.forEachIndexed { index, color ->
            val y = top + (bottom - top) * index / (sky.size - 1)
            stops += (y / heightDp).coerceIn(0f, 1f) to color
        }
    }
    return stops.toTypedArray()
}

/**
 * The palette at height [y] (dp): a region's own palette, blended with its neighbour's within
 * [RegionBlendDp] of the border between them, so trees and motes change colour gradually.
 *
 * @param regions Trail regions.
 * @param fallback Palette used where there are no regions (a single map).
 */
internal fun blendedPaletteAt(regions: List<TrailRegion>, y: Float, fallback: RegionPalette): RegionPalette {
    val region = regions.at(y) ?: return fallback
    val own = paletteOf(region.theme)
    // Distance into the region from its nearest border, and the region on the other side of it.
    val fromTop = y - region.topY
    val fromBottom = region.bottomY - y
    val nearTop = fromTop < fromBottom
    val distance = if (nearTop) fromTop else fromBottom
    if (distance >= RegionBlendDp) return own
    val neighbour = regions.at(if (nearTop) region.topY - 1f else region.bottomY + 1f) ?: return own
    // 0.5 at the border itself, rising to 1 (all own colour) at RegionBlendDp inside.
    val weight = 0.5f + 0.5f * distance / RegionBlendDp
    return own.mixedWith(paletteOf(neighbour.theme), 1f - weight)
}

/** This palette moved [amount] (0–1) of the way toward [other]. */
private fun RegionPalette.mixedWith(other: RegionPalette, amount: Float): RegionPalette = RegionPalette(
    sky = sky,
    treeDark = lerp(treeDark, other.treeDark, amount),
    treeLight = lerp(treeLight, other.treeLight, amount),
    moteA = lerp(moteA, other.moteA, amount),
    moteB = lerp(moteB, other.moteB, amount),
    snowCaps = if (amount < 0.5f) snowCaps else other.snowCaps,
)
