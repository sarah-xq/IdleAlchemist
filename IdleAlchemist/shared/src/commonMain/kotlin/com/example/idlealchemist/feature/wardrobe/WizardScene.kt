package com.example.idlealchemist.feature.wardrobe

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.idlealchemist.model.HatStyle
import com.example.idlealchemist.model.RelicShape
import com.example.idlealchemist.model.StaffHead
import com.example.idlealchemist.model.WardrobeItem
import com.example.idlealchemist.model.WardrobeSlot
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/*
 * A tiny flat-shaded 3D renderer for the wardrobe stage.
 *
 * Compose Multiplatform has no Three.js-style scene library, so the wizard is built from
 * triangles in shared code and drawn with Canvas: vertices are rotated, projected through a
 * perspective camera, back faces are culled, and the remaining triangles are painted far to
 * near. That runs unchanged on Android, desktop and web.
 */

/** A point in the stage's 3D space; +y is up and the model faces +z. */
internal data class Vec3(
    val x: Float,
    val y: Float,
    val z: Float,
) {
    operator fun plus(other: Vec3): Vec3 = Vec3(x + other.x, y + other.y, z + other.z)

    operator fun minus(other: Vec3): Vec3 = Vec3(x - other.x, y - other.y, z - other.z)

    operator fun times(scale: Float): Vec3 = Vec3(x * scale, y * scale, z * scale)

    fun dot(other: Vec3): Float = x * other.x + y * other.y + z * other.z

    fun cross(other: Vec3): Vec3 = Vec3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x,
    )

    fun normalized(): Vec3 {
        val length = sqrt(dot(this))
        return if (length < 1e-5f) this else this * (1f / length)
    }

    companion object {
        val Zero = Vec3(0f, 0f, 0f)
    }
}

/** One flat-shaded triangle. [glow] pieces (gems, rune rings) are drawn full-bright and double-sided. */
internal class Facet(
    val a: Vec3,
    val b: Vec3,
    val c: Vec3,
    val color: Long,
    val glow: Boolean = false,
)

/** A transform applied to every vertex of a part, composed left to right as the model is built. */
internal class Xf(private val f: (Vec3) -> Vec3) {
    fun apply(point: Vec3): Vec3 = f(point)

    /** Adds an operation that runs after the current transform. */
    fun then(next: (Vec3) -> Vec3): Xf = Xf { point -> next(f(point)) }

    /** Nests this transform inside [outer], e.g. a staff inside the arm holding it. */
    fun inside(outer: Xf): Xf = Xf { point -> outer.apply(f(point)) }

    fun translate(dx: Float, dy: Float, dz: Float): Xf =
        then { point -> Vec3(point.x + dx, point.y + dy, point.z + dz) }

    fun rotX(angle: Float): Xf = then { point -> rotateX(point, angle) }

    fun rotY(angle: Float): Xf = then { point -> rotateY(point, angle) }

    fun rotZ(angle: Float): Xf = then { point -> rotateZ(point, angle) }

    /** Uniform scale, used to fit the tallest hats inside the stage. */
    fun scale(factor: Float): Xf = then { point -> point * factor }

    companion object {
        val Id = Xf { point -> point }
    }
}

private fun rotateX(point: Vec3, angle: Float): Vec3 {
    val cos = cos(angle)
    val sin = sin(angle)
    return Vec3(point.x, point.y * cos - point.z * sin, point.y * sin + point.z * cos)
}

private fun rotateY(point: Vec3, angle: Float): Vec3 {
    val cos = cos(angle)
    val sin = sin(angle)
    return Vec3(point.x * cos + point.z * sin, point.y, -point.x * sin + point.z * cos)
}

private fun rotateZ(point: Vec3, angle: Float): Vec3 {
    val cos = cos(angle)
    val sin = sin(angle)
    return Vec3(point.x * cos - point.y * sin, point.x * sin + point.y * cos, point.z)
}

// Palette shared by every wizard, matching the wardrobe mockup.
private const val Skin = 0xFFE8B892
private const val Beard = 0xFFE6E1D6
private const val Boots = 0xFF2A1A12
private const val Eyes = 0xFF120B1E
private const val PedestalBase = 0xFF23173B
private const val PedestalTop = 0xFF2E1F4D
private const val RuneRing = 0xFF2CE6D6

