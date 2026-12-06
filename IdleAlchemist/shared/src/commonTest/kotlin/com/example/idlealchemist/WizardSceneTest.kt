package com.example.idlealchemist

import com.example.idlealchemist.feature.wardrobe.Projected
import com.example.idlealchemist.feature.wardrobe.WizardScale
import com.example.idlealchemist.feature.wardrobe.Xf
import com.example.idlealchemist.feature.wardrobe.buildPedestal
import com.example.idlealchemist.feature.wardrobe.PortraitFrameCorners
import com.example.idlealchemist.feature.wardrobe.buildWizard
import com.example.idlealchemist.feature.wardrobe.portraitTransform
import com.example.idlealchemist.feature.wardrobe.projectFacets
import com.example.idlealchemist.model.WardrobeItem
import com.example.idlealchemist.model.WardrobeItems
import com.example.idlealchemist.model.WardrobeSlot
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Guards the wardrobe stage's 3D maths: a reversed winding or a camera scaled wrong would leave
 * the stage empty or clip the wizard, which the rest of the tests would not notice.
 */
class WizardSceneTest {

    private val stageWidth = 360f
    private val stageHeight = 244f

    /** The same transform the stage applies each frame, without the idle bob. */
    private fun stageTransform() = Xf.Id
        .rotY(0.35f)
        .scale(WizardScale)
        .translate(0f, 0.28f, 0f)

    /** The free starter piece in every slot, so one item at a time can be swapped in. */
    private val starters: Map<WardrobeSlot, WardrobeItem> = WardrobeSlot.entries.associateWith { slot ->
        WardrobeItems.inSlot(slot).first { item -> item.cost == 0 }
    }

    private fun project(outfit: Map<WardrobeSlot, WardrobeItem>): List<Projected> {
        val projected = ArrayList<Projected>()
        projectFacets(buildWizard(outfit), stageTransform(), stageWidth, stageHeight, projected)
        return projected
    }

    @Test
    fun cameraShowsEveryCosmetic() {
        for (item in WardrobeItems.all) {
            val projected = project(starters + (item.slot to item))

            assertTrue(
                projected.size > 60,
                "${item.id} leaves the stage nearly empty (${projected.size} triangles)",
            )

            val points = projected.flatMap { triangle -> triangle.points }
            val top = points.minOf { point -> point.y }
            val bottom = points.maxOf { point -> point.y }
            val left = points.minOf { point -> point.x }
            val right = points.maxOf { point -> point.x }

            assertTrue(top > 0f, "${item.id} is cut off at the top (y=$top)")
            assertTrue(bottom < stageHeight, "${item.id} falls off the bottom (y=$bottom)")
            assertTrue(
                left > 0f && right < stageWidth,
                "${item.id} falls off the side (x=$left..$right)",
            )
        }
    }

    @Test
    fun portraitFrameHoldsEveryCosmetic() {
        // The still portrait fits its canvas to this frame, so a cosmetic outside it would be
        // cropped in the trail's profile card.
        val transform = portraitTransform()
        val corners = PortraitFrameCorners.map { corner -> transform.apply(corner) }
        val minX = corners.minOf { corner -> corner.x }
        val maxX = corners.maxOf { corner -> corner.x }
        val minY = corners.minOf { corner -> corner.y }
        val maxY = corners.maxOf { corner -> corner.y }
        val minZ = corners.minOf { corner -> corner.z }
        val maxZ = corners.maxOf { corner -> corner.z }

        for (item in WardrobeItems.all) {
            for (facet in buildWizard(starters + (item.slot to item))) {
                for (point in listOf(facet.a, facet.b, facet.c)) {
                    val moved = transform.apply(point)
                    assertTrue(
                        moved.x in minX..maxX &&
                            moved.y in minY..maxY &&
                            moved.z in minZ..maxZ,
                        "${item.id} pokes outside the portrait frame at $moved",
                    )
                }
            }
        }
    }

    @Test
    fun pedestalSitsUnderTheWizard() {
        val pedestal = ArrayList<Projected>()
        projectFacets(buildPedestal(), Xf.Id, stageWidth, stageHeight, pedestal)

        assertTrue(pedestal.isNotEmpty(), "the pedestal must be visible")
        assertTrue(
            pedestal.flatMap { triangle -> triangle.points }.maxOf { point -> point.y } <= stageHeight,
            "the pedestal must stay on stage",
        )
    }
}
