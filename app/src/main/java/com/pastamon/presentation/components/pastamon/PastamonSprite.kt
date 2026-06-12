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
    val decorationStyle: Int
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
        decorationStyle = seed % 5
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

    // Draw shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.2f),
        topLeft = Offset(centerX - baseRadius * 0.8f, centerY + baseRadius * 0.7f),
        size = Size(baseRadius * 1.6f, baseRadius * 0.4f)
    )

    // Draw body based on shape type
    when (shapeParams.bodyShape) {
        BodyShape.ROUND -> drawRoundBody(centerX, centerY, baseRadius, colors, shapeParams)
        BodyShape.OVAL -> drawOvalBody(centerX, centerY, baseRadius, colors, shapeParams)
        BodyShape.SQUARE -> drawSquareBody(centerX, centerY, baseRadius, colors, shapeParams)
        BodyShape.STAR -> drawStarBody(centerX, centerY, baseRadius, colors, shapeParams)
        BodyShape.SPIRAL -> drawSpiralBody(centerX, centerY, baseRadius, colors, shapeParams)
        BodyShape.TUBE -> drawTubeBody(centerX, centerY, baseRadius, colors, shapeParams)
        BodyShape.LAYERED -> drawLayeredBody(centerX, centerY, baseRadius, colors, shapeParams)
        BodyShape.DUMPLING -> drawDumplingBody(centerX, centerY, baseRadius, colors, shapeParams)
    }

    // Draw appendages
    if (shapeParams.hasArms) {
        drawArms(centerX, centerY, baseRadius, colors)
    }
    if (shapeParams.hasLegs) {
        drawLegs(centerX, centerY, baseRadius, colors)
    }
    if (shapeParams.hasTail) {
        drawTail(centerX, centerY, baseRadius, colors, species.id)
    }
    if (shapeParams.hasWings) {
        drawWings(centerX, centerY, baseRadius, colors)
    }

    // Draw spikes/decorations
    if (shapeParams.numSpikes > 0) {
        drawSpikes(centerX, centerY, baseRadius, colors, shapeParams.numSpikes)
    }
}

private fun DrawScope.drawRoundBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    colors: PastamonColors,
    params: ShapeParams
) {
    // Outline
    drawCircle(
        color = colors.outline,
        radius = radius + 3f,
        center = Offset(centerX, centerY)
    )

    // Main body with gradient
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(colors.primary, colors.secondary),
            center = Offset(centerX - radius * 0.3f, centerY - radius * 0.3f),
            radius = radius * 1.5f
        ),
        radius = radius,
        center = Offset(centerX, centerY)
    )

    // Highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.4f),
        radius = radius * 0.3f,
        center = Offset(centerX - radius * 0.3f, centerY - radius * 0.4f)
    )
}

private fun DrawScope.drawOvalBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    colors: PastamonColors,
    params: ShapeParams
) {
    val width = radius * 2 * params.bodyWidth
    val height = radius * 2.5f * params.bodyHeight

    // Outline
    drawOval(
        color = colors.outline,
        topLeft = Offset(centerX - width / 2 - 3, centerY - height / 2 - 3),
        size = Size(width + 6, height + 6)
    )

    // Main body
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(colors.primary, colors.secondary),
            startY = centerY - height / 2,
            endY = centerY + height / 2
        ),
        topLeft = Offset(centerX - width / 2, centerY - height / 2),
        size = Size(width, height)
    )

    // Highlight
    drawOval(
        color = Color.White.copy(alpha = 0.3f),
        topLeft = Offset(centerX - width * 0.3f, centerY - height * 0.35f),
        size = Size(width * 0.4f, height * 0.2f)
    )
}