// Camera and lighting copied from the mockup's stage.
private val Eye = Vec3(0f, 1.55f, 5.1f)
private val LookAt = Vec3(0f, 1.15f, 0f)
private val Forward = (LookAt - Eye).normalized()
private val Right = Forward.cross(Vec3(0f, 1f, 0f)).normalized()
private val Up = Right.cross(Forward)
private val Light = Vec3(-0.45f, 0.8f, 0.55f).normalized()
private val TanHalfVerticalFov = tan(18.0 * PI / 180.0).toFloat()

/** Height of the pedestal's top, where the wizard stands. */
private const val PedestalTopY = 0.28f

/**
 * Builds the static rune-stone pedestal: two stepped hexagonal tiers and a glowing cyan ring.
 */
internal fun buildPedestal(): List<Facet> = buildList<Facet> {
    cylinder(y0 = -0.10f, y1 = 0.16f, r0 = 1.20f, r1 = 1.05f, sides = 6, color = PedestalBase)
    cylinder(y0 = 0.16f, y1 = PedestalTopY, r0 = 0.96f, r1 = 0.88f, sides = 6, color = PedestalTop)
    ring(y = PedestalTopY + 0.004f, inner = 0.62f, outer = 0.72f, sides = 6, color = RuneRing)
}

/**
 * Builds the wizard out of the equipped cosmetics. Every part is expressed in the wizard's own
 * space (feet at y = 0, facing +z); the stage rotates and bobs the whole model each frame.
 *
 * @param equipped Worn item per slot; missing slots fall back to the starter outfit colours.
 */
