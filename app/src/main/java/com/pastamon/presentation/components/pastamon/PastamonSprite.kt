package com.pastamon.presentation.components.pastamon

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pastamon.domain.model.pastamon.PastamonSpecies
import com.pastamon.domain.model.pastamon.PastamonType
import kotlin.math.*
import kotlin.random.Random

/**
 * Generates a unique procedural sprite for each Pastamon species.
 * Uses the species ID as a seed to ensure consistent generation.
 *
 * Rendering follows the shared "soft 3D" style guide (see SpriteShading.kt):
 * top-left key light, gradient-shaded volumes, speculars, ambient occlusion,
 * contact shadows and warm rim light instead of flat fills and hard outlines.
 */
@Composable
fun PastamonSprite(
    species: PastamonSpecies,
    modifier: Modifier = Modifier,
    size: Dp = 128.dp,
    isAnimated: Boolean = true,
    isBattleSprite: Boolean = false,
    isShiny: Boolean = false
) {
    val primaryType = species.types.firstOrNull() ?: PastamonType.WHEAT
    val secondaryType = species.types.getOrNull(1)

    // Use species ID as random seed for consistent generation
    val seed = species.id
    val random = remember(seed) { Random(seed) }

    // Animation values
    val infiniteTransition = rememberInfiniteTransition(label = "sprite_anim")

    val breathingScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing"
    )

    val bobOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bobbing"
    )

    val effectRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "effect_rotation"
    )

    val currentScale = if (isAnimated) breathingScale else 1f
    val currentBob = if (isAnimated) bobOffset else 0f

    // Get colors for this Pastamon
    val colors = remember(primaryType, secondaryType, isShiny) {
        getPastamonColors(primaryType, secondaryType, isShiny)
    }

    // Generate shape parameters based on species
    val shapeParams = remember(seed) {
        generateShapeParams(seed, species.category.ordinal, random)
    }

    Box(
        modifier = modifier
            .size(size)
            .offset(y = (-currentBob).dp)
            .scale(currentScale),
        contentAlignment = Alignment.Center
    ) {
        // Background effect layer (for fire, electric, etc.)
        if (isAnimated) {
            TypeEffectBackground(
                primaryType = primaryType,
                effectRotation = effectRotation,
                size = size
            )
        }

        // Main body
        Canvas(
            modifier = Modifier.size(size * 0.8f)
        ) {
            drawPastamonBody(
                colors = colors,
                shapeParams = shapeParams,
                species = species,
                isBattleSprite = isBattleSprite
            )
        }

        // Eyes
        PastamonEyes(
            species = species,
            colors = colors,
            size = size * 0.8f,
            shapeParams = shapeParams
        )

        // Type-specific decorations
        TypeDecorations(
            primaryType = primaryType,
            secondaryType = secondaryType,
            size = size,
            effectRotation = effectRotation,
            isAnimated = isAnimated
        )
    }
}

/**
 * Colors for a Pastamon based on its types
 */
data class PastamonColors(
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val outline: Color,
    val eyeColor: Color
)

/**
 * Shape parameters generated from species ID
 */
data class ShapeParams(
    val bodyShape: BodyShape,
    val bodyRoundness: Float,
    val bodyWidth: Float,
    val bodyHeight: Float,
    val hasArms: Boolean,
    val hasLegs: Boolean,
    val hasTail: Boolean,
    val hasWings: Boolean,
    val numSpikes: Int,
    val decorationStyle: Int,
    // Face/detail variation (per-species, seed-driven)
    val eyeScale: Float,
    val eyeSpacingScale: Float,
    val expression: Int,
    val pupilScale: Float,
    val detailDensity: Float
)

enum class BodyShape {
    ROUND,      // Circular body (Macaroodle, etc.)
    OVAL,       // Elongated (Spaghetti line)
    SQUARE,     // Blocky (Lasagna)
    STAR,       // Star-shaped (special)
    SPIRAL,     // Spiral pattern (Fusilli)
    TUBE,       // Tube-shaped (Rigatoni, Penne)
    LAYERED,    // Stacked layers (Lasagna)
    DUMPLING    // Round and puffy (Gnocchi, Ravioli)
}

private fun getPastamonColors(
    primaryType: PastamonType,
    secondaryType: PastamonType?,
    isShiny: Boolean
): PastamonColors {
    val baseColors = getTypeColors(primaryType)
    val secondaryColors = secondaryType?.let { getTypeColors(it) }

    return if (isShiny) {
        // Shiny versions have inverted/shifted hues
        PastamonColors(
            primary = shiftHue(baseColors.first, 180f),
            secondary = secondaryColors?.first ?: shiftHue(baseColors.second, 180f),
            accent = shiftHue(baseColors.third, 90f),
            outline = Color(0xFF2D2D2D),
            eyeColor = Color(0xFFFF6B6B)
        )
    } else {
        PastamonColors(
            primary = baseColors.first,
            secondary = secondaryColors?.first ?: baseColors.second,
            accent = baseColors.third,
            outline = Color(0xFF3D3D3D),
            eyeColor = Color(0xFF1A1A1A)
        )
    }
}

