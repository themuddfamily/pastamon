package com.pastamon.presentation.components.battle

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.pastamon.presentation.screens.battle.AnimationType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Container for battle animations.
 * Wraps content and applies animation effects based on the animation type.
 *
 * @param animationType The type of animation to play (null for no animation)
 * @param onAnimationComplete Callback when animation finishes
 * @param modifier Modifier for the composable
 * @param content The content to animate
 */
@Composable
fun BattleAnimationContainer(
    animationType: AnimationType?,
    onAnimationComplete: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var isAnimating by remember { mutableStateOf(false) }

    LaunchedEffect(animationType) {
        if (animationType != null) {
            isAnimating = true
            delay(getAnimationDuration(animationType))
            isAnimating = false
            onAnimationComplete()
        }
    }

    Box(modifier = modifier) {
        // Apply animation modifiers based on type
        when (animationType) {
            AnimationType.PHYSICAL_ATTACK -> PhysicalAttackAnimation(content)
            AnimationType.SPECIAL_ATTACK -> SpecialAttackAnimation(content)
            AnimationType.TAKE_DAMAGE -> DamageAnimation(content)
            AnimationType.CRITICAL_HIT -> CriticalHitAnimation(content)
            AnimationType.FAINT -> FaintAnimation(content)
            AnimationType.HEAL -> HealAnimation(content)
            AnimationType.STAT_RAISE -> StatRaiseAnimation(content)
            AnimationType.STAT_LOWER -> StatLowerAnimation(content)
            AnimationType.SAUCE_APPLY, AnimationType.SAUCE_SPLASH -> SauceAnimation(content)
            AnimationType.SWITCH_OUT -> SwitchOutAnimation(content)
            AnimationType.SWITCH_IN -> SwitchInAnimation(content)
            else -> content()
        }
    }
}

/**
 * Physical attack animation - move toward target and back.
 */
@Composable
private fun PhysicalAttackAnimation(content: @Composable () -> Unit) {
    val offsetX = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Move forward
        offsetX.animateTo(
            targetValue = 50f,
            animationSpec = tween(150, easing = FastOutSlowInEasing)
        )
        // Move back
        offsetX.animateTo(
            targetValue = 0f,
            animationSpec = tween(100, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = Modifier.offset { IntOffset(offsetX.value.roundToInt(), 0) }
    ) {
        content()
    }
}

/**
 * Special attack animation - glow and pulse.
 */
@Composable
private fun SpecialAttackAnimation(content: @Composable () -> Unit) {
    val scale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1.15f,
            animationSpec = tween(200)
        )
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(150)
        )
    }

    Box(modifier = Modifier.scale(scale.value)) {
        content()
        // Glow overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.3f * (scale.value - 1f) * 6.67f)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

/**
 * Damage animation - shake and flash red.
 */
@Composable
private fun DamageAnimation(content: @Composable () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "damage_shake")

    val shakeOffset by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(50, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shake"
    )

    var flashAlpha by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        repeat(3) {
            flashAlpha = 0.5f
            delay(100)
            flashAlpha = 0f
            delay(100)
        }
    }

    Box(
        modifier = Modifier.offset { IntOffset(shakeOffset.roundToInt(), 0) }
    ) {
        content()
        // Red flash overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(flashAlpha)
                .background(Color.Red.copy(alpha = 0.5f))
        )
    }
}

/**
 * Critical hit animation - larger shake and brighter flash.
 */
@Composable
private fun CriticalHitAnimation(content: @Composable () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "crit_shake")

    val shakeOffset by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(40, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crit_shake_offset"
    )

    var flashAlpha by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        flashAlpha = 0.8f
        delay(150)
        flashAlpha = 0f
    }

    Box(
        modifier = Modifier.offset { IntOffset(shakeOffset.roundToInt(), 0) }
    ) {
        content()
        // Bright white flash
        Box(
            modifier = Modifier
                .fillMaxSize()
                .alpha(flashAlpha)
                .background(Color.White.copy(alpha = 0.8f))
        )
    }
}

/**
 * Faint animation - fade out and fall down.
 */
@Composable
private fun FaintAnimation(content: @Composable () -> Unit) {
    val alpha = remember { Animatable(1f) }
    val offsetY = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Fall and fade
        launch {
            alpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(800)
            )
        }
        offsetY.animateTo(
            targetValue = 100f,
            animationSpec = tween(800, easing = FastOutSlowInEasing)
        )
    }

    Box(
        modifier = Modifier
            .offset { IntOffset(0, offsetY.value.roundToInt()) }
            .alpha(alpha.value)
    ) {
        content()
    }
}

/**
 * Heal animation - green glow pulse upward.
 */
@Composable
private fun HealAnimation(content: @Composable () -> Unit) {
    var showSparkles by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(1000)
        showSparkles = false
    }

    Box {
        content()
        if (showSparkles) {
            HealSparkles()
        }
    }
}

/**
 * Heal sparkles effect.
 */
@Composable
private fun HealSparkles() {
    val infiniteTransition = rememberInfiniteTransition(label = "heal_sparkles")

    val yOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -50f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle_y"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sparkle_alpha"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = size.width / 2
        val centerY = size.height / 2

        // Draw multiple sparkles
        listOf(-30f, 0f, 30f).forEach { xOffset ->
            drawCircle(
                color = Color(0xFF4CAF50).copy(alpha = alpha),
                radius = 8f,
                center = Offset(centerX + xOffset, centerY + yOffset)
            )
        }
    }
}

/**
 * Stat raise animation - arrows pointing up.
 */
