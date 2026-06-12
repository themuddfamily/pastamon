package com.pastamon.presentation.components.overworld

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import com.pastamon.domain.model.world.Direction
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Shared procedural shading toolkit for human character sprites.
 *
 * Style guide (shared across all Pastamon procedural art):
 * - Light source: top-left ~45 degrees. Volume comes from radial gradients
 *   offset toward the light (lighter top-left, base mid, darker bottom-right).
 * - Specular: small soft white ellipse (alpha ~0.55) top-left on rounded
 *   forms, plus a tiny sharper glint.
 * - Ambient occlusion: subtle dark shading (alpha ~0.18) where forms meet.
 * - Contact shadow: soft ellipse under the feet (radial black 0.30 -> clear).
 * - Rim light: thin warm arc (alpha ~0.25) on the shadow-side silhouette.
 * - No hard black outlines; darker shades of the local color only.
 * - 5-stop ramps (highlight/light/base/shade/dark) derived from each base color.
 *
 * Everything here is pure vector [DrawScope] drawing - no bitmap allocation -
 * so it is safe to call every frame for the player and multiple NPCs.
 */

/** Distinct hair silhouettes. */
enum class HairStyle { SHORT, SPIKY, LONG, BUN, BOB }

/** Props and outfit accents used to keep NPC types visually distinct. */
enum class SpriteAccessory { CAP, CHEF_HAT, BEANIE, GLASSES, APRON, BADGE, EMBLEM }

/** Five-stop shading ramp derived programmatically from a base color. */
data class ShadeRamp(
    val highlight: Color,
    val light: Color,
    val base: Color,
    val shade: Color,
    val dark: Color
)

private val WarmLight = Color(0xFFFFF3DC)
private val CoolShade = Color(0xFF2B2138)
private val RimWarm = Color(0xFFFFD9A6)
private val ShoeBase = Color(0xFF5D4632)
private val ShoeDark = Color(0xFF3A2C1F)
private val IrisBrown = Color(0xFF3B2B1E)
private val PupilInk = Color(0xFF14100C)
private val MouthRose = Color(0xFF8E4A42)
private val FrameDark = Color(0xFF463A2E)
private val GoldBase = Color(0xFFFFD24D)
private val ScleraWhite = Color(0xFFFDFCF7)
private val BlushPink = Color(0xFFF48A8A)
private val GoldRamp = ShadeRamp(
    highlight = lerp(GoldBase, WarmLight, 0.60f),
    light = lerp(GoldBase, WarmLight, 0.28f),
    base = GoldBase,
    shade = lerp(GoldBase, CoolShade, 0.28f),
    dark = lerp(GoldBase, CoolShade, 0.52f)
)

/** Builds a warm-highlight / cool-shadow 5-stop ramp from a base color. */
fun shadeRamp(base: Color): ShadeRamp = ShadeRamp(
    highlight = lerp(base, WarmLight, 0.60f),
    light = lerp(base, WarmLight, 0.28f),
    base = base,
    shade = lerp(base, CoolShade, 0.28f),
    dark = lerp(base, CoolShade, 0.52f)
)

/** Radial gradient offset toward the top-left light for rounded volumes. */
fun sphereBrush(center: Offset, radius: Float, ramp: ShadeRamp): Brush =
    Brush.radialGradient(
        0.00f to ramp.highlight,
        0.40f to ramp.light,
        0.72f to ramp.base,
        1.00f to ramp.shade,
        center = Offset(center.x - radius * 0.35f, center.y - radius * 0.40f),
        radius = radius * 1.7f
    )

/** Diagonal light-to-shade gradient for clothing and limbs. */
fun fabricBrush(topLeft: Offset, area: Size, ramp: ShadeRamp): Brush =
    Brush.linearGradient(
        0.00f to ramp.light,
        0.45f to ramp.base,
        1.00f to ramp.shade,
        start = topLeft,
        end = Offset(topLeft.x + area.width, topLeft.y + area.height)
    )

/** Soft elliptical contact shadow under the feet. */
fun DrawScope.drawContactShadow(center: Offset, radius: Float, alpha: Float = 0.30f) {
    scale(scaleX = 1f, scaleY = 0.34f, pivot = center) {
        drawCircle(
            brush = Brush.radialGradient(
                0f to Color.Black.copy(alpha = alpha),
                1f to Color.Transparent,
                center = center,
                radius = radius
            ),
            radius = radius,
            center = center
        )
    }
}

/** Soft specular bloom plus a tiny sharper glint, top-left of a round form. */
fun DrawScope.drawSoftSpecular(center: Offset, radius: Float, alpha: Float = 0.55f) {
    drawCircle(
        brush = Brush.radialGradient(
            0f to Color.White.copy(alpha = alpha),
            1f to Color.Transparent,
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = radius * 0.22f,
        center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f)
    )
}

/** Subtle soft-edged occlusion ellipse where two forms meet. */
fun DrawScope.drawAmbientOcclusion(center: Offset, rx: Float, ry: Float, alpha: Float = 0.18f) {
    if (rx <= 0f || ry <= 0f) return
    scale(scaleX = 1f, scaleY = ry / rx, pivot = center) {
        drawCircle(
            brush = Brush.radialGradient(
                0f to Color.Black.copy(alpha = alpha),
                1f to Color.Transparent,
                center = center,
                radius = rx
            ),
            radius = rx,
            center = center
        )
    }
}

/** Thin warm rim-light arc on the bottom-right (shadow side) silhouette. */
fun DrawScope.drawRimArc(
    topLeft: Offset,
    area: Size,
    strokeWidth: Float,
    startAngle: Float = 15f,
    sweepAngle: Float = 70f,
    alpha: Float = 0.25f
) {
    drawArc(
        color = RimWarm.copy(alpha = alpha),
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = topLeft,
        size = area,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )
}