private fun getTypeColors(type: PastamonType): Triple<Color, Color, Color> {
    return when (type) {
        PastamonType.WHEAT -> Triple(
            Color(0xFFF5DEB3), // Wheat
            Color(0xFFDEB887), // Burlywood
            Color(0xFFD2691E)  // Chocolate accent
        )
        PastamonType.CHEESE -> Triple(
            Color(0xFFFFD700), // Gold
            Color(0xFFFFA500), // Orange
            Color(0xFFFFE4B5)  // Moccasin
        )
        PastamonType.MEAT -> Triple(
            Color(0xFFCD5C5C), // Indian Red
            Color(0xFF8B4513), // Saddle Brown
            Color(0xFFBC8F8F)  // Rosy Brown
        )
        PastamonType.TOMATO -> Triple(
            Color(0xFFFF6347), // Tomato
            Color(0xFFDC143C), // Crimson
            Color(0xFFFF7F50)  // Coral
        )
        PastamonType.CREAM -> Triple(
            Color(0xFFFFFDD0), // Cream
            Color(0xFFFFF8DC), // Cornsilk
            Color(0xFFFFEBCD)  // Blanched Almond
        )
        PastamonType.HERB -> Triple(
            Color(0xFF228B22), // Forest Green
            Color(0xFF32CD32), // Lime Green
            Color(0xFF90EE90)  // Light Green
        )
        PastamonType.VEGETABLE -> Triple(
            Color(0xFF3CB371), // Medium Sea Green
            Color(0xFF2E8B57), // Sea Green
            Color(0xFF98FB98)  // Pale Green
        )
        PastamonType.EGG -> Triple(
            Color(0xFFFFFACD), // Lemon Chiffon
            Color(0xFFFFE4B5), // Moccasin
            Color(0xFFFFD700)  // Gold yolk
        )
        PastamonType.POTATO -> Triple(
            Color(0xFFDEB887), // Burlywood
            Color(0xFFD2B48C), // Tan
            Color(0xFFF5DEB3)  // Wheat
        )
        PastamonType.FIRE -> Triple(
            Color(0xFFFF4500), // Orange Red
            Color(0xFFFF8C00), // Dark Orange
            Color(0xFFFFD700)  // Gold
        )
        PastamonType.ICE -> Triple(
            Color(0xFFADD8E6), // Light Blue
            Color(0xFF87CEEB), // Sky Blue
            Color(0xFFE0FFFF)  // Light Cyan
        )
        PastamonType.ELECTRIC -> Triple(
            Color(0xFFFFFF00), // Yellow
            Color(0xFFFFD700), // Gold
            Color(0xFFFFA500)  // Orange
        )
        PastamonType.DARK -> Triple(
            Color(0xFF2F2F4F), // Dark Slate
            Color(0xFF483D8B), // Dark Slate Blue
            Color(0xFF6A5ACD)  // Slate Blue
        )
        PastamonType.LIGHT -> Triple(
            Color(0xFFFFFAFA), // Snow
            Color(0xFFFFF8DC), // Cornsilk
            Color(0xFFFFD700)  // Gold
        )
        PastamonType.PSYCHIC -> Triple(
            Color(0xFFDA70D6), // Orchid
            Color(0xFFBA55D3), // Medium Orchid
            Color(0xFFEE82EE)  // Violet
        )
        PastamonType.STEEL -> Triple(
            Color(0xFFB0C4DE), // Light Steel Blue
            Color(0xFF708090), // Slate Gray
            Color(0xFFC0C0C0)  // Silver
        )
        PastamonType.AIR -> Triple(
            Color(0xFFE6E6FA), // Lavender
            Color(0xFFB0E0E6), // Powder Blue
            Color(0xFFF0F8FF)  // Alice Blue
        )
        PastamonType.WATER -> Triple(
            Color(0xFF4169E1), // Royal Blue
            Color(0xFF1E90FF), // Dodger Blue
            Color(0xFF87CEEB)  // Sky Blue
        )
        PastamonType.RICE -> Triple(
            Color(0xFFFFFAF0), // Floral White
            Color(0xFFF5F5DC), // Beige
            Color(0xFFFFE4C4)  // Bisque
        )
        PastamonType.PASTRY -> Triple(
            Color(0xFFFFE4C4), // Bisque
            Color(0xFFDEB887), // Burlywood
            Color(0xFFD2691E)  // Chocolate
        )
        PastamonType.BUG -> Triple(
            Color(0xFF9ACD32), // Yellow Green
            Color(0xFF6B8E23), // Olive Drab
            Color(0xFF556B2F)  // Dark Olive Green
        )
    }
}

private fun shiftHue(color: Color, degrees: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(color.toArgb(), hsv)
    hsv[0] = (hsv[0] + degrees) % 360f
    hsv[1] = (hsv[1] * 1.2f).coerceIn(0f, 1f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}

private fun generateShapeParams(seed: Int, categoryOrdinal: Int, random: Random): ShapeParams {
    // Use seed to determine body shape
    val bodyShape = when {
        seed % 10 == 0 -> BodyShape.STAR
        seed % 7 == 0 -> BodyShape.SPIRAL
        seed % 5 == 0 -> BodyShape.TUBE
        seed % 4 == 0 -> BodyShape.LAYERED
        seed % 3 == 0 -> BodyShape.DUMPLING
        seed % 2 == 0 -> BodyShape.OVAL
        else -> BodyShape.ROUND
    }

    // Legendary/Mythical have more elaborate shapes
    val isSpecial = categoryOrdinal >= 2

    // NOTE: existing random draws must stay in this order so the 108 species
    // keep their established silhouettes; new face params are drawn after.
    return ShapeParams(
        bodyShape = bodyShape,
        bodyRoundness = 0.3f + random.nextFloat() * 0.5f,
        bodyWidth = 0.6f + random.nextFloat() * 0.3f,
        bodyHeight = 0.5f + random.nextFloat() * 0.4f,
        hasArms = random.nextBoolean() || isSpecial,
        hasLegs = random.nextFloat() > 0.3f,
        hasTail = random.nextFloat() > 0.5f,
        hasWings = isSpecial || random.nextFloat() > 0.8f,
        numSpikes = if (isSpecial) random.nextInt(3, 8) else random.nextInt(0, 4),
        decorationStyle = seed % 5,
        eyeScale = 0.8f + random.nextFloat() * 0.5f,
        eyeSpacingScale = 0.85f + random.nextFloat() * 0.4f,
        expression = random.nextInt(0, 4),
        pupilScale = 0.5f + random.nextFloat() * 0.25f,
        detailDensity = 0.5f + random.nextFloat() * 0.5f
    )
}

private fun DrawScope.drawPastamonBody(
    colors: PastamonColors,
    shapeParams: ShapeParams,
    species: PastamonSpecies,
    isBattleSprite: Boolean
) {
    val centerX = size.width / 2
    val centerY = size.height / 2
    val baseRadius = minOf(size.width, size.height) * 0.35f
    val seed = species.id

    val primaryRamp = rampOf(colors.primary)
    val secondaryRamp = rampOf(colors.secondary)
    val accentRamp = rampOf(colors.accent)

    // Soft contact shadow grounding the creature
    drawContactShadow(Offset(centerX, centerY + baseRadius * 0.95f), baseRadius * 0.95f)

    // Appendages that sit behind the body
    if (shapeParams.numSpikes > 0) {
        drawSpikes(centerX, centerY, baseRadius, accentRamp, shapeParams.numSpikes)
    }
    if (shapeParams.hasWings) {
        drawWings(centerX, centerY, baseRadius, accentRamp)
    }
    if (shapeParams.hasTail) {
        drawTail(centerX, centerY, baseRadius, secondaryRamp, accentRamp, seed)
    }

    // Draw body based on shape type
    when (shapeParams.bodyShape) {
        BodyShape.ROUND -> drawRoundBody(centerX, centerY, baseRadius, shapeParams, primaryRamp, seed)
        BodyShape.OVAL -> drawOvalBody(centerX, centerY, baseRadius, shapeParams, primaryRamp)
        BodyShape.SQUARE -> drawSquareBody(centerX, centerY, baseRadius, shapeParams, primaryRamp, secondaryRamp)
        BodyShape.STAR -> drawStarBody(centerX, centerY, baseRadius, shapeParams, primaryRamp, secondaryRamp)
        BodyShape.SPIRAL -> drawSpiralBody(centerX, centerY, baseRadius, shapeParams, primaryRamp)
        BodyShape.TUBE -> drawTubeBody(centerX, centerY, baseRadius, shapeParams, primaryRamp)
        BodyShape.LAYERED -> drawLayeredBody(centerX, centerY, baseRadius, primaryRamp, secondaryRamp, accentRamp, seed)
        BodyShape.DUMPLING -> drawDumplingBody(centerX, centerY, baseRadius, shapeParams, primaryRamp, secondaryRamp, seed)
    }

    // Appendages in front of the body, each with AO at the joint
    if (shapeParams.hasLegs) {
        drawLegs(centerX, centerY, baseRadius, secondaryRamp)
    }
    if (shapeParams.hasArms) {
        drawArms(centerX, centerY, baseRadius, secondaryRamp)
    }
}

/**
 * ROUND: a plump dumpling sphere with soft dough folds near the crown
 * and a dusting of flour specks on the lit side.
 */
private fun DrawScope.drawRoundBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    params: ShapeParams,
    ramp: ColorRamp,
    seed: Int
) {
    drawShadedCircle(Offset(centerX, centerY), radius, ramp)

    // Dumpling folds: embossed creases radiating over the upper body
    val foldCount = 2 + (seed % 3)
    for (i in 0 until foldCount) {
        val t = (i + 0.5f) / foldCount
        val ang = (PI * (0.30 + 0.40 * t)).toFloat()
        val inner = Offset(centerX + cos(ang) * radius * 0.18f, centerY - sin(ang) * radius * 0.10f)
        val outer = Offset(centerX + cos(ang) * radius * 0.70f, centerY - sin(ang) * radius * 0.62f)
        val ctrlX = (inner.x + outer.x) / 2f + radius * 0.08f * cos(ang + 1.2f)
        val ctrlY = (inner.y + outer.y) / 2f - radius * 0.06f
        val fold = Path().apply {
            moveTo(inner.x, inner.y)
            quadraticBezierTo(ctrlX, ctrlY, outer.x, outer.y)
        }
        drawPath(fold, color = ramp.shade.copy(alpha = 0.50f), style = Stroke(width = radius * 0.045f, cap = StrokeCap.Round))
        translate(radius * 0.03f, radius * 0.035f) {
            drawPath(fold, color = ramp.highlight.copy(alpha = 0.35f), style = Stroke(width = radius * 0.030f, cap = StrokeCap.Round))
        }
    }

    drawFlourDust(
        Offset(centerX, centerY),
        radius, radius,
        seed,
        (10 * params.detailDensity).roundToInt()
    )

    drawSpecular(Offset(centerX - radius * 0.38f, centerY - radius * 0.42f), radius * 0.28f, radius * 0.16f)
    drawGlint(Offset(centerX - radius * 0.50f, centerY - radius * 0.55f), radius * 0.05f)
    drawRimArc(Offset(centerX, centerY), radius, radius)
    drawAO(Offset(centerX, centerY + radius * 0.28f), radius * 0.30f, radius * 0.10f, alpha = 0.10f)
}