internal fun buildWizard(equipped: Map<WardrobeSlot, WardrobeItem?>): List<Facet> = buildList<Facet> {
    val robe = equipped[WardrobeSlot.ROBES]
    val hat = equipped[WardrobeSlot.HATS]
    val staff = equipped[WardrobeSlot.STAFFS]
    val relic = equipped[WardrobeSlot.RELICS]

    val robePrimary = robe?.palette?.primary ?: 0xFF3B2366
    val robeTrim = robe?.palette?.trim ?: 0xFF9A8FB3
    val robeSash = robe?.palette?.accent ?: 0xFFF5A623

    // Chunky boots.
    box(Vec3(-0.20f, 0.08f, 0.05f), Vec3(0.22f, 0.16f, 0.34f), Boots)
    box(Vec3(0.20f, 0.08f, 0.05f), Vec3(0.22f, 0.16f, 0.34f), Boots)

    // Faceted robe skirt, its front trim and the upper tunic.
    cylinder(y0 = 0.12f, y1 = 1.00f, r0 = 0.52f, r1 = 0.34f, sides = 6, color = robePrimary, capTop = false, capBottom = false)
    box(Vec3(0f, 0.56f, 0.40f), Vec3(0.14f, 0.84f, 0.06f), robeTrim)
    cylinder(y0 = 0.97f, y1 = 1.59f, r0 = 0.36f, r1 = 0.28f, sides = 6, color = robePrimary, capTop = false, capBottom = false)

    // Brass sash at the waist.
    cylinder(y0 = 0.935f, y1 = 1.045f, r0 = 0.365f, r1 = 0.365f, sides = 6, color = robeSash)

    // Blocky head, eyes and the triangular beard.
    cylinder(y0 = 1.57f, y1 = 1.95f, r0 = 0.21f, r1 = 0.23f, sides = 6, color = Skin, capBottom = false)
    box(Vec3(-0.08f, 1.80f, 0.20f), Vec3(0.05f, 0.05f, 0.04f), Eyes)
    box(Vec3(0.08f, 1.80f, 0.20f), Vec3(0.05f, 0.05f, 0.04f), Eyes)
    cone(
        y0 = 0f,
        y1 = 0.52f,
        r = 0.21f,
        sides = 4,
        color = Beard,
        xf = Xf.Id.rotY(PI.toFloat() / 4f).rotX(PI.toFloat()).translate(0f, 1.72f, 0.17f),
        capBottom = false,
    )

    // Arms: the right hand holds the staff, the left the relic.
    val rightArm = Xf.Id.rotX(-0.35f).rotZ(0.18f).translate(-0.42f, 1.46f, 0.04f)
    val leftArm = Xf.Id.rotX(-0.55f).rotZ(-0.22f).translate(0.42f, 1.46f, 0.04f)

    for (arm in listOf(rightArm, leftArm)) {
        cylinder(y0 = -0.48f, y1 = 0.04f, r0 = 0.16f, r1 = 0.11f, sides = 5, color = robePrimary, xf = arm, capBottom = false)
        box(Vec3(0f, -0.50f, 0f), Vec3(0.13f, 0.13f, 0.13f), Skin, arm)
    }

    // Hat: brim and band are shared, the crown depends on the style.
    val hatXf = Xf.Id.translate(0f, 1.94f, 0f)
    // Every hat but the Crown of Fortune sits on a wide brim and band.
    if (hat?.hatStyle != HatStyle.FORTUNE_CROWN) {
        cylinder(y0 = -0.03f, y1 = 0.03f, r0 = 0.56f, r1 = 0.54f, sides = 7, color = hatPrimary(hat), xf = hatXf)
        cylinder(y0 = 0.02f, y1 = 0.12f, r0 = 0.30f, r1 = 0.28f, sides = 7, color = hatTrim(hat), xf = hatXf, capTop = false, capBottom = false)
    }

    when (hat?.hatStyle ?: HatStyle.CLASSIC) {
        HatStyle.FORTUNE_CROWN -> fortuneCrown(hat, hatXf)

        HatStyle.CLASSIC -> cone(
            y0 = 0.08f,
            y1 = 0.76f,
            r = 0.27f,
            sides = 6,
            color = hatPrimary(hat),
            xf = hatXf,
            capBottom = false,
        )

        HatStyle.TALL_CROOKED -> {
            cylinder(y0 = 0.07f, y1 = 0.52f, r0 = 0.28f, r1 = 0.15f, sides = 6, color = hatPrimary(hat), xf = hatXf, capBottom = false)
            cone(
                y0 = -0.21f,
                y1 = 0.21f,
                r = 0.15f,
                sides = 5,
                color = hatPrimary(hat),
                xf = Xf.Id.rotX(-0.45f).rotZ(-0.25f).translate(0.06f, 0.64f, -0.10f).inside(hatXf),
                capBottom = false,
            )
            octahedron(Vec3(0f, 0.25f, 0.23f), 0.07f, hatAccent(hat), hatXf, glow = true)
        }

        HatStyle.CROWN_MITRE -> {
            cone(y0 = 0.08f, y1 = 0.80f, r = 0.29f, sides = 4, color = hatPrimary(hat), xf = hatXf)
            octahedron(Vec3(0f, 0.88f, 0f), 0.09f, hatAccent(hat), hatXf, glow = true)
        }

        HatStyle.HOOD -> {
            // A soft cowl folded back from the face, clasped at the throat.
            cylinder(y0 = -0.02f, y1 = 0.34f, r0 = 0.33f, r1 = 0.27f, sides = 7, color = hatPrimary(hat), xf = hatXf, capBottom = false)
            cone(
                y0 = 0f,
                y1 = 0.42f,
                r = 0.27f,
                sides = 7,
                color = hatPrimary(hat),
                xf = Xf.Id.rotX(0.22f).rotZ(-0.08f).translate(0f, 0.30f, -0.02f).inside(hatXf),
                capBottom = false,
            )
            octahedron(Vec3(0f, 0.12f, 0.30f), 0.05f, hatTrim(hat), hatXf, glow = true)
        }
    }

    // Staff, carried in the right hand.
    val staffXf = Xf.Id.rotX(0.35f).translate(0f, -0.50f, 0.08f).inside(rightArm)
    val staffWood = staff?.palette?.primary ?: 0xFF6B4423
    val staffTrim = staff?.palette?.trim ?: 0xFFF5A623
    val staffGem = staff?.palette?.accent ?: 0xFF2CE6D6

    cylinder(y0 = -0.63f, y1 = 1.03f, r0 = 0.045f, r1 = 0.04f, sides = 5, color = staffWood, xf = staffXf)

    when (staff?.staffHead ?: StaffHead.ORB) {
        StaffHead.ORB -> {
            cylinder(y0 = 1.01f, y1 = 1.15f, r0 = 0.05f, r1 = 0.09f, sides = 5, color = staffTrim, xf = staffXf)
            octahedron(Vec3(0f, 1.22f, 0f), 0.13f, staffGem, staffXf, glow = true)
        }

        StaffHead.CRESCENT -> {
            // An octagonal ring of small bars: a low-poly crescent holder for the crystal.
            for (index in 0 until 8) {
                val angle = (2.0 * PI * index / 8).toFloat()
                box(
                    center = Vec3(0f, 0f, 0f),
                    size = Vec3(0.08f, 0.04f, 0.04f),
                    color = staffTrim,
                    xf = Xf.Id
                        .rotZ(angle + PI.toFloat() / 2f)
                        .translate(cos(angle) * 0.15f, 1.20f + sin(angle) * 0.15f, 0f)
                        .inside(staffXf),
                )
            }
            octahedron(Vec3(0f, 1.20f, 0f), 0.10f, staffGem, staffXf, glow = true)
        }

        StaffHead.CRYSTAL -> {
            cylinder(y0 = 1.00f, y1 = 1.12f, r0 = 0.06f, r1 = 0.10f, sides = 5, color = staffTrim, xf = staffXf)
            octahedron(Vec3(0f, 1.26f, 0f), 0.11f, staffGem, staffXf, glow = true)
            octahedron(Vec3(0.09f, 1.13f, 0.02f), 0.06f, staffGem, staffXf, glow = true)
            octahedron(Vec3(-0.08f, 1.15f, -0.03f), 0.05f, staffGem, staffXf, glow = true)
        }
    }

    // Off-hand relic.
    val relicXf = Xf.Id.translate(0f, -0.52f, 0.16f).inside(leftArm)
    val relicBody = relic?.palette?.primary ?: 0xFF2CE6D6
    val relicTrim = relic?.palette?.trim ?: 0xFFF5A623

    when (relic?.relicShape ?: RelicShape.ORB) {
        RelicShape.ORB -> {
            octahedron(Vec3(0f, 0f, 0f), 0.15f, relicBody, relicXf, glow = true)
            cylinder(y0 = -0.20f, y1 = -0.10f, r0 = 0.06f, r1 = 0.12f, sides = 6, color = relicTrim, xf = relicXf)
        }

        RelicShape.TOME -> {
            val tilt = Xf.Id.rotX(0.4f).rotY(-0.3f).rotZ(0.2f).inside(relicXf)
            box(Vec3.Zero, Vec3(0.24f, 0.30f, 0.08f), relicBody, tilt)
            box(Vec3.Zero, Vec3(0.26f, 0.06f, 0.09f), relicTrim, tilt)
        }

        RelicShape.PHIAL -> {
            cylinder(y0 = 0.02f, y1 = 0.16f, r0 = 0.06f, r1 = 0.05f, sides = 6, color = relicTrim, xf = relicXf)
            box(Vec3(0f, 0.19f, 0f), Vec3(0.10f, 0.04f, 0.10f), relicTrim, relicXf)
            octahedron(Vec3(0f, -0.04f, 0f), 0.14f, relicBody, relicXf, glow = true)
        }

        RelicShape.LANTERN -> {
            box(Vec3(0f, -0.02f, 0f), Vec3(0.20f, 0.03f, 0.20f), relicTrim, relicXf)
            box(Vec3(0f, 0.24f, 0f), Vec3(0.20f, 0.03f, 0.20f), relicTrim, relicXf)

            for (dx in listOf(-0.085f, 0.085f)) {
                for (dz in listOf(-0.085f, 0.085f)) {
                    box(Vec3(dx, 0.11f, dz), Vec3(0.03f, 0.26f, 0.03f), relicTrim, relicXf)
                }
            }

            octahedron(Vec3(0f, 0.11f, 0f), 0.09f, relicBody, relicXf, glow = true)
        }
    }
}