/** Per-draw-pass precomputed ramps and proportions (reused by every part). */
private class CharacterPaint(
    val w: Float,
    val h: Float,
    val direction: Direction,
    val swing: Float,
    val skin: ShadeRamp,
    val hair: ShadeRamp,
    val outfit: ShadeRamp,
    val pants: ShadeRamp,
    val accent: ShadeRamp,
    val hairStyle: HairStyle,
    val accessories: List<SpriteAccessory>,
    val highDetail: Boolean
) {
    val side: Boolean = direction == Direction.LEFT || direction == Direction.RIGHT
    val facingSign: Float = when (direction) {
        Direction.LEFT -> -1f
        Direction.RIGHT -> 1f
        else -> 0f
    }
    val headRx: Float = if (side) w * 0.215f else w * 0.235f
    val headRy: Float = h * 0.25f
    val headCx: Float = w * 0.5f + facingSign * w * 0.015f
    val headCy: Float = h * 0.265f
    val bodyHalf: Float = if (side) w * 0.16f else w * 0.225f
    val bodyL: Float = w * 0.5f - bodyHalf
    val bodyR: Float = w * 0.5f + bodyHalf
    val bodyT: Float = h * 0.425f
    val bodyB: Float = h * 0.74f
    val hairBrush: Brush = sphereBrush(Offset(headCx, headCy - headRy * 0.4f), headRx * 1.25f, hair)
}

/**
 * Draws a fully shaded, 3D-style human character inside a square cell.
 *
 * Direction-aware: front (DOWN) shows the full face, back (UP) hides it,
 * sides profile the nose and hair. Walk animation swings limbs via
 * [walkPhase] (0..1 cycle) when [isMoving] is true, with a subtle body bob.
 */
fun DrawScope.drawShadedCharacter(
    topLeft: Offset,
    cellSize: Float,
    direction: Direction,
    skin: Color,
    hair: Color,
    outfit: Color,
    walkPhase: Float = 0f,
    isMoving: Boolean = false,
    hairStyle: HairStyle = HairStyle.SHORT,
    accessories: List<SpriteAccessory> = emptyList(),
    accent: Color = Color(0xFFF5EFE2),
    highDetail: Boolean = false
) {
    val twoPi = 2f * PI.toFloat()
    val swing = if (isMoving) sin(walkPhase * twoPi) else 0f
    val bob = if (isMoving) abs(sin(walkPhase * twoPi)) * cellSize * 0.012f else 0f
    val paint = CharacterPaint(
        w = cellSize,
        h = cellSize,
        direction = direction,
        swing = swing,
        skin = shadeRamp(skin),
        hair = shadeRamp(hair),
        outfit = shadeRamp(outfit),
        pants = shadeRamp(lerp(outfit, Color(0xFF1B2430), 0.45f)),
        accent = shadeRamp(accent),
        hairStyle = hairStyle,
        accessories = accessories,
        highDetail = highDetail
    )
    translate(topLeft.x, topLeft.y) {
        drawContactShadow(
            center = Offset(cellSize * 0.5f, cellSize * 0.90f),
            radius = cellSize * 0.34f,
            alpha = if (isMoving) 0.26f else 0.30f
        )
        translate(0f, -bob) {
            if (paint.side) drawFarArm(paint)
            drawLegs(paint)
            drawTorso(paint)
            drawTorsoAccessories(paint)
            drawArms(paint)
            drawNeckAndHead(paint)
            drawFace(paint)
            drawHair(paint)
            drawHeadAccessories(paint)
        }
    }
}

// region Body parts

private fun DrawScope.drawLegs(p: CharacterPaint) {
    val w = p.w
    val h = p.h
    val legW = w * 0.135f
    val legH = h * 0.145f
    val legTop = h * 0.715f
    if (p.side) {
        val nearX = w * 0.5f + p.facingSign * p.swing * w * 0.07f
        val farX = w * 0.5f - p.facingSign * p.swing * w * 0.07f
        // Far leg, fully in shadow.
        drawRoundRect(
            color = p.pants.dark,
            topLeft = Offset(farX - legW * 0.5f, legTop),
            size = Size(legW, legH),
            cornerRadius = CornerRadius(w * 0.05f)
        )
        drawOval(
            color = ShoeDark,
            topLeft = Offset(farX - w * 0.065f + p.facingSign * w * 0.02f, h * 0.85f),
            size = Size(w * 0.14f, h * 0.055f)
        )
        // Near leg with full fabric shading.
        val nearTl = Offset(nearX - legW * 0.5f, legTop)
        drawRoundRect(
            brush = fabricBrush(nearTl, Size(legW, legH), p.pants),
            topLeft = nearTl,
            size = Size(legW, legH),
            cornerRadius = CornerRadius(w * 0.05f)
        )
        drawOval(
            color = ShoeBase,
            topLeft = Offset(nearX - w * 0.065f + p.facingSign * w * 0.025f, h * 0.85f),
            size = Size(w * 0.15f, h * 0.058f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.30f),
            radius = w * 0.016f,
            center = Offset(nearX + p.facingSign * w * 0.04f, h * 0.862f)
        )
    } else {
        val liftL = if (p.swing > 0f) -p.swing * h * 0.03f else 0f
        val liftR = if (p.swing < 0f) p.swing * h * 0.03f else 0f
        val lx = w * 0.405f
        val rx = w * 0.595f
        val leftTl = Offset(lx - legW * 0.5f, legTop + liftL)
        drawRoundRect(
            brush = fabricBrush(leftTl, Size(legW, legH), p.pants),
            topLeft = leftTl,
            size = Size(legW, legH),
            cornerRadius = CornerRadius(w * 0.05f)
        )
        val rightTl = Offset(rx - legW * 0.5f, legTop + liftR)
        drawRoundRect(
            brush = fabricBrush(rightTl, Size(legW, legH), p.pants),
            topLeft = rightTl,
            size = Size(legW, legH),
            cornerRadius = CornerRadius(w * 0.05f)
        )
        // Shadow-side leg sits slightly darker.
        drawRoundRect(
            color = p.pants.dark.copy(alpha = 0.25f),
            topLeft = rightTl,
            size = Size(legW, legH),
            cornerRadius = CornerRadius(w * 0.05f)
        )
        // Shoes.
        drawOval(
            color = ShoeBase,
            topLeft = Offset(lx - w * 0.075f, h * 0.852f + liftL),
            size = Size(w * 0.15f, h * 0.055f)
        )
        drawOval(
            color = ShoeDark,
            topLeft = Offset(rx - w * 0.075f, h * 0.852f + liftR),
            size = Size(w * 0.15f, h * 0.055f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.30f),
            radius = w * 0.015f,
            center = Offset(lx - w * 0.02f, h * 0.868f + liftL)
        )
    }
}