/**
 * OVAL: an elongated fresh-pasta body with subtle horizontal sheen bands,
 * like a glossy egg noodle.
 */
private fun DrawScope.drawOvalBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    params: ShapeParams,
    ramp: ColorRamp
) {
    val width = radius * 2 * params.bodyWidth
    val height = radius * 2.5f * params.bodyHeight
    val center = Offset(centerX, centerY)

    drawShadedOval(center, width, height, ramp)

    // Subtle sheen bands across the body (clipped to the silhouette)
    val bodyClip = Path().apply {
        addOval(Rect(centerX - width / 2, centerY - height / 2, centerX + width / 2, centerY + height / 2))
    }
    clipPath(bodyClip) {
        for (i in 0 until 3) {
            val bandY = centerY - height * 0.28f + i * height * 0.24f
            drawOval(
                color = ramp.highlight.copy(alpha = 0.13f),
                topLeft = Offset(centerX - width * 0.6f, bandY),
                size = Size(width * 1.2f, height * 0.08f)
            )
        }
    }

    drawSpecular(Offset(centerX - width * 0.22f, centerY - height * 0.28f), width * 0.18f, height * 0.10f)
    drawGlint(Offset(centerX - width * 0.28f, centerY - height * 0.34f), radius * 0.045f)
    drawRimArc(center, width / 2, height / 2)
    drawAO(Offset(centerX, centerY + height * 0.10f), width * 0.28f, height * 0.05f, alpha = 0.10f)
}

/**
 * SQUARE: a ravioli pillow — puffed shaded center, frilled crimped border
 * with stitch marks pressed around the edge.
 */
private fun DrawScope.drawSquareBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    params: ShapeParams,
    ramp: ColorRamp,
    frillRamp: ColorRamp
) {
    val side = radius * 1.8f
    val cornerRadius = side * params.bodyRoundness * 0.3f

    // Crimped frill border (slightly larger, in the secondary color)
    drawShadedRoundRect(
        topLeft = Offset(centerX - side * 0.56f, centerY - side * 0.56f),
        size = Size(side * 1.12f, side * 1.12f),
        cornerRadius = CornerRadius(cornerRadius + side * 0.05f),
        ramp = frillRamp
    )

    // Stitch marks pressed across the frill on all four edges
    val stitchColor = frillRamp.dark.copy(alpha = 0.45f)
    val stitchCount = (5 * params.detailDensity).roundToInt().coerceAtLeast(3)
    val stitchWidth = side * 0.022f
    for (i in 0 until stitchCount) {
        val t = -0.32f + 0.64f * i / (stitchCount - 1).coerceAtLeast(1)
        val p = side * t
        drawLine(stitchColor, Offset(centerX + p, centerY - side * 0.555f), Offset(centerX + p, centerY - side * 0.46f), strokeWidth = stitchWidth, cap = StrokeCap.Round)
        drawLine(stitchColor, Offset(centerX + p, centerY + side * 0.46f), Offset(centerX + p, centerY + side * 0.555f), strokeWidth = stitchWidth, cap = StrokeCap.Round)
        drawLine(stitchColor, Offset(centerX - side * 0.555f, centerY + p), Offset(centerX - side * 0.46f, centerY + p), strokeWidth = stitchWidth, cap = StrokeCap.Round)
        drawLine(stitchColor, Offset(centerX + side * 0.46f, centerY + p), Offset(centerX + side * 0.555f, centerY + p), strokeWidth = stitchWidth, cap = StrokeCap.Round)
    }

    // Puffed filling pillow
    val inner = side * 0.88f
    drawShadedRoundRect(
        topLeft = Offset(centerX - inner / 2, centerY - inner / 2),
        size = Size(inner, inner),
        cornerRadius = CornerRadius(cornerRadius),
        ramp = ramp
    )

    // AO crease where the pillow meets the frill
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.15f),
        topLeft = Offset(centerX - inner / 2, centerY - inner / 2),
        size = Size(inner, inner),
        cornerRadius = CornerRadius(cornerRadius),
        style = Stroke(width = side * 0.03f)
    )

    // Central filling bump catching the light
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(ramp.light.copy(alpha = 0.45f), ramp.light.copy(alpha = 0f)),
            center = Offset(centerX - side * 0.08f, centerY - side * 0.10f),
            radius = side * 0.34f
        ),
        radius = side * 0.34f,
        center = Offset(centerX - side * 0.08f, centerY - side * 0.10f)
    )

    drawSpecular(Offset(centerX - side * 0.20f, centerY - side * 0.22f), side * 0.16f, side * 0.10f)
    drawGlint(Offset(centerX - side * 0.28f, centerY - side * 0.30f), radius * 0.045f)
    drawRimArc(Offset(centerX, centerY), side * 0.52f, side * 0.52f, startAngle = 25f, sweepAngle = 55f)
}

