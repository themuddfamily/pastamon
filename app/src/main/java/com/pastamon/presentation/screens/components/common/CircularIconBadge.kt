package com.pastamon.presentation.screens.components.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.pastamon.presentation.theme.Dimens

/**
 * A circular badge surface with centered content.
 *
 * @param modifier Modifier for the badge
 * @param size Diameter of the circular badge
 * @param backgroundColor Fill color of the badge
 * @param content The content centered within the badge
 */
@Composable
fun CircularIconBadge(
    modifier: Modifier = Modifier,
    size: Dp = Dimens.IconBadgeSize,
    backgroundColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = backgroundColor
    ) {
        Box(
            modifier = Modifier.size(size),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

/**
 * Convenience overload rendering a single centered [icon] within the badge.
 *
 * @param icon The icon to display
 * @param modifier Modifier for the badge
 * @param size Diameter of the circular badge
 * @param backgroundColor Fill color of the badge
 * @param tint Tint applied to the icon
 * @param contentDescription Accessibility description for the icon
 */
@Composable
fun CircularIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = Dimens.IconBadgeSize,
    backgroundColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
    tint: Color = LocalContentColor.current,
    contentDescription: String? = null
) {
    CircularIconBadge(
        modifier = modifier,
        size = size,
        backgroundColor = backgroundColor
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint
        )
    }
}