/**
 * The Royal Bundle's Crown of Fortune: a gold band with eight spikes, green gems on every other
 * spike, and four gold $ signs floating around the head.
 */
private fun MutableList<Facet>.fortuneCrown(hat: WardrobeItem?, hatXf: Xf) {
    cylinder(y0 = -0.02f, y1 = 0.20f, r0 = 0.27f, r1 = 0.29f, sides = 8, color = hatPrimary(hat), xf = hatXf, capTop = false, capBottom = false)
    for (index in 0 until 8) {
        val angle = (2.0 * PI * index / 8).toFloat()
        cone(
            y0 = 0.19f, y1 = 0.38f, r = 0.07f, sides = 4, color = hatPrimary(hat),
            centerX = cos(angle) * 0.28f, centerZ = sin(angle) * 0.28f, xf = hatXf, capBottom = false,
        )
        if (index % 2 == 0) {
            octahedron(Vec3(cos(angle) * 0.30f, 0.09f, sin(angle) * 0.30f), 0.045f, hatAccent(hat), hatXf, glow = true)
        }
    }
    for (index in 0 until 4) {
        val angle = (2.0 * PI * index / 4 + PI / 4).toFloat()
        // Each sign faces outward from the head.
        val signXf = Xf.Id
            .rotY(PI.toFloat() / 2f - angle)
            .translate(cos(angle) * 0.52f, 0.34f, sin(angle) * 0.52f)
            .inside(hatXf)
        dollarSign(hatTrim(hat), signXf)
    }
}