/**
 * STAR: a farfalle (bow-tie) star — shaded lobes, pinch creases radiating
 * from a tightly gathered central knot.
 */
private fun DrawScope.drawStarBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    params: ShapeParams,
    ramp: ColorRamp,
    knotRamp: ColorRamp
) {
    val points = 5
    val path = Path()

    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) radius else radius * 0.5f
        val angle = Math.PI * i / points - Math.PI / 2
        val x = centerX + (r * cos(angle)).toFloat()
        val y = centerY + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()

    drawShadedPath(path, ramp)

    // Farfalle pinch creases radiating from the center to each valley
    for (i in 0 until points) {
        val angle = Math.PI * (2 * i + 1) / points - Math.PI / 2
        val end = Offset(
            centerX + (radius * 0.46f * cos(angle)).toFloat(),
            centerY + (radius * 0.46f * sin(angle)).toFloat()
        )
        drawLine(
            color = ramp.shade.copy(alpha = 0.45f),
            start = Offset(centerX, centerY),
            end = end,
            strokeWidth = radius * 0.035f,
            cap = StrokeCap.Round
        )
    }

    // Gathered central knot with AO where it pinches the lobes
    drawShadedOval(Offset(centerX, centerY), radius * 0.34f, radius * 0.46f, knotRamp)
    drawAO(Offset(centerX - radius * 0.24f, centerY), radius * 0.10f, radius * 0.30f)
    drawAO(Offset(centerX + radius * 0.24f, centerY), radius * 0.10f, radius * 0.30f)

    drawSpecular(Offset(centerX - radius * 0.32f, centerY - radius * 0.38f), radius * 0.20f, radius * 0.12f)
    drawGlint(Offset(centerX - radius * 0.16f, centerY - radius * 0.30f), radius * 0.045f)
    drawRimArc(Offset(centerX, centerY), radius * 0.9f, radius * 0.9f, startAngle = 20f, sweepAngle = 60f)
}

/**
 * SPIRAL: a fusilli coil rendered as a lit cylinder — dark groove under-pass,
 * gradient body, highlight ridge toward the light and alternating ridge ticks.
 */
