package com.pastamon.presentation.components.pastamon

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pastamon.domain.model.pastamon.PastamonType

/**
 * A styled badge showing a Pastamon type with appropriate colors.
 */
@Composable
fun TypeBadge(
    type: PastamonType,
    modifier: Modifier = Modifier,
    size: TypeBadgeSize = TypeBadgeSize.MEDIUM,
    showIcon: Boolean = true
) {
    val colors = getTypeColorScheme(type)
    val (height, fontSize, paddingH, paddingV) = when (size) {
        TypeBadgeSize.SMALL -> Quadruple(20.dp, 10.sp, 6.dp, 2.dp)
        TypeBadgeSize.MEDIUM -> Quadruple(26.dp, 12.sp, 10.dp, 4.dp)
        TypeBadgeSize.LARGE -> Quadruple(32.dp, 14.sp, 14.dp, 6.dp)
    }

    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(colors.primary, colors.secondary)
                )
            )
            .border(
                width = 1.dp,
                color = colors.border,
                shape = RoundedCornerShape(height / 2)
            )
            .padding(horizontal = paddingH, vertical = paddingV),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showIcon) {
                Text(
                    text = getTypeIcon(type),
                    fontSize = fontSize,
                    color = colors.text
                )
            }
            Text(
                text = type.name,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                color = colors.text,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Row of type badges for a Pastamon with multiple types.
 */
@Composable
fun TypeBadgeRow(
    types: List<PastamonType>,
    modifier: Modifier = Modifier,
    size: TypeBadgeSize = TypeBadgeSize.MEDIUM,
    showIcons: Boolean = true
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        types.forEach { type ->
            TypeBadge(
                type = type,
                size = size,
                showIcon = showIcons
            )
        }
    }
}

enum class TypeBadgeSize {
    SMALL, MEDIUM, LARGE
}

data class TypeColorScheme(
    val primary: Color,
    val secondary: Color,
    val border: Color,
    val text: Color
)

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

private fun getTypeColorScheme(type: PastamonType): TypeColorScheme {
    return when (type) {
        PastamonType.WHEAT -> TypeColorScheme(
            primary = Color(0xFFF5DEB3),
            secondary = Color(0xFFDEB887),
            border = Color(0xFFD2691E),
            text = Color(0xFF5D4037)
        )
        PastamonType.CHEESE -> TypeColorScheme(
            primary = Color(0xFFFFD54F),
            secondary = Color(0xFFFFA000),
            border = Color(0xFFFF8F00),
            text = Color(0xFF5D4037)
        )
        PastamonType.MEAT -> TypeColorScheme(
            primary = Color(0xFFCD5C5C),
            secondary = Color(0xFF8B4513),
            border = Color(0xFF5D4037),
            text = Color.White
        )
        PastamonType.TOMATO -> TypeColorScheme(
            primary = Color(0xFFFF6347),
            secondary = Color(0xFFDC143C),
            border = Color(0xFFB22222),
            text = Color.White
        )
        PastamonType.CREAM -> TypeColorScheme(
            primary = Color(0xFFFFFDD0),
            secondary = Color(0xFFFFF8DC),
            border = Color(0xFFDEB887),
            text = Color(0xFF5D4037)
        )
        PastamonType.HERB -> TypeColorScheme(
            primary = Color(0xFF4CAF50),
            secondary = Color(0xFF2E7D32),
            border = Color(0xFF1B5E20),
            text = Color.White
        )
        PastamonType.VEGETABLE -> TypeColorScheme(
            primary = Color(0xFF66BB6A),
            secondary = Color(0xFF43A047),
            border = Color(0xFF2E7D32),
            text = Color.White
        )
        PastamonType.EGG -> TypeColorScheme(
            primary = Color(0xFFFFFDE7),
            secondary = Color(0xFFFFD54F),
            border = Color(0xFFFFA000),
            text = Color(0xFF5D4037)
        )
        PastamonType.POTATO -> TypeColorScheme(
            primary = Color(0xFFD7CCC8),
            secondary = Color(0xFFBCAAA4),
            border = Color(0xFF8D6E63),
            text = Color(0xFF4E342E)
        )
        PastamonType.FIRE -> TypeColorScheme(
            primary = Color(0xFFFF5722),
            secondary = Color(0xFFE64A19),
            border = Color(0xFFBF360C),
            text = Color.White
        )
        PastamonType.ICE -> TypeColorScheme(
            primary = Color(0xFF81D4FA),
            secondary = Color(0xFF4FC3F7),
            border = Color(0xFF0288D1),
            text = Color(0xFF01579B)
        )
        PastamonType.ELECTRIC -> TypeColorScheme(
            primary = Color(0xFFFFEB3B),
            secondary = Color(0xFFFDD835),
            border = Color(0xFFF9A825),
            text = Color(0xFF5D4037)
        )
        PastamonType.DARK -> TypeColorScheme(
            primary = Color(0xFF424242),
            secondary = Color(0xFF212121),
            border = Color(0xFF000000),
            text = Color.White
        )
        PastamonType.LIGHT -> TypeColorScheme(
            primary = Color(0xFFFFFDE7),
            secondary = Color(0xFFFFF9C4),
            border = Color(0xFFFFD54F),
            text = Color(0xFF5D4037)
        )
        PastamonType.PSYCHIC -> TypeColorScheme(
            primary = Color(0xFFCE93D8),
            secondary = Color(0xFFAB47BC),
            border = Color(0xFF7B1FA2),
            text = Color.White
        )
        PastamonType.STEEL -> TypeColorScheme(
            primary = Color(0xFFB0BEC5),
            secondary = Color(0xFF78909C),
            border = Color(0xFF455A64),
            text = Color.White
        )
        PastamonType.AIR -> TypeColorScheme(
            primary = Color(0xFFE1F5FE),
            secondary = Color(0xFFB3E5FC),
            border = Color(0xFF81D4FA),
            text = Color(0xFF01579B)
        )
        PastamonType.WATER -> TypeColorScheme(
            primary = Color(0xFF42A5F5),
            secondary = Color(0xFF1E88E5),
            border = Color(0xFF1565C0),
            text = Color.White
        )
        PastamonType.RICE -> TypeColorScheme(
            primary = Color(0xFFFFFDE7),
            secondary = Color(0xFFF5F5F5),
            border = Color(0xFFBDBDBD),
            text = Color(0xFF424242)
        )
        PastamonType.PASTRY -> TypeColorScheme(
            primary = Color(0xFFFFE0B2),
            secondary = Color(0xFFFFCC80),
            border = Color(0xFFFF9800),
            text = Color(0xFF5D4037)
        )
        PastamonType.BUG -> TypeColorScheme(
            primary = Color(0xFF9CCC65),
            secondary = Color(0xFF7CB342),
            border = Color(0xFF558B2F),
            text = Color.White
        )
    }
}