/** A chunky "$" made of a few blocks (an S and a bar through it), facing +z before [xf]. */
private fun MutableList<Facet>.dollarSign(color: Long, xf: Xf) {
    val cell = 0.045f
    val depth = 0.025f
    // S strokes as (first column, last column, row), in a 4 x 5 grid; row 0 is the top.
    val strokes = listOf(Triple(1, 3, 0), Triple(0, 0, 1), Triple(1, 2, 2), Triple(3, 3, 3), Triple(0, 2, 4))
    for ((first, last, row) in strokes) {
        val columns = last - first + 1
        val centerX = ((first + last) / 2f - 1.5f) * cell
        box(Vec3(centerX, (2 - row) * cell, 0f), Vec3(columns * cell, cell, depth), color, xf)
    }
    // The bar through the middle, poking out above and below the S.
    box(Vec3(0f, 0f, 0.004f), Vec3(cell * 0.5f, cell * 6.4f, depth), color, xf)
}

private fun hatPrimary(hat: WardrobeItem?): Long = hat?.palette?.primary ?: 0xFF4A2E7A

private fun hatTrim(hat: WardrobeItem?): Long = hat?.palette?.trim ?: 0xFFF5A623

private fun hatAccent(hat: WardrobeItem?): Long = hat?.palette?.accent ?: 0xFF2CE6D6

// ---------------------------------------------------------------------------------------------
// Mesh primitives
// ---------------------------------------------------------------------------------------------

private fun MutableList<Facet>.quad(a: Vec3, b: Vec3, c: Vec3, d: Vec3, color: Long) {
    add(Facet(a, b, c, color))
    add(Facet(a, c, d, color))
}

/** Axis-aligned box, rotated/translated by [xf]. */
private fun MutableList<Facet>.box(
    center: Vec3,
    size: Vec3,
    color: Long,
    xf: Xf = Xf.Id,
) {
    val x0 = center.x - size.x / 2f
    val x1 = center.x + size.x / 2f
    val y0 = center.y - size.y / 2f
    val y1 = center.y + size.y / 2f
    val z0 = center.z - size.z / 2f
    val z1 = center.z + size.z / 2f

    fun v(x: Float, y: Float, z: Float): Vec3 = xf.apply(Vec3(x, y, z))

    quad(v(x1, y0, z0), v(x0, y0, z0), v(x0, y1, z0), v(x1, y1, z0), color) // back
    quad(v(x0, y0, z1), v(x1, y0, z1), v(x1, y1, z1), v(x0, y1, z1), color) // front
    quad(v(x0, y0, z0), v(x0, y0, z1), v(x0, y1, z1), v(x0, y1, z0), color) // left
    quad(v(x1, y0, z1), v(x1, y0, z0), v(x1, y1, z0), v(x1, y1, z1), color) // right
    quad(v(x0, y0, z0), v(x1, y0, z0), v(x1, y0, z1), v(x0, y0, z1), color) // bottom
    quad(v(x0, y1, z1), v(x1, y1, z1), v(x1, y1, z0), v(x0, y1, z0), color) // top
}