private fun DrawScope.drawSpiralBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    params: ShapeParams,
    ramp: ColorRamp
) {
    val points = ArrayList<Offset>(96)
    var r = radius * 0.2f
    var angle = 0f
    while (r < radius) {
        points.add(Offset(centerX + r * cos(angle), centerY + r * sin(angle)))
        angle += 0.3f
        r += 2f
    }
    if (points.size < 2) return

    val path = Path().apply {
        moveTo(centerX, centerY)
        for (p in points) lineTo(p.x, p.y)
    }

    // Groove shadow pass
    drawPath(
        path = path,
        color = ramp.dark,
        style = Stroke(width = radius * 0.36f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Lit coil body
    drawPath(
        path = path,
        brush = Brush.radialGradient(
            *rampStops(ramp),
            center = Offset(centerX + radius * LightDir.x, centerY + radius * LightDir.y),
            radius = radius * 2.1f
        ),
        style = Stroke(width = radius * 0.28f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Highlight ridge offset toward the light
    translate(-radius * 0.05f, -radius * 0.05f) {
        drawPath(
            path = path,
            color = ramp.highlight.copy(alpha = 0.40f),
            style = Stroke(width = radius * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    // Alternating light/dark ridge ticks across the coil
    var i = 4
    while (i < points.size - 1) {
        val dir = points[i + 1] - points[i - 1]
        val len = sqrt(dir.x * dir.x + dir.y * dir.y)
        if (len > 0.01f) {
            val n = Offset(-dir.y / len, dir.x / len) * (radius * 0.12f)
            drawLine(
                color = ramp.dark.copy(alpha = 0.30f),
                start = points[i] - n,
                end = points[i] + n,
                strokeWidth = radius * 0.028f,
                cap = StrokeCap.Round
            )
            if (i + 2 < points.size) {
                drawLine(
                    color = ramp.highlight.copy(alpha = 0.30f),
                    start = points[i + 2] - n,
                    end = points[i + 2] + n,
                    strokeWidth = radius * 0.028f,
                    cap = StrokeCap.Round
                )
            }
        }
        i += 5
    }

    drawGlint(Offset(centerX - radius * 0.45f, centerY - radius * 0.50f), radius * 0.05f)
    drawRimArc(Offset(centerX, centerY), radius * 0.96f, radius * 0.96f)
}

/**
 * TUBE: a penne cylinder — horizontal cylindrical shading, ridged striations,
 * and an elliptical top opening revealing the shadowed interior.
 */
private fun DrawScope.drawTubeBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    params: ShapeParams,
    ramp: ColorRamp
) {
    val tubeWidth = radius * 1.2f
    val tubeHeight = radius * 2f
    val topLeft = Offset(centerX - tubeWidth / 2, centerY - tubeHeight / 2)

    // Cylinder body: light band left of center, falling to dark at both edges
    drawRoundRect(
        brush = Brush.horizontalGradient(
            0.00f to ramp.dark,
            0.16f to ramp.shade,
            0.36f to ramp.highlight,
            0.55f to ramp.light,
            0.78f to ramp.base,
            1.00f to ramp.dark,
            startX = centerX - tubeWidth / 2,
            endX = centerX + tubeWidth / 2
        ),
        topLeft = topLeft,
        size = Size(tubeWidth, tubeHeight),
        cornerRadius = CornerRadius(tubeWidth / 2)
    )
    drawRoundRect(
        color = ramp.dark.copy(alpha = 0.40f),
        topLeft = topLeft,
        size = Size(tubeWidth, tubeHeight),
        cornerRadius = CornerRadius(tubeWidth / 2),
        style = Stroke(width = tubeWidth * 0.03f)
    )

    // Ridged striations running down the tube
    val ridges = (5 * params.detailDensity).roundToInt().coerceIn(3, 7)
    for (i in 0 until ridges) {
        val t = (i + 1f) / (ridges + 1f)
        val x = centerX - tubeWidth / 2 + tubeWidth * t
        val isLit = t > 0.3f && t < 0.58f
        drawLine(
            color = if (isLit) ramp.highlight.copy(alpha = 0.25f) else ramp.dark.copy(alpha = 0.22f),
            start = Offset(x, centerY - tubeHeight / 2 + tubeWidth * 0.40f),
            end = Offset(x, centerY + tubeHeight / 2 - tubeWidth * 0.28f),
            strokeWidth = tubeWidth * 0.045f,
            cap = StrokeCap.Round
        )
    }

    // Top opening: pasta wall rim + shadowed interior
    val openingY = centerY - tubeHeight / 2 + tubeWidth * 0.26f
    drawOval(
        color = ramp.light,
        topLeft = Offset(centerX - tubeWidth * 0.40f, openingY - tubeWidth * 0.16f),
        size = Size(tubeWidth * 0.80f, tubeWidth * 0.32f)
    )
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(ramp.dark.darken(0.25f), ramp.shade),
            startY = openingY - tubeWidth * 0.11f,
            endY = openingY + tubeWidth * 0.11f
        ),
        topLeft = Offset(centerX - tubeWidth * 0.29f, openingY - tubeWidth * 0.11f),
        size = Size(tubeWidth * 0.58f, tubeWidth * 0.22f)
    )
    // Inner lip catching light at the bottom of the opening
    drawArc(
        color = ramp.highlight.copy(alpha = 0.5f),
        startAngle = 20f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(centerX - tubeWidth * 0.29f, openingY - tubeWidth * 0.11f),
        size = Size(tubeWidth * 0.58f, tubeWidth * 0.22f),
        style = Stroke(width = tubeWidth * 0.03f, cap = StrokeCap.Round)
    )

    // Hint of the bottom opening
    drawOval(
        color = ramp.dark.copy(alpha = 0.50f),
        topLeft = Offset(centerX - tubeWidth * 0.33f, centerY + tubeHeight / 2 - tubeWidth * 0.22f),
        size = Size(tubeWidth * 0.66f, tubeWidth * 0.16f)
    )

    drawSpecular(
        Offset(centerX - tubeWidth * 0.18f, centerY - tubeHeight * 0.10f),
        tubeWidth * 0.10f,
        tubeHeight * 0.24f,
        rotationDeg = 0f,
        alpha = 0.35f
    )
    drawGlint(Offset(centerX - tubeWidth * 0.14f, centerY - tubeHeight * 0.28f), radius * 0.04f)
    // Rim light along the right edge
    drawLine(
        color = RimLightColor.copy(alpha = 0.25f),
        start = Offset(centerX + tubeWidth * 0.44f, centerY - tubeHeight * 0.18f),
        end = Offset(centerX + tubeWidth * 0.44f, centerY + tubeHeight * 0.30f),
        strokeWidth = tubeWidth * 0.05f,
        cap = StrokeCap.Round
    )
}

/**
 * LAYERED: a lasagna stack — shaded pasta sheets with sauce/cheese fillings
 * squeezed between them, drips running over the sheet faces.
 */
private fun DrawScope.drawLayeredBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    sheetRamp: ColorRamp,
    cheeseRamp: ColorRamp,
    sauceRamp: ColorRamp,
    seed: Int
) {
    val layers = 4
    val slotHeight = radius * 2f / layers
    val width = radius * 1.8f
    val sheetHeight = slotHeight * 0.68f

    for (i in 0 until layers) {
        val slotTop = centerY - radius + i * slotHeight
        val fillRamp = if (i % 2 == 1) sauceRamp else cheeseRamp

        // Filling squeezed between the previous sheet and this one
        if (i > 0) {
            val fillTop = slotTop - slotHeight * 0.36f
            val fillWidth = width * 0.94f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(fillRamp.light, fillRamp.base, fillRamp.shade),
                    startY = fillTop,
                    endY = fillTop + slotHeight * 0.42f
                ),
                topLeft = Offset(centerX - fillWidth / 2, fillTop),
                size = Size(fillWidth, slotHeight * 0.42f),
                cornerRadius = CornerRadius(slotHeight * 0.18f)
            )
        }

        // Pasta sheet with a hand-made wobble
        val wobble = (hash01(seed, i * 5) - 0.5f) * width * 0.06f
        drawShadedRoundRect(
            topLeft = Offset(centerX - width / 2 + wobble, slotTop),
            size = Size(width, sheetHeight),
            cornerRadius = CornerRadius(sheetHeight * 0.4f),
            ramp = sheetRamp
        )

        // Drips of filling running down over this sheet
        if (i > 0) {
            for (k in 0 until 3) {
                val dripX = centerX - width / 2 + width * (0.12f + 0.76f * hash01(seed, i * 29 + k))
                val dripH = slotHeight * (0.16f + 0.16f * hash01(seed, i * 31 + k))
                val dripW = width * 0.05f
                drawRoundRect(
                    color = fillRamp.base,
                    topLeft = Offset(dripX - dripW / 2, slotTop - slotHeight * 0.02f),
                    size = Size(dripW, dripH),
                    cornerRadius = CornerRadius(dripW / 2)
                )
            }
        }

        // AO crease under the sheet
        drawLine(
            color = Color.Black.copy(alpha = 0.15f),
            start = Offset(centerX - width * 0.42f + wobble, slotTop + sheetHeight),
            end = Offset(centerX + width * 0.42f + wobble, slotTop + sheetHeight),
            strokeWidth = sheetHeight * 0.12f,
            cap = StrokeCap.Round
        )
    }

    drawSpecular(
        Offset(centerX - width * 0.22f, centerY - radius + slotHeight * 0.25f),
        width * 0.20f,
        slotHeight * 0.15f
    )
    drawGlint(Offset(centerX - width * 0.32f, centerY - radius + slotHeight * 0.18f), radius * 0.04f)
    drawRimArc(Offset(centerX, centerY), radius, radius, startAngle = 20f, sweepAngle = 55f)
}

/**
 * DUMPLING: a puffy gnocchi/ravioli pouch with embossed pleats along the
 * crown, crimp beads on the rim and a flour-dusted lit side.
 */
private fun DrawScope.drawDumplingBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    params: ShapeParams,
    ramp: ColorRamp,
    crimpRamp: ColorRamp,
    seed: Int
) {
    val width = radius * 1.6f
    val height = radius * 1.2f
    val center = Offset(centerX, centerY)

    drawShadedOval(center, width, height, ramp)

    // Pleated crimps along the top arc
    val crimpCount = 7
    for (i in 0 until crimpCount) {
        val angle = (PI * (0.2 + 0.6 * i / (crimpCount - 1))).toFloat()
        val edge = Offset(centerX + cos(angle) * width * 0.46f, centerY - sin(angle) * height * 0.46f)
        val inner = Offset(centerX + cos(angle) * width * 0.30f, centerY - sin(angle) * height * 0.26f)
        val fold = Path().apply {
            moveTo(edge.x, edge.y)
            quadraticBezierTo(
                (edge.x + inner.x) / 2f + height * 0.02f,
                (edge.y + inner.y) / 2f,
                inner.x, inner.y
            )
        }
        drawPath(fold, color = ramp.shade.copy(alpha = 0.50f), style = Stroke(width = radius * 0.04f, cap = StrokeCap.Round))
        translate(radius * 0.025f, radius * 0.03f) {
            drawPath(fold, color = ramp.highlight.copy(alpha = 0.35f), style = Stroke(width = radius * 0.025f, cap = StrokeCap.Round))
        }
        // Crimp bead on the rim
        drawShadedCircle(edge, radius * 0.07f, crimpRamp, edgeStroke = false)
    }

    drawFlourDust(center, width * 0.5f, height * 0.5f, seed, (8 * params.detailDensity).roundToInt())

    drawSpecular(Offset(centerX - width * 0.20f, centerY - height * 0.24f), width * 0.16f, height * 0.11f)
    drawGlint(Offset(centerX - width * 0.28f, centerY - height * 0.30f), radius * 0.045f)
    drawRimArc(center, width * 0.48f, height * 0.48f)
    drawAO(Offset(centerX, centerY + height * 0.40f), width * 0.32f, height * 0.10f)
}