private fun DrawScope.drawTorso(p: CharacterPaint) {
    val w = p.w
    val h = p.h
    val tl = Offset(p.bodyL, p.bodyT)
    val sz = Size(p.bodyR - p.bodyL, p.bodyB - p.bodyT)
    drawRoundRect(
        brush = fabricBrush(tl, sz, p.outfit),
        topLeft = tl,
        size = sz,
        cornerRadius = CornerRadius(w * 0.09f)
    )
    // AO where torso meets the legs and at the shoulder joints.
    drawAmbientOcclusion(Offset(w * 0.5f, p.bodyB), sz.width * 0.38f, h * 0.016f, 0.15f)
    drawAmbientOcclusion(Offset(p.bodyL + w * 0.05f, h * 0.47f), w * 0.045f, h * 0.018f, 0.16f)
    drawAmbientOcclusion(Offset(p.bodyR - w * 0.05f, h * 0.47f), w * 0.045f, h * 0.018f, 0.16f)
    // Warm rim light on the shadow-side edge.
    drawLine(
        color = RimWarm.copy(alpha = 0.22f),
        start = Offset(p.bodyR - w * 0.012f, h * 0.50f),
        end = Offset(p.bodyR - w * 0.012f, h * 0.70f),
        strokeWidth = w * 0.018f,
        cap = StrokeCap.Round
    )
    when (p.direction) {
        Direction.DOWN -> {
            // Collar V accent.
            drawLine(
                color = p.outfit.highlight,
                start = Offset(w * 0.455f, h * 0.435f),
                end = Offset(w * 0.5f, h * 0.475f),
                strokeWidth = w * 0.016f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = p.outfit.highlight,
                start = Offset(w * 0.545f, h * 0.435f),
                end = Offset(w * 0.5f, h * 0.475f),
                strokeWidth = w * 0.016f,
                cap = StrokeCap.Round
            )
        }
        Direction.UP -> {
            // Back collar band and center seam.
            drawLine(
                color = p.outfit.shade,
                start = Offset(w * 0.44f, h * 0.44f),
                end = Offset(w * 0.56f, h * 0.44f),
                strokeWidth = w * 0.014f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = p.outfit.shade.copy(alpha = 0.6f),
                start = Offset(w * 0.5f, h * 0.46f),
                end = Offset(w * 0.5f, h * 0.655f),
                strokeWidth = w * 0.010f,
                cap = StrokeCap.Round
            )
        }
        else -> {
            // Small collar notch on the facing side.
            drawLine(
                color = p.outfit.highlight,
                start = Offset(p.headCx + p.facingSign * w * 0.06f, h * 0.435f),
                end = Offset(p.headCx + p.facingSign * w * 0.10f, h * 0.465f),
                strokeWidth = w * 0.014f,
                cap = StrokeCap.Round
            )
        }
    }
    if (p.highDetail) {
        // Soft fabric folds falling from the underarms.
        val fold = Path().apply {
            moveTo(p.bodyL + w * 0.06f, h * 0.52f)
            quadraticBezierTo(p.bodyL + w * 0.10f, h * 0.58f, p.bodyL + w * 0.055f, h * 0.645f)
        }
        drawPath(fold, color = p.outfit.shade.copy(alpha = 0.45f), style = Stroke(w * 0.010f, cap = StrokeCap.Round))
        val fold2 = Path().apply {
            moveTo(p.bodyR - w * 0.07f, h * 0.53f)
            quadraticBezierTo(p.bodyR - w * 0.11f, h * 0.59f, p.bodyR - w * 0.065f, h * 0.65f)
        }
        drawPath(fold2, color = p.outfit.shade.copy(alpha = 0.45f), style = Stroke(w * 0.010f, cap = StrokeCap.Round))
    }
    // Belt with a small gold buckle.
    val beltY = h * 0.665f
    drawRect(
        color = p.pants.dark,
        topLeft = Offset(p.bodyL + w * 0.008f, beltY),
        size = Size(sz.width - w * 0.016f, h * 0.032f)
    )
    if (p.direction != Direction.UP) {
        drawRoundRect(
            color = GoldBase,
            topLeft = Offset(w * 0.5f - w * 0.024f, beltY + h * 0.004f),
            size = Size(w * 0.048f, h * 0.024f),
            cornerRadius = CornerRadius(w * 0.01f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.7f),
            radius = w * 0.007f,
            center = Offset(w * 0.49f, beltY + h * 0.010f)
        )
    }
}