/** Faceted cylinder (use 5-7 sides for the old-school look). */
private fun MutableList<Facet>.cylinder(
    y0: Float,
    y1: Float,
    r0: Float,
    r1: Float,
    sides: Int,
    color: Long,
    centerX: Float = 0f,
    centerZ: Float = 0f,
    xf: Xf = Xf.Id,
    capTop: Boolean = true,
    capBottom: Boolean = true,
) {
    val bottom = ArrayList<Vec3>(sides)
    val top = ArrayList<Vec3>(sides)

    for (index in 0 until sides) {
        val angle = (2.0 * PI * index / sides).toFloat()
        val cosA = cos(angle)
        val sinA = sin(angle)
        bottom += xf.apply(Vec3(centerX + cosA * r0, y0, centerZ + sinA * r0))
        top += xf.apply(Vec3(centerX + cosA * r1, y1, centerZ + sinA * r1))
    }

    for (index in 0 until sides) {
        val next = (index + 1) % sides
        quad(bottom[index], top[index], top[next], bottom[next], color)
    }

    if (capTop) {
        for (index in 1 until sides - 1) {
            add(Facet(top[0], top[index + 1], top[index], color))
        }
    }

    if (capBottom) {
        for (index in 1 until sides - 1) {
            add(Facet(bottom[0], bottom[index], bottom[index + 1], color))
        }
    }
}

/** Faceted cone with its apex at [y1]. */
private fun MutableList<Facet>.cone(
    y0: Float,
    y1: Float,
    r: Float,
    sides: Int,
    color: Long,
    centerX: Float = 0f,
    centerZ: Float = 0f,
    xf: Xf = Xf.Id,
    capBottom: Boolean = true,
) {
    val apex = xf.apply(Vec3(centerX, y1, centerZ))
    val base = ArrayList<Vec3>(sides)

    for (index in 0 until sides) {
        val angle = (2.0 * PI * index / sides).toFloat()
        base += xf.apply(Vec3(centerX + cos(angle) * r, y0, centerZ + sin(angle) * r))
    }

    for (index in 0 until sides) {
        val next = (index + 1) % sides
        add(Facet(base[index], apex, base[next], color))
    }

    if (capBottom) {
        for (index in 1 until sides - 1) {
            add(Facet(base[0], base[index], base[index + 1], color))
        }
    }
}

/** Eight-faced gem. */
private fun MutableList<Facet>.octahedron(
    center: Vec3,
    radius: Float,
    color: Long,
    xf: Xf = Xf.Id,
    glow: Boolean = false,
) {
    val top = xf.apply(Vec3(center.x, center.y + radius, center.z))
    val bottom = xf.apply(Vec3(center.x, center.y - radius, center.z))
    val equator = List(4) { index ->
        val angle = (2.0 * PI * index / 4.0 + PI / 4.0).toFloat()
        xf.apply(Vec3(center.x + cos(angle) * radius, center.y, center.z + sin(angle) * radius))
    }

    for (index in 0 until 4) {
        val next = (index + 1) % 4
        add(Facet(equator[index], top, equator[next], color, glow))
        add(Facet(equator[index], equator[next], bottom, color, glow))
    }
}

/** Flat glowing annulus, used for the rune ring on the pedestal. */
private fun MutableList<Facet>.ring(
    y: Float,
    inner: Float,
    outer: Float,
    sides: Int,
    color: Long,
) {
    fun point(radius: Float, index: Int): Vec3 {
        val angle = (2.0 * PI * index / sides).toFloat()
        return Vec3(cos(angle) * radius, y, sin(angle) * radius)
    }

    for (index in 0 until sides) {
        val next = (index + 1) % sides
        val inner0 = point(inner, index)
        val inner1 = point(inner, next)
        val outer0 = point(outer, index)
        val outer1 = point(outer, next)

        add(Facet(inner0, inner1, outer1, color, glow = true))
        add(Facet(inner0, outer1, outer0, color, glow = true))
    }
}