/** Cylinder-shaded stubby arms with rounded paws; AO at the shoulder joints. */
private fun DrawScope.drawArms(
    centerX: Float,
    centerY: Float,
    radius: Float,
    ramp: ColorRamp
) {
    val armLength = radius * 0.6f
    val armWidth = radius * 0.2f

    for (side in intArrayOf(-1, 1)) {
        val left = if (side < 0) centerX - radius - armLength else centerX + radius
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(ramp.light, ramp.base, ramp.dark),
                startY = centerY - armWidth / 2,
                endY = centerY + armWidth / 2
            ),
            topLeft = Offset(left, centerY - armWidth / 2),
            size = Size(armLength, armWidth),
            cornerRadius = CornerRadius(armWidth / 2)
        )

        // Rounded paw at the outer end
        val paw = Offset(
            if (side < 0) left + armWidth * 0.15f else left + armLength - armWidth * 0.15f,
            centerY
        )
        drawShadedCircle(paw, armWidth * 0.62f, ramp, edgeStroke = false)
        drawGlint(paw + Offset(-armWidth * 0.18f, -armWidth * 0.20f), armWidth * 0.10f, alpha = 0.6f)

        // AO where the arm meets the body
        drawAO(Offset(centerX + side * radius, centerY), armWidth * 0.55f, armWidth * 0.80f)
    }
}

/** Cylinder-shaded legs with shaded feet; AO at the hip joints. */
private fun DrawScope.drawLegs(
    centerX: Float,
    centerY: Float,
    radius: Float,
    ramp: ColorRamp
) {
    val legLength = radius * 0.5f
    val legWidth = radius * 0.25f
    val legSpacing = radius * 0.4f
    val legTop = centerY + radius * 0.6f

    for (side in intArrayOf(-1, 1)) {
        val x0 = centerX + side * legSpacing - legWidth / 2
        drawRoundRect(
            brush = Brush.horizontalGradient(
                0.00f to ramp.shade,
                0.30f to ramp.light,
                0.60f to ramp.base,
                1.00f to ramp.dark,
                startX = x0,
                endX = x0 + legWidth
            ),
            topLeft = Offset(x0, legTop),
            size = Size(legWidth, legLength),
            cornerRadius = CornerRadius(legWidth / 2)
        )

        // Shaded foot
        drawShadedOval(
            Offset(centerX + side * legSpacing, legTop + legLength - legWidth * 0.18f),
            legWidth * 1.25f,
            legWidth * 0.62f,
            ramp,
            edgeStroke = false
        )

        // AO where the leg meets the body
        drawAO(Offset(centerX + side * legSpacing, legTop + legWidth * 0.10f), legWidth * 0.70f, legWidth * 0.35f)
    }
}

/** Tapering tail rendered as a lit noodle with a shaded tip bauble. */
private fun DrawScope.drawTail(
    centerX: Float,
    centerY: Float,
    radius: Float,
    ramp: ColorRamp,
    tipRamp: ColorRamp,
    seed: Int
) {
    val tailLength = radius * 0.8f
    val flip = if (seed % 2 == 0) 1f else -1f

    val tailPath = Path()
    tailPath.moveTo(centerX + radius * 0.5f, centerY + radius * 0.3f)
    tailPath.quadraticBezierTo(
        centerX + radius + tailLength * 0.5f,
        centerY + radius * 0.5f * flip,
        centerX + radius + tailLength,
        centerY
    )

    // Shadow under-pass, then the lit noodle (light fades away from the body)
    drawPath(
        path = tailPath,
        color = ramp.dark.copy(alpha = 0.55f),
        style = Stroke(width = radius * 0.17f, cap = StrokeCap.Round)
    )
    drawPath(
        path = tailPath,
        brush = Brush.radialGradient(
            colors = listOf(ramp.light, ramp.base, ramp.shade),
            center = Offset(centerX + radius * 0.5f, centerY + radius * 0.3f),
            radius = (radius + tailLength) * 1.1f
        ),
        style = Stroke(width = radius * 0.13f, cap = StrokeCap.Round)
    )
    translate(-radius * 0.02f, -radius * 0.03f) {
        drawPath(
            path = tailPath,
            color = ramp.highlight.copy(alpha = 0.40f),
            style = Stroke(width = radius * 0.045f, cap = StrokeCap.Round)
        )
    }

    // Tip bauble
    val tip = Offset(centerX + radius + tailLength, centerY)
    drawShadedCircle(tip, radius * 0.11f, tipRamp, edgeStroke = false)
    drawGlint(tip + Offset(-radius * 0.035f, -radius * 0.04f), radius * 0.025f, alpha = 0.7f)
}

