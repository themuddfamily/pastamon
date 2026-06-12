package com.pastamon.presentation.components.pastamon

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Shared shading utilities for the 3D-styled procedural Pastamon sprites.
 *
 * Style guide:
 * - Single key light, top-left at ~45 degrees.
 * - Forms get volume from radial gradients offset toward the light.
 * - Soft specular highlights + tiny sharp glints on rounded forms.
 * - Subtle ambient occlusion where forms meet, contact shadow underneath.
 * - Warm rim light on the shadow-side edge.
 * - No hard black outlines; thin strokes in a darker shade of the local color.
 */

/** Fractional offset (relative to a form's radius) toward the key light. */
internal val LightDir = Offset(-0.45f, -0.45f)

/** Warm tint used for rim light on the shadow-side edge. */
internal val RimLightColor = Color(0xFFFFF3DC)

/** Five-stop tonal ramp derived from a single base color. */
internal data class ColorRamp(
    val highlight: Color,
    val light: Color,
    val base: Color,
    val shade: Color,
    val dark: Color
)

internal fun Color.shiftHsv(dSat: Float = 0f, dVal: Float = 0f): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(toArgb(), hsv)
    hsv[1] = (hsv[1] + dSat).coerceIn(0f, 1f)
    hsv[2] = (hsv[2] + dVal).coerceIn(0f, 1f)
    return Color(android.graphics.Color.HSVToColor(hsv)).copy(alpha = alpha)
}

internal fun Color.lighten(amount: Float): Color =
    shiftHsv(dSat = -amount * 0.45f, dVal = amount)

internal fun Color.darken(amount: Float): Color =
    shiftHsv(dSat = amount * 0.25f, dVal = -amount)

/** Derives a 5-stop tonal ramp from a base color, slightly enriching saturation. */
internal fun rampOf(base: Color): ColorRamp {
    val enriched = base.shiftHsv(dSat = 0.08f)
    return ColorRamp(
        highlight = enriched.lighten(0.40f),
        light = enriched.lighten(0.18f),
        base = enriched,
        shade = enriched.darken(0.16f),
        dark = enriched.darken(0.34f)
    )
}

internal fun rampStops(ramp: ColorRamp): Array<Pair<Float, Color>> = arrayOf(
    0.00f to ramp.highlight,
    0.28f to ramp.light,
    0.58f to ramp.base,
    0.85f to ramp.shade,
    1.00f to ramp.dark
)

/** Deterministic pseudo-random in [0, 1) from a seed + salt; no allocation. */
internal fun hash01(seed: Int, salt: Int): Float {
    var h = seed * 374761393 + salt * 668265263
    h = (h xor (h ushr 13)) * 1274126177
    h = h xor (h ushr 16)
    return (h and 0x7FFFFFFF) / 2147483647f
}

/** Sphere-shaded circle: radial gradient offset toward the light + soft dark edge. */
internal fun DrawScope.drawShadedCircle(
    center: Offset,
    radius: Float,
    ramp: ColorRamp,
    edgeStroke: Boolean = true
) {
    if (radius <= 0f) return
    drawCircle(
        brush = Brush.radialGradient(
            *rampStops(ramp),
            center = center + Offset(radius * LightDir.x, radius * LightDir.y),
            radius = (radius * 1.7f).coerceAtLeast(1f)
        ),
        radius = radius,
        center = center
    )
    if (edgeStroke) {
        drawCircle(
            color = ramp.dark.copy(alpha = 0.45f),
            radius = radius,
            center = center,
            style = Stroke(width = radius * 0.035f)
        )
    }
}

/** Sphere-shaded ellipse, width/height are full dimensions. */
internal fun DrawScope.drawShadedOval(
    center: Offset,
    width: Float,
    height: Float,
    ramp: ColorRamp,
    edgeStroke: Boolean = true
) {
    val r = max(width, height) / 2f
    if (r <= 0f) return
    scale(scaleX = width / (r * 2f), scaleY = height / (r * 2f), pivot = center) {
        drawShadedCircle(center, r, ramp, edgeStroke)
    }
}

/** Shaded rounded rectangle with the same lighting model. */
internal fun DrawScope.drawShadedRoundRect(
    topLeft: Offset,
    size: Size,
    cornerRadius: CornerRadius,
    ramp: ColorRamp,
    edgeStroke: Boolean = true
) {
    val c = Offset(topLeft.x + size.width / 2f, topLeft.y + size.height / 2f)
    val ext = max(size.width, size.height)
    drawRoundRect(
        brush = Brush.radialGradient(
            *rampStops(ramp),
            center = c + Offset(ext * 0.5f * LightDir.x, ext * 0.5f * LightDir.y),
            radius = (ext * 1.25f).coerceAtLeast(1f)
        ),
        topLeft = topLeft,
        size = size,
        cornerRadius = cornerRadius
    )
    if (edgeStroke) {
        drawRoundRect(
            color = ramp.dark.copy(alpha = 0.40f),
            topLeft = topLeft,
            size = size,
            cornerRadius = cornerRadius,
            style = Stroke(width = ext * 0.02f)
        )
    }
}