private fun DrawScope.drawSquareBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    colors: PastamonColors,
    params: ShapeParams
) {
    val size = radius * 1.8f
    val cornerRadius = size * params.bodyRoundness * 0.3f

    // Outline
    drawRoundRect(
        color = colors.outline,
        topLeft = Offset(centerX - size / 2 - 3, centerY - size / 2 - 3),
        size = Size(size + 6, size + 6),
        cornerRadius = CornerRadius(cornerRadius)
    )

    // Main body
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(colors.primary, colors.secondary),
            start = Offset(centerX - size / 2, centerY - size / 2),
            end = Offset(centerX + size / 2, centerY + size / 2)
        ),
        topLeft = Offset(centerX - size / 2, centerY - size / 2),
        size = Size(size, size),
        cornerRadius = CornerRadius(cornerRadius)
    )
}

private fun DrawScope.drawStarBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    colors: PastamonColors,
    params: ShapeParams
) {
    val points = 5
    val path = Path()

    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) radius else radius * 0.5f
        val angle = Math.PI * i / points - Math.PI / 2
        val x = centerX + (r * cos(angle)).toFloat()
        val y = centerY + (r * sin(angle)).toFloat()

        if (i == 0) path.moveTo(x, y)
        else path.lineTo(x, y)
    }
    path.close()

    // Outline
    drawPath(
        path = path,
        color = colors.outline,
        style = Stroke(width = 6f)
    )

    // Fill
    drawPath(
        path = path,
        brush = Brush.radialGradient(
            colors = listOf(colors.accent, colors.primary, colors.secondary),
            center = Offset(centerX, centerY),
            radius = radius
        )
    )
}

private fun DrawScope.drawSpiralBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    colors: PastamonColors,
    params: ShapeParams
) {
    // Draw spiral pattern
    val path = Path()
    var r = radius * 0.2f
    var angle = 0f

    path.moveTo(centerX, centerY)

    while (r < radius) {
        val x = centerX + r * cos(angle)
        val y = centerY + r * sin(angle)
        path.lineTo(x, y)
        angle += 0.3f
        r += 2f
    }

    // Outline spiral
    drawPath(
        path = path,
        color = colors.outline,
        style = Stroke(width = radius * 0.35f, cap = StrokeCap.Round)
    )

    // Main spiral
    drawPath(
        path = path,
        brush = Brush.sweepGradient(
            colors = listOf(colors.primary, colors.secondary, colors.accent, colors.primary),
            center = Offset(centerX, centerY)
        ),
        style = Stroke(width = radius * 0.3f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawTubeBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    colors: PastamonColors,
    params: ShapeParams
) {
    val tubeWidth = radius * 1.2f
    val tubeHeight = radius * 2f

    // Outer tube (outline)
    drawRoundRect(
        color = colors.outline,
        topLeft = Offset(centerX - tubeWidth / 2 - 3, centerY - tubeHeight / 2 - 3),
        size = Size(tubeWidth + 6, tubeHeight + 6),
        cornerRadius = CornerRadius(tubeWidth / 2)
    )

    // Main tube
    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(colors.secondary, colors.primary, colors.secondary),
            startX = centerX - tubeWidth / 2,
            endX = centerX + tubeWidth / 2
        ),
        topLeft = Offset(centerX - tubeWidth / 2, centerY - tubeHeight / 2),
        size = Size(tubeWidth, tubeHeight),
        cornerRadius = CornerRadius(tubeWidth / 2)
    )

    // Inner hole (darker)
    drawOval(
        color = colors.outline.copy(alpha = 0.5f),
        topLeft = Offset(centerX - tubeWidth * 0.25f, centerY - tubeHeight / 2 + 5),
        size = Size(tubeWidth * 0.5f, tubeWidth * 0.3f)
    )
}