/** Translucent gradient wings with a vein and a light edge. */
private fun DrawScope.drawWings(
    centerX: Float,
    centerY: Float,
    radius: Float,
    ramp: ColorRamp
) {
    for (side in intArrayOf(-1, 1)) {
        val wingPath = Path()
        wingPath.moveTo(centerX + side * radius * 0.5f, centerY - radius * 0.3f)
        wingPath.quadraticBezierTo(
            centerX + side * radius * 1.5f,
            centerY - radius * 1.2f,
            centerX + side * radius * 0.8f,
            centerY - radius * 0.8f
        )
        wingPath.quadraticBezierTo(
            centerX + side * radius * 1.2f,
            centerY - radius * 0.5f,
            centerX + side * radius * 0.5f,
            centerY - radius * 0.3f
        )

        drawPath(
            path = wingPath,
            brush = Brush.linearGradient(
                colors = listOf(ramp.light.copy(alpha = 0.92f), ramp.shade.copy(alpha = 0.75f)),
                start = Offset(centerX + side * radius * 1.4f, centerY - radius * 1.15f),
                end = Offset(centerX + side * radius * 0.5f, centerY - radius * 0.3f)
            )
        )
        // Light leading edge
        drawPath(
            path = wingPath,
            color = ramp.highlight.copy(alpha = 0.40f),
            style = Stroke(width = radius * 0.03f)
        )
        // Single vein
        val vein = Path()
        vein.moveTo(centerX + side * radius * 0.55f, centerY - radius * 0.35f)
        vein.quadraticBezierTo(
            centerX + side * radius * 0.95f,
            centerY - radius * 0.60f,
            centerX + side * radius * 1.15f,
            centerY - radius * 0.92f
        )
        drawPath(
            path = vein,
            color = ramp.dark.copy(alpha = 0.30f),
            style = Stroke(width = radius * 0.025f, cap = StrokeCap.Round)
        )
    }
}

/** Tapered, two-tone lit spikes radiating from behind the body. */
private fun DrawScope.drawSpikes(
    centerX: Float,
    centerY: Float,
    radius: Float,
    ramp: ColorRamp,
    count: Int
) {
    for (i in 0 until count) {
        val angle = (2 * PI * i / count - PI / 2).toFloat()
        val dir = Offset(cos(angle), sin(angle))
        val normal = Offset(-dir.y, dir.x)
        val base = Offset(centerX, centerY) + dir * (radius * 0.75f)
        val tip = Offset(centerX, centerY) + dir * (radius * 1.32f)
        val halfWidth = radius * 0.085f
        val p1 = base + normal * halfWidth
        val p2 = base - normal * halfWidth

        val spikePath = Path().apply {
            moveTo(p1.x, p1.y)
            lineTo(tip.x, tip.y)
            lineTo(p2.x, p2.y)
            close()
        }

        // Lit side faces the top-left light
        val litFirst = (normal.x * LightDir.x + normal.y * LightDir.y) > 0f
        drawPath(
            path = spikePath,
            brush = Brush.linearGradient(
                colors = if (litFirst) listOf(ramp.light, ramp.dark) else listOf(ramp.dark, ramp.light),
                start = p1,
                end = p2
            )
        )
    }
}

@Composable
private fun PastamonEyes(
    species: PastamonSpecies,
    colors: PastamonColors,
    size: Dp,
    shapeParams: ShapeParams
) {
    // Near-black default eye color becomes an iris derived from the accent hue;
    // shiny Pastamon keep their distinctive red iris.
    val irisColor = remember(colors) {
        if (colors.eyeColor.luminance() < 0.05f) {
            colors.accent.darken(0.18f).shiftHsv(dSat = 0.18f)
        } else {
            colors.eyeColor
        }
    }
    val lidColor = remember(colors) { rampOf(colors.primary).shade }

    Canvas(modifier = Modifier.size(size)) {
        val s = this.size.minDimension
        val faceX = this.size.width / 2f
        val faceY = this.size.height / 2f - s * 0.05f
        val eyeRadius = s * 0.062f * shapeParams.eyeScale
        val eyeOffsetX = s * 0.135f * shapeParams.eyeSpacingScale

        for (side in intArrayOf(-1, 1)) {
            drawDetailedEye(
                center = Offset(faceX + side * eyeOffsetX, faceY),
                r = eyeRadius,
                iris = irisColor,
                lidColor = lidColor,
                expression = shapeParams.expression,
                pupilScale = shapeParams.pupilScale,
                side = side
            )
        }
    }
}