/** Shaded arbitrary path; gradient is sized from the path bounds. */
internal fun DrawScope.drawShadedPath(
    path: Path,
    ramp: ColorRamp,
    edgeStroke: Boolean = true
) {
    val bounds = path.getBounds()
    val r = max(bounds.width, bounds.height) / 2f
    if (r <= 0f) return
    val c = bounds.center
    drawPath(
        path = path,
        brush = Brush.radialGradient(
            *rampStops(ramp),
            center = c + Offset(r * LightDir.x, r * LightDir.y),
            radius = (r * 1.8f).coerceAtLeast(1f)
        )
    )
    if (edgeStroke) {
        drawPath(
            path = path,
            color = ramp.dark.copy(alpha = 0.40f),
            style = Stroke(width = r * 0.035f)
        )
    }
}

/** Soft specular highlight: a feathered white ellipse, optionally rotated. */
internal fun DrawScope.drawSpecular(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    rotationDeg: Float = -35f,
    alpha: Float = 0.55f
) {
    if (radiusX <= 0f || radiusY <= 0f) return
    rotate(degrees = rotationDeg, pivot = center) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = alpha), Color.White.copy(alpha = 0f)),
                center = center,
                radius = max(radiusX, radiusY).coerceAtLeast(1f)
            ),
            topLeft = Offset(center.x - radiusX, center.y - radiusY),
            size = Size(radiusX * 2f, radiusY * 2f)
        )
    }
}

/** Tiny sharp glint dot. */
internal fun DrawScope.drawGlint(center: Offset, radius: Float, alpha: Float = 0.9f) {
    if (radius <= 0f) return
    drawCircle(color = Color.White.copy(alpha = alpha), radius = radius, center = center)
}

/** Soft elliptical blob fading to transparent (shared by AO + contact shadow). */
private fun DrawScope.drawSoftBlob(center: Offset, rx: Float, ry: Float, color: Color) {
    val r = max(rx, ry)
    if (r <= 0f) return
    scale(scaleX = rx / r, scaleY = ry / r, pivot = center) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(color, color.copy(alpha = 0f)),
                center = center,
                radius = r
            ),
            radius = r,
            center = center
        )
    }
}

/** Ambient occlusion blob where two forms meet. */
internal fun DrawScope.drawAO(center: Offset, rx: Float, ry: Float, alpha: Float = 0.18f) {
    drawSoftBlob(center, rx, ry, Color.Black.copy(alpha = alpha))
}

/** Grounding contact shadow under the character. */
internal fun DrawScope.drawContactShadow(center: Offset, halfWidth: Float) {
    drawSoftBlob(center, halfWidth, halfWidth * 0.32f, Color.Black.copy(alpha = 0.30f))
}

/** Warm rim light arc on the bottom-right (shadow side) edge of an elliptical form. */
internal fun DrawScope.drawRimArc(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    startAngle: Float = 15f,
    sweepAngle: Float = 75f,
    alpha: Float = 0.25f
) {
    val w = max(radiusX, radiusY) * 0.07f
    if (w <= 0f) return
    drawArc(
        color = RimLightColor.copy(alpha = alpha),
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter = false,
        topLeft = Offset(center.x - radiusX + w, center.y - radiusY + w),
        size = Size((radiusX - w) * 2f, (radiusY - w) * 2f),
        style = Stroke(width = w, cap = StrokeCap.Round)
    )
}

/** Flour-dust specks scattered over an elliptical region, biased toward the light. */
internal fun DrawScope.drawFlourDust(
    center: Offset,
    radiusX: Float,
    radiusY: Float,
    seed: Int,
    count: Int
) {
    for (i in 0 until count) {
        val a = hash01(seed, i * 3) * 6.2832f
        val d = sqrt(hash01(seed, i * 3 + 1))
        val p = Offset(
            center.x + cos(a) * d * radiusX * 0.78f - radiusX * 0.12f,
            center.y + sin(a) * d * radiusY * 0.78f - radiusY * 0.18f
        )
        val r = (0.018f + 0.030f * hash01(seed, i * 3 + 2)) * max(radiusX, radiusY)
        drawCircle(
            color = Color.White.copy(alpha = 0.18f + 0.28f * hash01(seed, i * 7 + 5)),
            radius = r,
            center = p
        )
    }
}
