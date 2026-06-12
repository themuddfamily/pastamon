package com.pastamon.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val PastamonShapes = Shapes(
    // Small: For buttons, chips, small interactive elements
    small = RoundedCornerShape(8.dp),

    // Medium: For cards, list items, containers
    medium = RoundedCornerShape(12.dp),

    // Large: For dialogs, bottom sheets, large containers
    large = RoundedCornerShape(16.dp),

    // Extra small: For very small elements like badges
    extraSmall = RoundedCornerShape(4.dp),

    // Extra large: For full-screen dialogs, modals
    extraLarge = RoundedCornerShape(24.dp)
)