private fun getTypeIcon(type: PastamonType): String {
    return when (type) {
        PastamonType.WHEAT -> "\uD83C\uDF3E"      // 🌾
        PastamonType.CHEESE -> "\uD83E\uDDC0"     // 🧀
        PastamonType.MEAT -> "\uD83E\uDD69"       // 🥩
        PastamonType.TOMATO -> "\uD83C\uDF45"     // 🍅
        PastamonType.CREAM -> "\uD83E\uDD5B"      // 🥛
        PastamonType.HERB -> "\uD83C\uDF3F"       // 🌿
        PastamonType.VEGETABLE -> "\uD83E\uDD66" // 🥦
        PastamonType.EGG -> "\uD83E\uDD5A"        // 🥚
        PastamonType.POTATO -> "\uD83E\uDD54"     // 🥔
        PastamonType.FIRE -> "\uD83D\uDD25"       // 🔥
        PastamonType.ICE -> "\u2744\uFE0F"        // ❄️
        PastamonType.ELECTRIC -> "\u26A1"         // ⚡
        PastamonType.DARK -> "\uD83C\uDF11"       // 🌑
        PastamonType.LIGHT -> "\u2728"            // ✨
        PastamonType.PSYCHIC -> "\uD83D\uDD2E"    // 🔮
        PastamonType.STEEL -> "\u2699\uFE0F"      // ⚙️
        PastamonType.AIR -> "\uD83D\uDCA8"        // 💨
        PastamonType.WATER -> "\uD83D\uDCA7"      // 💧
        PastamonType.RICE -> "\uD83C\uDF5A"       // 🍚
        PastamonType.PASTRY -> "\uD83C\uDF70"     // 🎂
        PastamonType.BUG -> "\uD83D\uDC1B"        // 🐛
    }
}

/**
 * Get a color representing a type for UI elements.
 */
fun getTypeColor(type: PastamonType): Color {
    return getTypeColorScheme(type).primary
}

/**
 * Get a darker variant of the type color.
 */
fun getTypeDarkColor(type: PastamonType): Color {
    return getTypeColorScheme(type).secondary
}