private fun DrawScope.drawTorsoAccessories(p: CharacterPaint) {
    val w = p.w
    val h = p.h
    if (SpriteAccessory.APRON in p.accessories) {
        if (p.direction == Direction.UP) {
            // From the back: waist tie and a small bow knot.
            drawLine(
                color = p.accent.base,
                start = Offset(p.bodyL + w * 0.012f, h * 0.565f),
                end = Offset(p.bodyR - w * 0.012f, h * 0.565f),
                strokeWidth = w * 0.018f,
                cap = StrokeCap.Round
            )
            drawCircle(color = p.accent.base, radius = w * 0.025f, center = Offset(w * 0.5f, h * 0.565f))
            drawOval(
                color = p.accent.shade,
                topLeft = Offset(w * 0.5f - w * 0.075f, h * 0.545f),
                size = Size(w * 0.05f, h * 0.04f)
            )
            drawOval(
                color = p.accent.shade,
                topLeft = Offset(w * 0.5f + w * 0.025f, h * 0.545f),
                size = Size(w * 0.05f, h * 0.04f)
            )
        } else {
            val topHalf = if (p.side) w * 0.085f else w * 0.10f
            val botHalf = if (p.side) w * 0.125f else w * 0.155f
            val cx = w * 0.5f + p.facingSign * w * 0.03f
            val apron = Path().apply {
                moveTo(cx - topHalf, h * 0.475f)
                lineTo(cx + topHalf, h * 0.475f)
                lineTo(cx + botHalf, h * 0.725f)
                lineTo(cx - botHalf, h * 0.725f)
                close()
            }
            drawPath(
                apron,
                brush = fabricBrush(Offset(cx - botHalf, h * 0.475f), Size(botHalf * 2f, h * 0.25f), p.accent)
            )
            // Neck straps.
            drawLine(
                color = p.accent.shade,
                start = Offset(cx - topHalf, h * 0.478f),
                end = Offset(p.headCx - w * 0.035f, h * 0.425f),
                strokeWidth = w * 0.012f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = p.accent.shade,
                start = Offset(cx + topHalf, h * 0.478f),
                end = Offset(p.headCx + w * 0.035f, h * 0.425f),
                strokeWidth = w * 0.012f,
                cap = StrokeCap.Round
            )
            // Waist tie.
            drawLine(
                color = p.accent.shade,
                start = Offset(cx - topHalf - w * 0.02f, h * 0.57f),
                end = Offset(cx + topHalf + w * 0.02f, h * 0.57f),
                strokeWidth = w * 0.012f,
                cap = StrokeCap.Round
            )
            if (p.highDetail) {
                // Pocket and a fold crease.
                drawRoundRect(
                    color = p.accent.shade.copy(alpha = 0.7f),
                    topLeft = Offset(cx - w * 0.05f, h * 0.60f),
                    size = Size(w * 0.10f, h * 0.05f),
                    cornerRadius = CornerRadius(w * 0.012f),
                    style = Stroke(w * 0.008f)
                )
                drawLine(
                    color = p.accent.shade.copy(alpha = 0.5f),
                    start = Offset(cx - w * 0.07f, h * 0.585f),
                    end = Offset(cx - w * 0.09f, h * 0.71f),
                    strokeWidth = w * 0.007f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
    if (SpriteAccessory.BADGE in p.accessories && p.direction != Direction.UP) {
        val badgeC = Offset(w * 0.5f + (if (p.side) p.facingSign * w * 0.07f else w * 0.12f), h * 0.50f)
        drawCircle(brush = sphereBrush(badgeC, w * 0.035f, GoldRamp), radius = w * 0.035f, center = badgeC)
        drawCircle(
            color = Color.White.copy(alpha = 0.8f),
            radius = w * 0.010f,
            center = Offset(badgeC.x - w * 0.012f, badgeC.y - w * 0.012f)
        )
    }
    if (SpriteAccessory.EMBLEM in p.accessories && p.direction != Direction.UP) {
        val emblemC = Offset(w * 0.5f + p.facingSign * w * 0.04f, h * 0.53f)
        drawCircle(color = Color(0xFFFF5722), radius = w * 0.030f, center = emblemC)
        drawCircle(
            color = Color(0xFFBF360C),
            radius = w * 0.030f,
            center = emblemC,
            style = Stroke(w * 0.007f)
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.75f),
            radius = w * 0.008f,
            center = Offset(emblemC.x - w * 0.010f, emblemC.y - w * 0.010f)
        )
    }
}

private fun DrawScope.drawFarArm(p: CharacterPaint) {
    val w = p.w
    val h = p.h
    val armW = w * 0.10f
    val farX = w * 0.5f - p.facingSign * w * 0.05f + p.facingSign * p.swing * w * 0.06f
    drawRoundRect(
        color = p.outfit.dark,
        topLeft = Offset(farX - armW * 0.5f, h * 0.455f),
        size = Size(armW, h * 0.115f),
        cornerRadius = CornerRadius(w * 0.05f)
    )
    drawCircle(color = p.skin.dark, radius = w * 0.042f, center = Offset(farX, h * 0.595f))
}

private fun DrawScope.drawArms(p: CharacterPaint) {
    val w = p.w
    val h = p.h
    val armW = w * 0.105f
    if (p.side) {
        // Near arm swings opposite the near leg, drawn over the torso.
        val nearX = w * 0.5f + p.facingSign * w * 0.02f - p.facingSign * p.swing * w * 0.06f
        val tl = Offset(nearX - armW * 0.5f, h * 0.455f)
        drawRoundRect(
            brush = fabricBrush(tl, Size(armW, h * 0.115f), p.outfit),
            topLeft = tl,
            size = Size(armW, h * 0.115f),
            cornerRadius = CornerRadius(w * 0.05f)
        )
        drawAmbientOcclusion(Offset(nearX, h * 0.465f), w * 0.04f, h * 0.014f, 0.18f)
        drawCircle(color = p.skin.base, radius = w * 0.045f, center = Offset(nearX, h * 0.60f))
        drawCircle(
            color = Color.White.copy(alpha = 0.30f),
            radius = w * 0.013f,
            center = Offset(nearX - w * 0.012f, h * 0.59f)
        )
    } else {
        var sideSign = -1
        while (sideSign <= 1) {
            val acx = w * 0.5f + sideSign * w * 0.265f
            val lift = -p.swing * sideSign * h * 0.022f
            val tl = Offset(acx - armW * 0.5f, h * 0.45f + lift)
            val sz = Size(armW, h * 0.115f)
            if (sideSign < 0) {
                drawRoundRect(
                    brush = fabricBrush(tl, sz, p.outfit),
                    topLeft = tl,
                    size = sz,
                    cornerRadius = CornerRadius(w * 0.05f)
                )
            } else {
                drawRoundRect(
                    color = p.outfit.shade,
                    topLeft = tl,
                    size = sz,
                    cornerRadius = CornerRadius(w * 0.05f)
                )
            }
            drawAmbientOcclusion(Offset(acx, h * 0.462f + lift), w * 0.038f, h * 0.014f, 0.18f)
            val handColor = if (sideSign < 0) p.skin.base else p.skin.shade
            drawCircle(color = handColor, radius = w * 0.045f, center = Offset(acx, h * 0.595f + lift))
            if (sideSign < 0) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.30f),
                    radius = w * 0.012f,
                    center = Offset(acx - w * 0.012f, h * 0.585f + lift)
                )
            }
            sideSign += 2
        }
    }
}