@Composable
private fun StatRaiseAnimation(content: @Composable () -> Unit) {
    var showArrows by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(800)
        showArrows = false
    }

    Box {
        content()
        if (showArrows) {
            StatArrows(isRaise = true)
        }
    }
}

/**
 * Stat lower animation - arrows pointing down.
 */
@Composable
private fun StatLowerAnimation(content: @Composable () -> Unit) {
    var showArrows by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(800)
        showArrows = false
    }

    Box {
        content()
        if (showArrows) {
            StatArrows(isRaise = false)
        }
    }
}

/**
 * Stat change arrows.
 */
@Composable
private fun StatArrows(isRaise: Boolean) {
    val infiniteTransition = rememberInfiniteTransition(label = "stat_arrows")

    val yOffset by infiniteTransition.animateFloat(
        initialValue = if (isRaise) 0f else -30f,
        targetValue = if (isRaise) -30f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arrow_y"
    )

    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "arrow_alpha"
    )

    val arrowColor = if (isRaise) Color(0xFF4CAF50) else Color(0xFFF44336)

    Canvas(modifier = Modifier.fillMaxSize()) {
        val centerX = size.width / 2
        val centerY = size.height / 2

        listOf(-25f, 0f, 25f).forEach { xOffset ->
            val path = Path().apply {
                if (isRaise) {
                    moveTo(centerX + xOffset, centerY + yOffset + 20)
                    lineTo(centerX + xOffset - 10, centerY + yOffset + 30)
                    lineTo(centerX + xOffset + 10, centerY + yOffset + 30)
                    close()
                } else {
                    moveTo(centerX + xOffset, centerY + yOffset + 30)
                    lineTo(centerX + xOffset - 10, centerY + yOffset + 20)
                    lineTo(centerX + xOffset + 10, centerY + yOffset + 20)
                    close()
                }
            }
            drawPath(
                path = path,
                color = arrowColor.copy(alpha = alpha)
            )
        }
    }
}

/**
 * Sauce application animation - splash effect.
 */
@Composable
private fun SauceAnimation(content: @Composable () -> Unit) {
    var showSplash by remember { mutableStateOf(true) }
    val splashScale = remember { Animatable(0f) }
    val splashAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        splashScale.animateTo(
            targetValue = 1.5f,
            animationSpec = tween(400)
        )
        splashAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(200)
        )
        showSplash = false
    }

    Box {
        content()
        if (showSplash) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(80.dp)
                    .scale(splashScale.value)
                    .alpha(splashAlpha.value)
            ) {
                SauceSplash()
            }
        }
    }
}

/**
 * Sauce splash visual.
 */
@Composable
private fun SauceSplash() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // Draw splash droplets
        val colors = listOf(
            Color(0xFFE53935),
            Color(0xFFFF7043),
            Color(0xFFFFC107)
        )

        repeat(8) { i ->
            val angle = i * 45f
            rotate(angle) {
                drawCircle(
                    color = colors[i % colors.size],
                    radius = 15f,
                    center = Offset(center.x, center.y - 30f)
                )
            }
        }
    }
}

/**
 * Switch out animation - shrink and fade.
 */
@Composable
private fun SwitchOutAnimation(content: @Composable () -> Unit) {
    val scale = remember { Animatable(1f) }
    val alpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 0.3f,
                animationSpec = tween(400)
            )
        }
        alpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(400)
        )
    }

    Box(
        modifier = Modifier
            .scale(scale.value)
            .alpha(alpha.value)
    ) {
        content()
    }
}

/**
 * Switch in animation - grow and fade in.
 */
@Composable
private fun SwitchInAnimation(content: @Composable () -> Unit) {
    val scale = remember { Animatable(0.3f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                targetValue = 1f,
                animationSpec = tween(400, easing = FastOutSlowInEasing)
            )
        }
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(400)
        )
    }

    Box(
        modifier = Modifier
            .scale(scale.value)
            .alpha(alpha.value)
    ) {
        content()
    }
}

/**
 * Get the duration for an animation type.
 */
fun getAnimationDuration(type: AnimationType): Long {
    return when (type) {
        AnimationType.PHYSICAL_ATTACK -> 300
        AnimationType.SPECIAL_ATTACK -> 400
        AnimationType.STATUS_MOVE -> 500
        AnimationType.TAKE_DAMAGE -> 600
        AnimationType.CRITICAL_HIT -> 400
        AnimationType.SUPER_EFFECTIVE -> 300
        AnimationType.FAINT -> 1000
        AnimationType.HEAL -> 1000
        AnimationType.STAT_RAISE -> 800
        AnimationType.STAT_LOWER -> 800
        AnimationType.SAUCE_APPLY -> 600
        AnimationType.SAUCE_SPLASH -> 600
        AnimationType.TEMPERATURE_RISE -> 500
        AnimationType.TEMPERATURE_DROP -> 500
        AnimationType.POKEBALL_THROW -> 500
        AnimationType.POKEBALL_SHAKE -> 500
        AnimationType.CATCH_SUCCESS -> 1000
        AnimationType.CATCH_FAIL -> 500
        AnimationType.SWITCH_OUT -> 400
        AnimationType.SWITCH_IN -> 400
        AnimationType.FLEE -> 500
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF333333)
@Composable
private fun BattleAnimationPreview() {
    Box(
        modifier = Modifier.size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        BattleAnimationContainer(
            animationType = AnimationType.HEAL,
            onAnimationComplete = {}
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color.Gray)
            )
        }
    }
}