private fun DrawScope.drawDetailedEye(
    center: Offset,
    r: Float,
    iris: Color,
    lidColor: Color,
    expression: Int,
    pupilScale: Float,
    side: Int
) {
    if (r <= 0f) return

    // Sclera with soft bottom shading + thin dark rim
    drawCircle(
        brush = Brush.verticalGradient(
            colors = listOf(Color.White, Color(0xFFE2E5EE)),
            startY = center.y - r,
            endY = center.y + r
        ),
        radius = r,
        center = center
    )
    drawCircle(
        color = Color.Black.copy(alpha = 0.20f),
        radius = r,
        center = center,
        style = Stroke(width = r * 0.09f)
    )

    // Upper-lid shadow
    drawArc(
        color = Color.Black.copy(alpha = 0.18f),
        startAngle = 185f,
        sweepAngle = 170f,
        useCenter = false,
        topLeft = Offset(center.x - r * 0.82f, center.y - r * 0.82f),
        size = Size(r * 1.64f, r * 1.64f),
        style = Stroke(width = r * 0.26f, cap = StrokeCap.Round)
    )

    // Iris: radial depth + darker outer ring
    val irisR = r * (0.50f + pupilScale * 0.35f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(iris.lighten(0.28f), iris, iris.darken(0.30f)),
            center = Offset(center.x - irisR * 0.25f, center.y - irisR * 0.25f),
            radius = (irisR * 1.5f).coerceAtLeast(1f)
        ),
        radius = irisR,
        center = center
    )
    drawCircle(
        color = iris.darken(0.45f),
        radius = irisR,
        center = center,
        style = Stroke(width = irisR * 0.16f)
    )

    // Pupil
    drawCircle(
        color = Color(0xFF101010),
        radius = irisR * (0.40f + pupilScale * 0.25f),
        center = center
    )

    // Catchlights
    drawCircle(Color.White.copy(alpha = 0.95f), r * 0.22f, center + Offset(-irisR * 0.32f, -irisR * 0.38f))
    drawCircle(Color.White.copy(alpha = 0.45f), r * 0.10f, center + Offset(irisR * 0.30f, irisR * 0.26f))

    when (expression) {
        1 -> {
            // Wide sparkly eyes: extra catchlight
            drawCircle(Color.White.copy(alpha = 0.70f), r * 0.09f, center + Offset(-irisR * 0.05f, irisR * 0.45f))
        }
        2 -> {
            // Sleepy heavy lid in the body color
            val eyeClip = Path().apply {
                addOval(Rect(center.x - r, center.y - r, center.x + r, center.y + r))
            }
            clipPath(eyeClip) {
                drawRect(
                    color = lidColor,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(r * 2f, r * 0.72f)
                )
            }
            drawLine(
                color = lidColor.darken(0.20f),
                start = Offset(center.x - r * 0.95f, center.y - r * 0.28f),
                end = Offset(center.x + r * 0.95f, center.y - r * 0.28f),
                strokeWidth = r * 0.12f,
                cap = StrokeCap.Round
            )
        }
        3 -> {
            // Determined angled brow (slopes down toward the nose)
            drawLine(
                color = lidColor.darken(0.25f),
                start = Offset(center.x + side * r * 1.05f, center.y - r * 1.35f),
                end = Offset(center.x - side * r * 0.90f, center.y - r * 0.95f),
                strokeWidth = r * 0.26f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun TypeEffectBackground(
    primaryType: PastamonType,
    effectRotation: Float,
    size: Dp
) {
    when (primaryType) {
        PastamonType.FIRE -> FireEffect(effectRotation, size)
        PastamonType.ELECTRIC -> ElectricEffect(effectRotation, size)
        PastamonType.ICE -> IceEffect(effectRotation, size)
        PastamonType.PSYCHIC -> PsychicEffect(effectRotation, size)
        PastamonType.LIGHT -> LightEffect(effectRotation, size)
        PastamonType.DARK -> DarkEffect(effectRotation, size)
        else -> { /* No special effect */ }
    }
}

@Composable
private fun FireEffect(rotation: Float, size: Dp) {
    Canvas(modifier = Modifier.size(size).rotate(rotation * 0.5f)) {
        val flames = 8
        for (i in 0 until flames) {
            val angle = 2 * PI * i / flames + rotation * PI / 180
            val distance = this.size.width * 0.4f
            val x = center.x + (distance * cos(angle)).toFloat()
            val y = center.y + (distance * sin(angle)).toFloat()

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF6600).copy(alpha = 0.6f),
                        Color(0xFFFF0000).copy(alpha = 0f)
                    ),
                    center = Offset(x, y),
                    radius = this.size.width * 0.15f
                ),
                radius = this.size.width * 0.15f,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
private fun ElectricEffect(rotation: Float, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val bolts = 6
        for (i in 0 until bolts) {
            val startAngle = 2 * PI * i / bolts + (rotation * PI / 180) * 2
            val startX = center.x + (this.size.width * 0.35f * cos(startAngle)).toFloat()
            val startY = center.y + (this.size.width * 0.35f * sin(startAngle)).toFloat()

            drawCircle(
                color = Color(0xFFFFFF00).copy(alpha = 0.4f),
                radius = 8f,
                center = Offset(startX, startY)
            )
        }
    }
}

@Composable
private fun IceEffect(rotation: Float, size: Dp) {
    Canvas(modifier = Modifier.size(size).rotate(-rotation * 0.2f)) {
        val crystals = 6
        for (i in 0 until crystals) {
            val angle = 2 * PI * i / crystals
            val distance = this.size.width * 0.42f
            val x = center.x + (distance * cos(angle)).toFloat()
            val y = center.y + (distance * sin(angle)).toFloat()

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF87CEEB).copy(alpha = 0.5f),
                        Color(0xFFADD8E6).copy(alpha = 0f)
                    ),
                    center = Offset(x, y),
                    radius = this.size.width * 0.1f
                ),
                radius = this.size.width * 0.1f,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
private fun PsychicEffect(rotation: Float, size: Dp) {
    Canvas(modifier = Modifier.size(size).rotate(rotation)) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFDA70D6).copy(alpha = 0f),
                    Color(0xFFBA55D3).copy(alpha = 0.3f),
                    Color(0xFFDA70D6).copy(alpha = 0f)
                ),
                center = center,
                radius = this.size.width * 0.5f
            ),
            radius = this.size.width * 0.5f,
            center = center
        )
    }
}

@Composable
private fun LightEffect(rotation: Float, size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val rays = 12
        for (i in 0 until rays) {
            val angle = 2 * PI * i / rays + rotation * PI / 180
            val rayLength = this.size.width * 0.5f

            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFFFD700).copy(alpha = 0.4f),
                        Color(0xFFFFD700).copy(alpha = 0f)
                    )
                ),
                start = center,
                end = Offset(
                    center.x + (rayLength * cos(angle)).toFloat(),
                    center.y + (rayLength * sin(angle)).toFloat()
                ),
                strokeWidth = 3f
            )
        }
    }
}

@Composable
private fun DarkEffect(rotation: Float, size: Dp) {
    Canvas(modifier = Modifier.size(size).rotate(-rotation * 0.3f)) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF2F2F4F).copy(alpha = 0.4f),
                    Color(0xFF000000).copy(alpha = 0f)
                ),
                center = center,
                radius = this.size.width * 0.55f
            ),
            radius = this.size.width * 0.55f,
            center = center
        )
    }
}

@Composable
private fun TypeDecorations(
    primaryType: PastamonType,
    secondaryType: PastamonType?,
    size: Dp,
    effectRotation: Float,
    isAnimated: Boolean
) {
    // Type-specific decorative elements around the sprite
    when (primaryType) {
        PastamonType.CHEESE -> CheeseDecorations(size)
        PastamonType.HERB -> HerbDecorations(size)
        PastamonType.TOMATO -> TomatoDecorations(size)
        else -> {}
    }
}

@Composable
private fun CheeseDecorations(size: Dp) {
    // Small cheese holes/bubbles
    Box(modifier = Modifier.size(size)) {
        repeat(3) { i ->
            Box(
                modifier = Modifier
                    .size(size * 0.08f)
                    .offset(
                        x = size * (0.1f + i * 0.3f),
                        y = size * (0.7f + (i % 2) * 0.1f)
                    )
                    .clip(CircleShape)
                    .background(Color(0xFFFFE4B5).copy(alpha = 0.6f))
            )
        }
    }
}

@Composable
private fun HerbDecorations(size: Dp) {
    // Small leaf particles
    Box(modifier = Modifier.size(size)) {
        repeat(4) { i ->
            Box(
                modifier = Modifier
                    .size(width = size * 0.06f, height = size * 0.03f)
                    .offset(
                        x = size * (0.15f + i * 0.2f),
                        y = size * (0.1f + (i % 2) * 0.7f)
                    )
                    .rotate(45f * i)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFF228B22).copy(alpha = 0.5f))
            )
        }
    }
}

@Composable
private fun TomatoDecorations(size: Dp) {
    // Small tomato juice splashes
    Box(modifier = Modifier.size(size)) {
        repeat(3) { i ->
            Box(
                modifier = Modifier
                    .size(size * 0.05f)
                    .offset(
                        x = size * (0.05f + i * 0.35f),
                        y = size * 0.85f
                    )
                    .clip(CircleShape)
                    .background(Color(0xFFFF6347).copy(alpha = 0.4f))
            )
        }
    }
}

private val EaseInOutSine: Easing = Easing { fraction ->
    -(cos(PI * fraction).toFloat() - 1) / 2
}