private fun DrawScope.drawNeckAndHead(p: CharacterPaint) {
    val w = p.w
    val h = p.h
    // Neck (in shadow under the head).
    drawRoundRect(
        color = p.skin.shade,
        topLeft = Offset(p.headCx - w * 0.045f, h * 0.35f),
        size = Size(w * 0.09f, h * 0.09f),
        cornerRadius = CornerRadius(w * 0.02f)
    )
    drawAmbientOcclusion(Offset(p.headCx, h * 0.425f), w * 0.10f, h * 0.020f, 0.20f)
    // Head volume.
    val headTl = Offset(p.headCx - p.headRx, p.headCy - p.headRy)
    drawOval(
        brush = sphereBrush(Offset(p.headCx, p.headCy), p.headRx, p.skin),
        topLeft = headTl,
        size = Size(p.headRx * 2f, p.headRy * 2f)
    )
    // Ears (front/back views; side ear is drawn over the hair in drawHair).
    if (!p.side) {
        drawCircle(
            color = p.skin.base,
            radius = w * 0.032f,
            center = Offset(p.headCx - p.headRx * 0.98f, p.headCy + p.headRy * 0.08f)
        )
        drawCircle(
            color = p.skin.shade,
            radius = w * 0.032f,
            center = Offset(p.headCx + p.headRx * 0.98f, p.headCy + p.headRy * 0.08f)
        )
        if (p.direction == Direction.DOWN) {
            drawCircle(
                color = p.skin.dark.copy(alpha = 0.4f),
                radius = w * 0.013f,
                center = Offset(p.headCx - p.headRx * 0.96f, p.headCy + p.headRy * 0.10f)
            )
            drawCircle(
                color = p.skin.dark.copy(alpha = 0.4f),
                radius = w * 0.013f,
                center = Offset(p.headCx + p.headRx * 0.96f, p.headCy + p.headRy * 0.10f)
            )
        }
    }
    // Specular bloom and glint, top-left of the head.
    drawSoftSpecular(
        center = Offset(p.headCx - p.headRx * 0.40f, p.headCy - p.headRy * 0.42f),
        radius = p.headRx * 0.42f
    )
    // Warm rim light on the shadow-side silhouette.
    drawRimArc(
        topLeft = Offset(p.headCx - p.headRx * 0.93f, p.headCy - p.headRy * 0.93f),
        area = Size(p.headRx * 1.86f, p.headRy * 1.86f),
        strokeWidth = p.headRx * 0.14f
    )
}

