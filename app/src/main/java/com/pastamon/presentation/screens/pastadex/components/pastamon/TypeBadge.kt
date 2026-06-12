package com.pastamon.presentation.screens.pastadex.components.pastamon

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.presentation.theme.TypeColors

/**
 * A colored badge displaying a Pastamon type.
 *
 * @param type The PastamonType to display
 * @param modifier Modifier for the badge
 * @param size Size variant of the badge (Small, Medium, Large)
 * @param showIcon Whether to show a type icon (future enhancement)
 */
@Composable
fun TypeBadge(
    type: PastamonType,
    modifier: Modifier = Modifier,
    size: TypeBadgeSize = TypeBadgeSize.Medium,
    showIcon: Boolean = false
) {
    val backgroundColor = TypeColors.getColor(type)
    val textColor = TypeColors.getOnColor(type)

    val (horizontalPadding, verticalPadding, fontSize, cornerRadius) = when (size) {
        TypeBadgeSize.Small -> BadgeDimensions(6.dp, 2.dp, 10.sp, 4.dp)
        TypeBadgeSize.Medium -> BadgeDimensions(10.dp, 4.dp, 12.sp, 6.dp)
        TypeBadgeSize.Large -> BadgeDimensions(14.dp, 6.dp, 14.sp, 8.dp)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = type.name,
            color = textColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/**
 * A row of type badges for displaying multiple types.
 *
 * @param types List of PastamonTypes to display
 * @param modifier Modifier for the row
 * @param size Size variant for all badges
 * @param spacing Spacing between badges
 */
@Composable
fun TypeBadgeRow(
    types: List<PastamonType>,
    modifier: Modifier = Modifier,
    size: TypeBadgeSize = TypeBadgeSize.Medium,
    spacing: Dp = 4.dp
) {
    androidx.compose.foundation.layout.Row(
        modifier = modifier,
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(spacing)
    ) {
        types.forEach { type ->
            TypeBadge(type = type, size = size)
        }
    }
}

/**
 * Size variants for the TypeBadge.
 */
enum class TypeBadgeSize {
    Small,
    Medium,
    Large
}

/**
 * Internal data class for badge dimensions.
 */
private data class BadgeDimensions(
    val horizontalPadding: Dp,
    val verticalPadding: Dp,
    val fontSize: androidx.compose.ui.unit.TextUnit,
    val cornerRadius: Dp
)