private fun DrawScope.drawLayeredBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    colors: PastamonColors,
    params: ShapeParams
) {
    val layers = 5
    val layerHeight = radius * 2 / layers
    val width = radius * 1.8f

    for (i in 0 until layers) {
        val y = centerY - radius + i * layerHeight
        val color = if (i % 2 == 0) colors.primary else colors.secondary

        // Layer outline
        drawRoundRect(
            color = colors.outline,
            topLeft = Offset(centerX - width / 2 - 2, y - 2),
            size = Size(width + 4, layerHeight + 4),
            cornerRadius = CornerRadius(4f)
        )

        // Layer fill
        drawRoundRect(
            color = color,
            topLeft = Offset(centerX - width / 2, y),
            size = Size(width, layerHeight),
            cornerRadius = CornerRadius(2f)
        )
    }
}

private fun DrawScope.drawDumplingBody(
    centerX: Float,
    centerY: Float,
    radius: Float,
    colors: PastamonColors,
    params: ShapeParams
) {
    // Puffy dumpling shape (oval with crimped edge)
    val width = radius * 1.6f
    val height = radius * 1.2f

    // Main body outline
    drawOval(
        color = colors.outline,
        topLeft = Offset(centerX - width / 2 - 3, centerY - height / 2 - 3),
        size = Size(width + 6, height + 6)
    )

    // Main body
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(colors.primary, colors.secondary),
            center = Offset(centerX - width * 0.2f, centerY - height * 0.2f),
            radius = width
        ),
        topLeft = Offset(centerX - width / 2, centerY - height / 2),
        size = Size(width, height)
    )

    // Crimped edge decoration (top)
    val crimpCount = 7
    for (i in 0 until crimpCount) {
        val angle = PI * (0.2 + 0.6 * i / (crimpCount - 1))
        val x = centerX + (width / 2 * 0.8f * cos(angle)).toFloat()
        val y = centerY - (height / 2 * 0.9f * sin(angle)).toFloat()

        drawCircle(
            color = colors.accent,
            radius = 6f,
            center = Offset(x, y)
        )
    }

    // Highlight
    drawOval(
        color = Color.White.copy(alpha = 0.4f),
        topLeft = Offset(centerX - width * 0.25f, centerY - height * 0.35f),
        size = Size(width * 0.35f, height * 0.25f)
    )
}

private fun DrawScope.drawArms(
    centerX: Float,
    centerY: Float,
    radius: Float,
    colors: PastamonColors
) {
    val armLength = radius * 0.6f
    val armWidth = radius * 0.2f

    // Left arm
    drawRoundRect(
        color = colors.secondary,
        topLeft = Offset(centerX - radius - armLength, centerY - armWidth / 2),
        size = Size(armLength, armWidth),
        cornerRadius = CornerRadius(armWidth / 2)
    )

    // Right arm
    drawRoundRect(
        color = colors.secondary,
        topLeft = Offset(centerX + radius, centerY - armWidth / 2),
        size = Size(armLength, armWidth),
        cornerRadius = CornerRadius(armWidth / 2)
    )
}

private fun DrawScope.drawLegs(
    centerX: Float,
    centerY: Float,
    radius: Float,
    colors: PastamonColors
) {
    val legLength = radius * 0.5f
    val legWidth = radius * 0.25f
    val legSpacing = radius * 0.4f

    // Left leg
    drawRoundRect(
        color = colors.secondary,
        topLeft = Offset(centerX - legSpacing - legWidth / 2, centerY + radius * 0.6f),
        size = Size(legWidth, legLength),
        cornerRadius = CornerRadius(legWidth / 2)
    )

    // Right leg
    drawRoundRect(
        color = colors.secondary,
        topLeft = Offset(centerX + legSpacing - legWidth / 2, centerY + radius * 0.6f),
        size = Size(legWidth, legLength),
        cornerRadius = CornerRadius(legWidth / 2)
    )
}