// ---------------------------------------------------------------------------------------------
// Projection & drawing
// ---------------------------------------------------------------------------------------------

internal class Projected(
    val points: List<Offset>,
    val depth: Float,
    val color: Color,
)

/**
 * Draws the stage: pedestal and wizard, sorted far to near, plus floating arcane motes.
 *
 * @param pedestal Static pedestal facets.
 * @param wizard Wizard facets in model space.
 * @param wizardXf Spin and idle bob applied to the wizard this frame.
 * @param time Seconds since the stage opened; drives the motes.
 */
internal fun DrawScope.drawWizardScene(
    pedestal: List<Facet>,
    wizard: List<Facet>,
    wizardXf: Xf,
    time: Float,
) {
    val width = size.width
    val height = size.height
    val focal = (height / 2f) / TanHalfVerticalFov

    val projected = ArrayList<Projected>(pedestal.size + wizard.size)

    projectFacets(pedestal, Xf.Id, width, height, projected)
    projectFacets(wizard, wizardXf, width, height, projected)

    projected.sortByDescending { triangle -> triangle.depth }

    for (triangle in projected) {
        val path = Path().apply {
            moveTo(triangle.points[0].x, triangle.points[0].y)
            lineTo(triangle.points[1].x, triangle.points[1].y)
            lineTo(triangle.points[2].x, triangle.points[2].y)
            close()
        }

        drawPath(path, triangle.color)
        // Hairline seam filler: neighbouring flat facets can otherwise show the background.
        drawPath(path, triangle.color, style = Stroke(width = 1.2f))
    }

    drawMotes(width, height, focal, time)
}

/**
 * Projects [facets] for a stage of [width] x [height] pixels, dropping back faces and parts
 * behind the camera. The result is the stage's visible geometry, in model order.
 */
internal fun projectFacets(
    facets: List<Facet>,
    xf: Xf,
    width: Float,
    height: Float,
    out: MutableList<Projected>,
) {
    val focal = (height / 2f) / TanHalfVerticalFov

    for (facet in facets) {
        collect(facet, xf, width, height, focal, out)
    }
}

private fun collect(
    facet: Facet,
    xf: Xf,
    width: Float,
    height: Float,
    focal: Float,
    out: MutableList<Projected>,
) {
    val a = xf.apply(facet.a)
    val b = xf.apply(facet.b)
    val c = xf.apply(facet.c)

    val normal = (b - a).cross(c - a)
    val centroid = Vec3(
        (a.x + b.x + c.x) / 3f,
        (a.y + b.y + c.y) / 3f,
        (a.z + b.z + c.z) / 3f,
    )

    if (!facet.glow && normal.dot(Eye - centroid) <= 0f) return

    val pointA = projectPoint(a, width, height, focal) ?: return
    val pointB = projectPoint(b, width, height, focal) ?: return
    val pointC = projectPoint(c, width, height, focal) ?: return

    val depth = (centroid - Eye).dot(Forward)
    val diffuse = max(0f, normal.normalized().dot(Light))
    val color = if (facet.glow) {
        Color(facet.color)
    } else {
        shade(facet.color, 0.5f + 0.5f * diffuse)
    }

    out += Projected(listOf(pointA, pointB, pointC), depth, color)
}

/**
 * Fixed three-quarter turn used by the still portrait, so the hat, robe, staff and relic all read
 * at once instead of the wizard facing the camera edge-on.
 */
internal const val PortraitSpin = 0.32f

/** The model transform a portrait is drawn with. */
internal fun portraitTransform(): Xf = Xf.Id.rotY(PortraitSpin)

/**
 * Model-space box the still portrait frames: wide enough for the staff of the tallest hat and tall
 * enough for the mitre's floating shard.
 *
 * Framing against a constant box rather than the worn pieces' own bounds keeps every outfit the
 * same size in the trail's avatar.
 */
internal val PortraitFrameCorners: List<Vec3> = buildList {
    for (x in listOf(-1.15f, 1.15f)) {
        for (y in listOf(-0.25f, 3.0f)) {
            for (z in listOf(-1.15f, 1.15f)) {
                add(Vec3(x, y, z))
            }
        }
    }
}