private fun DrawScope.drawFace(p: CharacterPaint) {
    if (p.direction == Direction.UP) return
    val w = p.w
    val h = p.h
    if (!p.side) {
        var s = -1
        while (s <= 1) {
            val ex = p.headCx + s * w * 0.095f
            val ey = p.headCy + h * 0.005f
            // Sclera.
            drawOval(
                color = ScleraWhite,
                topLeft = Offset(ex - w * 0.044f, ey - h * 0.050f),
                size = Size(w * 0.088f, h * 0.10f)
            )
            // Iris, pupil, catchlights.
            drawCircle(color = IrisBrown, radius = w * 0.027f, center = Offset(ex, ey + h * 0.008f))
            drawCircle(color = PupilInk, radius = w * 0.014f, center = Offset(ex, ey + h * 0.010f))
            drawCircle(
                color = Color.White.copy(alpha = 0.9f),
                radius = w * 0.009f,
                center = Offset(ex - w * 0.010f, ey - h * 0.006f)
            )
            if (p.highDetail) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.4f),
                    radius = w * 0.005f,
                    center = Offset(ex + w * 0.008f, ey + h * 0.012f)
                )
                // Eyelash hints at the outer corners.
                drawLine(
                    color = PupilInk.copy(alpha = 0.8f),
                    start = Offset(ex + s * w * 0.042f, ey - h * 0.030f),
                    end = Offset(ex + s * w * 0.058f, ey - h * 0.044f),
                    strokeWidth = w * 0.007f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = PupilInk.copy(alpha = 0.6f),
                    start = Offset(ex + s * w * 0.046f, ey - h * 0.014f),
                    end = Offset(ex + s * w * 0.064f, ey - h * 0.022f),
                    strokeWidth = w * 0.006f,
                    cap = StrokeCap.Round
                )
            }
            // Eyebrow hint.
            drawLine(
                color = p.hair.dark,
                start = Offset(ex - s * w * 0.035f, ey - h * 0.052f),
                end = Offset(ex + s * w * 0.045f, ey - h * 0.060f),
                strokeWidth = w * 0.011f,
                cap = StrokeCap.Round
            )
            s += 2
        }
        // Nose hint.
        drawArc(
            color = p.skin.shade.copy(alpha = 0.6f),
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(p.headCx - w * 0.014f, p.headCy + h * 0.040f),
            size = Size(w * 0.028f, h * 0.020f),
            style = Stroke(w * 0.008f, cap = StrokeCap.Round)
        )
        // Gentle smile.
        drawArc(
            color = MouthRose,
            startAngle = 25f,
            sweepAngle = 130f,
            useCenter = false,
            topLeft = Offset(p.headCx - w * 0.042f, p.headCy + h * 0.058f),
            size = Size(w * 0.084f, h * 0.040f),
            style = Stroke(w * 0.011f, cap = StrokeCap.Round)
        )
        if (p.highDetail) {
            drawCircle(
                color = BlushPink.copy(alpha = 0.14f),
                radius = w * 0.040f,
                center = Offset(p.headCx - w * 0.135f, p.headCy + h * 0.055f)
            )
            drawCircle(
                color = BlushPink.copy(alpha = 0.14f),
                radius = w * 0.040f,
                center = Offset(p.headCx + w * 0.135f, p.headCy + h * 0.055f)
            )
        }
    } else {
        val s = p.facingSign
        val ex = p.headCx + s * w * 0.105f
        val ey = p.headCy + h * 0.002f
        // Single profile eye.
        drawOval(
            color = ScleraWhite,
            topLeft = Offset(ex - w * 0.032f, ey - h * 0.042f),
            size = Size(w * 0.064f, h * 0.084f)
        )
        drawCircle(color = IrisBrown, radius = w * 0.022f, center = Offset(ex + s * w * 0.008f, ey + h * 0.006f))
        drawCircle(color = PupilInk, radius = w * 0.011f, center = Offset(ex + s * w * 0.010f, ey + h * 0.008f))
        drawCircle(
            color = Color.White.copy(alpha = 0.9f),
            radius = w * 0.007f,
            center = Offset(ex + s * w * 0.002f, ey - h * 0.006f)
        )
        // Eyebrow.
        drawLine(
            color = p.hair.dark,
            start = Offset(ex - s * w * 0.020f, ey - h * 0.050f),
            end = Offset(ex + s * w * 0.040f, ey - h * 0.058f),
            strokeWidth = w * 0.011f,
            cap = StrokeCap.Round
        )
        // Profile nose on the facing edge.
        val noseC = Offset(p.headCx + s * p.headRx * 0.97f, p.headCy + h * 0.055f)
        drawCircle(color = p.skin.base, radius = w * 0.034f, center = noseC)
        drawCircle(
            color = p.skin.light,
            radius = w * 0.012f,
            center = Offset(noseC.x - w * 0.008f, noseC.y - h * 0.010f)
        )
        // Mouth tick.
        drawLine(
            color = MouthRose,
            start = Offset(p.headCx + s * w * 0.115f, p.headCy + h * 0.095f),
            end = Offset(p.headCx + s * w * 0.155f, p.headCy + h * 0.088f),
            strokeWidth = w * 0.011f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawSpikes(p: CharacterPaint, cx: Float) {
    val rx = p.headRx
    val ry = p.headRy
    val cy = p.headCy
    val spikes = Path().apply {
        moveTo(cx - rx * 0.85f, cy - ry * 0.62f)
        lineTo(cx - rx * 0.55f, cy - ry * 1.55f)
        lineTo(cx - rx * 0.28f, cy - ry * 0.95f)
        lineTo(cx, cy - ry * 1.70f)
        lineTo(cx + rx * 0.28f, cy - ry * 0.95f)
        lineTo(cx + rx * 0.55f, cy - ry * 1.50f)
        lineTo(cx + rx * 0.85f, cy - ry * 0.62f)
        close()
    }
    drawPath(spikes, brush = p.hairBrush)
    drawLine(
        color = p.hair.highlight.copy(alpha = 0.6f),
        start = Offset(cx - rx * 0.50f, cy - ry * 1.38f),
        end = Offset(cx - rx * 0.40f, cy - ry * 1.00f),
        strokeWidth = p.w * 0.014f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawBun(p: CharacterPaint, center: Offset) {
    val r = p.w * 0.085f
    drawCircle(brush = sphereBrush(center, r, p.hair), radius = r, center = center)
    drawSoftSpecular(Offset(center.x - r * 0.35f, center.y - r * 0.40f), r * 0.45f, 0.45f)
    drawAmbientOcclusion(Offset(center.x, center.y + r * 0.85f), r * 0.8f, p.h * 0.010f, 0.20f)
}

private fun DrawScope.drawHair(p: CharacterPaint) {
    val w = p.w
    val h = p.h
    val rx = p.headRx
    val ry = p.headRy
    val cx = p.headCx
    val cy = p.headCy
    when (p.direction) {
        Direction.DOWN -> {
            if (p.hairStyle == HairStyle.LONG) {
                // Side falls draping over the shoulders.
                var s = -1
                while (s <= 1) {
                    val px = cx + s * rx * 1.02f
                    val tl = Offset(px - w * 0.055f, cy - ry * 0.15f)
                    drawRoundRect(
                        brush = p.hairBrush,
                        topLeft = tl,
                        size = Size(w * 0.11f, h * 0.34f),
                        cornerRadius = CornerRadius(w * 0.045f)
                    )
                    drawLine(
                        color = p.hair.dark.copy(alpha = 0.4f),
                        start = Offset(px, cy + ry * 0.3f),
                        end = Offset(px, cy + ry * 1.1f),
                        strokeWidth = w * 0.008f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = p.hair.highlight.copy(alpha = 0.55f),
                        start = Offset(px - s * w * 0.022f, cy + ry * 0.2f),
                        end = Offset(px - s * w * 0.022f, cy + ry * 0.85f),
                        strokeWidth = w * 0.009f,
                        cap = StrokeCap.Round
                    )
                    drawAmbientOcclusion(Offset(px, cy - ry * 0.15f + h * 0.33f), w * 0.04f, h * 0.012f, 0.15f)
                    s += 2
                }
            }
            val hairlineY = cy - ry * 0.42f
            // AO of the fringe against the forehead.
            drawAmbientOcclusion(Offset(cx, hairlineY + h * 0.020f), rx * 0.72f, h * 0.015f, 0.18f)
            // Hair cap dome.
            val capTl = Offset(cx - rx * 1.08f, cy - ry * 1.10f)
            val capSz = Size(rx * 2.16f, ry * 1.36f)
            drawArc(
                brush = p.hairBrush,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = capTl,
                size = capSz
            )
            // Fringe scallops along the hairline (same brush keeps shading continuous).
            var i = -1
            while (i <= 1) {
                drawCircle(
                    brush = p.hairBrush,
                    radius = w * 0.045f,
                    center = Offset(cx + i * w * 0.10f, hairlineY + (if (i == 0) h * 0.008f else 0f))
                )
                i++
            }
            // Strand highlights toward the light.
            drawArc(
                color = p.hair.highlight.copy(alpha = 0.65f),
                startAngle = 205f,
                sweepAngle = 40f,
                useCenter = false,
                topLeft = Offset(capTl.x + capSz.width * 0.10f, capTl.y + capSz.height * 0.12f),
                size = Size(capSz.width * 0.80f, capSz.height * 0.76f),
                style = Stroke(w * 0.018f, cap = StrokeCap.Round)
            )
            drawArc(
                color = p.hair.highlight.copy(alpha = 0.45f),
                startAngle = 215f,
                sweepAngle = 22f,
                useCenter = false,
                topLeft = Offset(capTl.x + capSz.width * 0.18f, capTl.y + capSz.height * 0.22f),
                size = Size(capSz.width * 0.64f, capSz.height * 0.58f),
                style = Stroke(w * 0.012f, cap = StrokeCap.Round)
            )
            if (p.highDetail) {
                // Fine strand texture near the fringe.
                var k = -1
                while (k <= 1) {
                    drawLine(
                        color = p.hair.dark.copy(alpha = 0.35f),
                        start = Offset(cx + k * w * 0.10f, hairlineY + h * 0.012f),
                        end = Offset(cx + k * w * 0.085f, hairlineY - h * 0.035f),
                        strokeWidth = w * 0.006f,
                        cap = StrokeCap.Round
                    )
                    k++
                }
            }
            when (p.hairStyle) {
                HairStyle.SPIKY -> drawSpikes(p, cx)
                HairStyle.BUN -> drawBun(p, Offset(cx, cy - ry * 1.22f))
                HairStyle.BOB -> {
                    // Helmet flaps framing the face down to the jaw.
                    var s = -1
                    while (s <= 1) {
                        drawRoundRect(
                            brush = p.hairBrush,
                            topLeft = Offset(cx + s * rx * 1.18f - w * 0.0525f, cy - ry * 0.55f),
                            size = Size(w * 0.105f, ry * 1.35f),
                            cornerRadius = CornerRadius(w * 0.05f)
                        )
                        s += 2
                    }
                    drawLine(
                        color = p.hair.highlight.copy(alpha = 0.5f),
                        start = Offset(cx - rx * 1.18f, cy - ry * 0.30f),
                        end = Offset(cx - rx * 1.18f, cy + ry * 0.45f),
                        strokeWidth = w * 0.010f,
                        cap = StrokeCap.Round
                    )
                }
                else -> Unit
            }
        }
        Direction.UP -> {
            // Back of the head fully covered in hair.
            drawOval(
                brush = p.hairBrush,
                topLeft = Offset(cx - rx * 1.06f, cy - ry * 1.10f),
                size = Size(rx * 2.12f, ry * 2.20f)
            )
            // Sheen arc toward the light.
            drawArc(
                color = p.hair.highlight.copy(alpha = 0.6f),
                startAngle = 200f,
                sweepAngle = 50f,
                useCenter = false,
                topLeft = Offset(cx - rx * 0.88f, cy - ry * 0.92f),
                size = Size(rx * 1.76f, ry * 1.76f),
                style = Stroke(w * 0.02f, cap = StrokeCap.Round)
            )
            drawAmbientOcclusion(Offset(cx, cy + ry * 1.05f), rx * 0.5f, h * 0.015f, 0.20f)
            when (p.hairStyle) {
                HairStyle.LONG -> {
                    val fallTl = Offset(cx - rx * 0.72f, cy + ry * 0.55f)
                    drawRoundRect(
                        brush = p.hairBrush,
                        topLeft = fallTl,
                        size = Size(rx * 1.44f, h * 0.28f),
                        cornerRadius = CornerRadius(w * 0.06f)
                    )
                    drawLine(
                        color = p.hair.dark.copy(alpha = 0.5f),
                        start = Offset(cx, cy + ry * 0.7f),
                        end = Offset(cx, cy + ry * 0.55f + h * 0.24f),
                        strokeWidth = w * 0.009f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = p.hair.highlight.copy(alpha = 0.5f),
                        start = Offset(cx - rx * 0.40f, cy + ry * 0.75f),
                        end = Offset(cx - rx * 0.40f, cy + ry * 0.55f + h * 0.22f),
                        strokeWidth = w * 0.010f,
                        cap = StrokeCap.Round
                    )
                }
                HairStyle.BUN -> drawBun(p, Offset(cx, cy - ry * 1.18f))
                HairStyle.SPIKY -> drawSpikes(p, cx)
                HairStyle.BOB -> {
                    var s = -1
                    while (s <= 1) {
                        drawRoundRect(
                            brush = p.hairBrush,
                            topLeft = Offset(cx + s * rx * 1.10f - w * 0.0525f, cy - ry * 0.45f),
                            size = Size(w * 0.105f, ry * 1.30f),
                            cornerRadius = CornerRadius(w * 0.05f)
                        )
                        s += 2
                    }
                }
                else -> Unit
            }
        }
        else -> {
            val s = p.facingSign
            if (p.hairStyle == HairStyle.LONG) {
                // Fall of hair down the back.
                val backCx = cx - s * rx * 0.95f
                drawRoundRect(
                    brush = p.hairBrush,
                    topLeft = Offset(backCx - w * 0.06f, cy - ry * 0.2f),
                    size = Size(w * 0.12f, h * 0.38f),
                    cornerRadius = CornerRadius(w * 0.05f)
                )
                drawLine(
                    color = p.hair.highlight.copy(alpha = 0.5f),
                    start = Offset(backCx - s * w * 0.02f, cy + ry * 0.2f),
                    end = Offset(backCx - s * w * 0.02f, cy + ry * 1.2f),
                    strokeWidth = w * 0.009f,
                    cap = StrokeCap.Round
                )
            }
            // Profile hair mass covering the top and back of the head.
            val startAngle = if (p.direction == Direction.LEFT) 210f else 120f
            drawArc(
                brush = p.hairBrush,
                startAngle = startAngle,
                sweepAngle = 210f,
                useCenter = true,
                topLeft = Offset(cx - rx * 1.10f, cy - ry * 1.10f),
                size = Size(rx * 2.20f, ry * 2.18f)
            )
            // Sheen toward the light.
            drawArc(
                color = p.hair.highlight.copy(alpha = 0.6f),
                startAngle = 230f,
                sweepAngle = 45f,
                useCenter = false,
                topLeft = Offset(cx - rx * 0.86f, cy - ry * 0.90f),
                size = Size(rx * 1.72f, ry * 1.72f),
                style = Stroke(w * 0.018f, cap = StrokeCap.Round)
            )
            // Front tuft over the forehead.
            drawCircle(
                brush = p.hairBrush,
                radius = w * 0.048f,
                center = Offset(cx + s * rx * 0.60f, cy - ry * 0.80f)
            )
            // Ear sits in front of the hair.
            val earC = Offset(cx - s * rx * 0.25f, cy + ry * 0.10f)
            drawCircle(color = p.skin.base, radius = w * 0.036f, center = earC)
            drawCircle(color = p.skin.dark.copy(alpha = 0.45f), radius = w * 0.016f, center = earC)
            when (p.hairStyle) {
                HairStyle.SPIKY -> drawSpikes(p, cx - s * rx * 0.12f)
                HairStyle.BUN -> drawBun(p, Offset(cx - s * rx * 0.72f, cy - ry * 0.88f))
                HairStyle.BOB -> {
                    drawRoundRect(
                        brush = p.hairBrush,
                        topLeft = Offset(cx - s * rx * 1.05f - w * 0.05f, cy - ry * 0.45f),
                        size = Size(w * 0.10f, ry * 1.25f),
                        cornerRadius = CornerRadius(w * 0.05f)
                    )
                }
                else -> Unit
            }
        }
    }
}

private fun DrawScope.drawHeadAccessories(p: CharacterPaint) {
    val w = p.w
    val h = p.h
    val rx = p.headRx
    val ry = p.headRy
    val cx = p.headCx
    val cy = p.headCy
    if (SpriteAccessory.CAP in p.accessories) {
        val capBrush = sphereBrush(Offset(cx, cy - ry * 0.9f), rx * 1.15f, p.accent)
        if (!p.side) {
            drawArc(
                brush = capBrush,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - rx * 1.12f, cy - ry * 1.18f),
                size = Size(rx * 2.24f, ry * 1.45f)
            )
            if (p.direction == Direction.DOWN) {
                drawOval(
                    color = p.accent.shade,
                    topLeft = Offset(cx - rx * 0.85f, cy - ry * 0.56f),
                    size = Size(rx * 1.70f, h * 0.045f)
                )
                drawAmbientOcclusion(Offset(cx, cy - ry * 0.38f), rx * 0.65f, h * 0.012f, 0.20f)
            } else {
                drawRoundRect(
                    color = p.accent.dark,
                    topLeft = Offset(cx - rx * 0.45f, cy - ry * 0.52f),
                    size = Size(rx * 0.90f, h * 0.024f),
                    cornerRadius = CornerRadius(w * 0.01f)
                )
            }
        } else {
            drawArc(
                brush = capBrush,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(cx - rx * 1.10f, cy - ry * 1.18f),
                size = Size(rx * 2.20f, ry * 1.45f)
            )
            val brimW = w * 0.20f
            val brimY = cy - ry * 0.58f
            val brimX = if (p.facingSign > 0f) cx + rx * 0.35f else cx - rx * 0.35f - brimW
            drawRoundRect(
                color = p.accent.shade,
                topLeft = Offset(brimX, brimY),
                size = Size(brimW, h * 0.035f),
                cornerRadius = CornerRadius(w * 0.015f)
            )
        }
        drawCircle(color = p.accent.dark, radius = w * 0.014f, center = Offset(cx, cy - ry * 1.16f))
        drawSoftSpecular(Offset(cx - rx * 0.45f, cy - ry * 0.95f), rx * 0.30f, 0.45f)
    }
    if (SpriteAccessory.BEANIE in p.accessories) {
        val beanieBrush = sphereBrush(Offset(cx, cy - ry * 0.85f), rx * 1.15f, p.accent)
        drawArc(
            brush = beanieBrush,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - rx * 1.10f, cy - ry * 1.14f),
            size = Size(rx * 2.20f, ry * 1.50f)
        )
        val bandTl = Offset(cx - rx * 1.06f, cy - ry * 0.50f)
        val bandSz = Size(rx * 2.12f, h * 0.05f)
        drawRoundRect(
            brush = fabricBrush(bandTl, bandSz, p.accent),
            topLeft = bandTl,
            size = bandSz,
            cornerRadius = CornerRadius(w * 0.02f)
        )
        drawAmbientOcclusion(Offset(cx, cy - ry * 0.28f), rx * 0.7f, h * 0.012f, 0.18f)
        drawSoftSpecular(Offset(cx - rx * 0.42f, cy - ry * 0.92f), rx * 0.28f, 0.40f)
    }
    if (SpriteAccessory.CHEF_HAT in p.accessories) {
        val hatCx = cx - p.facingSign * rx * 0.08f
        val bandY = cy - ry * 0.92f
        val pr = w * 0.105f
        val leftPuff = Offset(hatCx - rx * 0.55f, bandY - h * 0.035f)
        val rightPuff = Offset(hatCx + rx * 0.55f, bandY - h * 0.035f)
        val midPuff = Offset(hatCx, bandY - h * 0.065f)
        drawCircle(brush = sphereBrush(leftPuff, pr, p.accent), radius = pr, center = leftPuff)
        drawCircle(brush = sphereBrush(rightPuff, pr, p.accent), radius = pr, center = rightPuff)
        drawCircle(brush = sphereBrush(midPuff, pr * 1.12f, p.accent), radius = pr * 1.12f, center = midPuff)
        val bandTl = Offset(hatCx - rx * 0.80f, bandY)
        val bandSz = Size(rx * 1.60f, h * 0.055f)
        drawRoundRect(
            brush = fabricBrush(bandTl, bandSz, p.accent),
            topLeft = bandTl,
            size = bandSz,
            cornerRadius = CornerRadius(w * 0.015f)
        )
        drawAmbientOcclusion(Offset(hatCx, bandY + h * 0.06f), rx * 0.6f, h * 0.012f, 0.18f)
        drawSoftSpecular(Offset(midPuff.x - pr * 0.35f, midPuff.y - pr * 0.40f), pr * 0.50f, 0.45f)
    }
    if (SpriteAccessory.GLASSES in p.accessories && p.direction != Direction.UP) {
        if (!p.side) {
            var s = -1
            while (s <= 1) {
                val ex = cx + s * w * 0.095f
                val ey = cy + h * 0.005f
                drawCircle(
                    color = FrameDark,
                    radius = w * 0.058f,
                    center = Offset(ex, ey),
                    style = Stroke(w * 0.012f)
                )
                if (p.highDetail) {
                    drawLine(
                        color = Color.White.copy(alpha = 0.5f),
                        start = Offset(ex - w * 0.030f, ey - h * 0.018f),
                        end = Offset(ex - w * 0.010f, ey - h * 0.038f),
                        strokeWidth = w * 0.008f,
                        cap = StrokeCap.Round
                    )
                }
                // Temple arm back toward the ear.
                drawLine(
                    color = FrameDark,
                    start = Offset(ex + s * w * 0.058f, ey),
                    end = Offset(cx + s * rx * 0.98f, ey - h * 0.012f),
                    strokeWidth = w * 0.008f,
                    cap = StrokeCap.Round
                )
                s += 2
            }
            // Bridge.
            drawLine(
                color = FrameDark,
                start = Offset(cx - w * 0.037f, cy + h * 0.005f),
                end = Offset(cx + w * 0.037f, cy + h * 0.005f),
                strokeWidth = w * 0.010f,
                cap = StrokeCap.Round
            )
        } else {
            val ex = cx + p.facingSign * w * 0.105f
            val ey = cy + h * 0.002f
            drawCircle(
                color = FrameDark,
                radius = w * 0.050f,
                center = Offset(ex, ey),
                style = Stroke(w * 0.012f)
            )
            drawLine(
                color = FrameDark,
                start = Offset(ex - p.facingSign * w * 0.050f, ey),
                end = Offset(cx - p.facingSign * rx * 0.30f, ey - h * 0.012f),
                strokeWidth = w * 0.008f,
                cap = StrokeCap.Round
            )
        }
    }
}

// endregion