private fun DrawScope.drawTail(
    centerX: Float,
    centerY: Float,
    radius: Float,
    colors: PastamonColors,
    seed: Int
) {
    val tailPath = Path()
    val tailLength = radius * 0.8f

    tailPath.moveTo(centerX + radius * 0.5f, centerY + radius * 0.3f)
    tailPath.quadraticBezierTo(
        centerX + radius + tailLength * 0.5f,
        centerY + radius * 0.5f,
        centerX + radius + tailLength,
        centerY
    )

    drawPath(
        path = tailPath,
        color = colors.secondary,
        style = Stroke(width = radius * 0.15f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawWings(
    centerX: Float,
    centerY: Float,
    radius: Float,
    colors: PastamonColors
) {
    val wingPath = Path()

    // Left wing
    wingPath.moveTo(centerX - radius * 0.5f, centerY - radius * 0.3f)
    wingPath.quadraticBezierTo(
        centerX - radius * 1.5f,
        centerY - radius * 1.2f,
        centerX - radius * 0.8f,
        centerY - radius * 0.8f
    )
    wingPath.quadraticBezierTo(
        centerX - radius * 1.2f,
        centerY - radius * 0.5f,
        centerX - radius * 0.5f,
        centerY - radius * 0.3f
    )

    drawPath(
        path = wingPath,
        brush = Brush.linearGradient(
            colors = listOf(colors.accent.copy(alpha = 0.8f), colors.primary.copy(alpha = 0.5f))
        )
    )

    // Right wing (mirrored)
    val rightWingPath = Path()
    rightWingPath.moveTo(centerX + radius * 0.5f, centerY - radius * 0.3f)
    rightWingPath.quadraticBezierTo(
        centerX + radius * 1.5f,
        centerY - radius * 1.2f,
        centerX + radius * 0.8f,
        centerY - radius * 0.8f
    )
    rightWingPath.quadraticBezierTo(
        centerX + radius * 1.2f,
        centerY - radius * 0.5f,
        centerX + radius * 0.5f,
        centerY - radius * 0.3f
    )

    drawPath(
        path = rightWingPath,
        brush = Brush.linearGradient(
            colors = listOf(colors.accent.copy(alpha = 0.8f), colors.primary.copy(alpha = 0.5f))
        )
    )
}

private fun DrawScope.drawSpikes(
    centerX: Float,
    centerY: Float,
    radius: Float,
    colors: PastamonColors,
    count: Int
) {
    for (i in 0 until count) {
        val angle = 2 * PI * i / count - PI / 2
        val spikeLength = radius * 0.4f

        val startX = centerX + (radius * 0.8f * cos(angle)).toFloat()
        val startY = centerY + (radius * 0.8f * sin(angle)).toFloat()
        val endX = centerX + ((radius + spikeLength) * cos(angle)).toFloat()
        val endY = centerY + ((radius + spikeLength) * sin(angle)).toFloat()

        val spikePath = Path()
        spikePath.moveTo(startX, startY)
        spikePath.lineTo(endX, endY)

        drawPath(
            path = spikePath,
            color = colors.accent,
            style = Stroke(width = 8f, cap = StrokeCap.Round)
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
    val eyeSize = size * 0.12f
    val eyeSpacing = size * 0.15f
    val eyeYOffset = size * -0.05f

    Row(
        modifier = Modifier.offset(y = eyeYOffset),
        horizontalArrangement = Arrangement.spacedBy(eyeSpacing)
    ) {
        // Left eye
        Box(
            modifier = Modifier
                .size(eyeSize)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(eyeSize * 0.6f)
                    .clip(CircleShape)
                    .background(colors.eyeColor)
            ) {
                // Highlight
                Box(
                    modifier = Modifier
                        .size(eyeSize * 0.2f)
                        .offset(x = (-2).dp, y = (-2).dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
        }

        // Right eye
        Box(
            modifier = Modifier
                .size(eyeSize)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(eyeSize * 0.6f)
                    .clip(CircleShape)
                    .background(colors.eyeColor)
            ) {
                Box(
                    modifier = Modifier
                        .size(eyeSize * 0.2f)
                        .offset(x = (-2).dp, y = (-2).dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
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