/**
 * Draws a still picture of [wizard], fitted to the whole canvas with a small margin.
 *
 * [PortraitFrameCorners] is projected through the same transform as the model to measure the
 * frame, then the projected triangles are scaled uniformly into the canvas. Perspective
 * projection keeps a convex box convex, so the frame's projected corners always enclose the
 * wizard and nothing is clipped.
 *
 * @param wizard Wizard facets in model space.
 * @param xf Transform applied to the model, normally [portraitTransform].
 */
internal fun DrawScope.drawWizardPortrait(wizard: List<Facet>, xf: Xf) {
    val focal = (size.height / 2f) / TanHalfVerticalFov
    val frame = PortraitFrameCorners.mapNotNull { corner ->
        projectPoint(xf.apply(corner), size.width, size.height, focal)
    }
    if (frame.size < 4) return

    val projected = ArrayList<Projected>(wizard.size)
    projectFacets(wizard, xf, size.width, size.height, projected)
    if (projected.isEmpty()) return

    val left = frame.minOf { point -> point.x }
    val right = frame.maxOf { point -> point.x }
    val top = frame.minOf { point -> point.y }
    val bottom = frame.maxOf { point -> point.y }
    val frameWidth = right - left
    val frameHeight = bottom - top
    if (frameWidth <= 0f || frameHeight <= 0f) return

    // 0.94 leaves a small margin so the outline never touches the border.
    val fit = min(size.width / frameWidth, size.height / frameHeight) * 0.94f
    val centerX = (left + right) / 2f
    val centerY = (top + bottom) / 2f

    fun place(point: Offset): Offset = Offset(
        x = size.width / 2f + (point.x - centerX) * fit,
        y = size.height / 2f + (point.y - centerY) * fit,
    )

    projected.sortByDescending { triangle -> triangle.depth }

    for (triangle in projected) {
        val path = Path().apply {
            val first = place(triangle.points[0])
            moveTo(first.x, first.y)
            val second = place(triangle.points[1])
            lineTo(second.x, second.y)
            val third = place(triangle.points[2])
            lineTo(third.x, third.y)
            close()
        }

        drawPath(path, triangle.color)
        // Hairline seam filler, as on the stage: neighbouring facets can otherwise show gaps.
        drawPath(path, triangle.color, style = Stroke(width = 1f))
    }
}

internal fun projectPoint(point: Vec3, width: Float, height: Float, focal: Float): Offset? {
    val relative = point - Eye
    val depth = relative.dot(Forward)
    if (depth < 0.15f) return null

    return Offset(
        x = width / 2f + relative.dot(Right) / depth * focal,
        y = height / 2f - relative.dot(Up) / depth * focal,
    )
}

private fun shade(color: Long, factor: Float): Color {
    val alpha = ((color shr 24) and 0xFF) / 255f
    val red = (((color shr 16) and 0xFF) / 255f * factor).coerceIn(0f, 1f)
    val green = (((color shr 8) and 0xFF) / 255f * factor).coerceIn(0f, 1f)
    val blue = ((color and 0xFF) / 255f * factor).coerceIn(0f, 1f)
    return Color(red, green, blue, alpha)
}

private const val MoteCount = 20

private fun DrawScope.drawMotes(width: Float, height: Float, focal: Float, time: Float) {
    for (index in 0 until MoteCount) {
        val angle = (2.0 * PI * index / MoteCount).toFloat() + time * 0.18f
        val radius = 0.78f + (index % 7) * 0.14f
        val heightY = 0.30f + (index * 0.37f) % 2.4f + sin(time * 1.5f + index) * 0.05f

        val point = Vec3(cos(angle) * radius, heightY, sin(angle) * radius)
        val relative = point - Eye
        val depth = relative.dot(Forward)
        if (depth < 0.2f) continue

        val x = width / 2f + relative.dot(Right) / depth * focal
        val y = height / 2f - relative.dot(Up) / depth * focal
        val alpha = 0.22f + 0.5f * (0.5f + 0.5f * sin(time * 1.8f + index * 1.3f))

        drawCircle(
            color = Color(0xFF2CE6D6).copy(alpha = alpha),
            radius = 0.07f * focal / depth,
            center = Offset(x, y),
        )
    }
}
