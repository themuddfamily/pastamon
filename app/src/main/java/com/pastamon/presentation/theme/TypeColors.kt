package com.pastamon.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.pastamon.domain.model.pastamon.PastamonType

/**
 * Object that maps PastamonType to their corresponding colors.
 * Each type has a unique color that represents its characteristics.
 */
object TypeColors {

    /**
     * Returns the primary color for a given PastamonType.
     */
    fun getColor(type: PastamonType): Color {
        return when (type) {
            PastamonType.WHEAT -> TypeWheat          // #D4A574 - Golden wheat
            PastamonType.CHEESE -> TypeCheese        // #FFD54F - Yellow
            PastamonType.MEAT -> TypeMeat            // #8D6E63 - Brown
            PastamonType.TOMATO -> TypeTomato        // #F44336 - Red
            PastamonType.CREAM -> TypeCream          // #FFF9C4 - Cream
            PastamonType.HERB -> TypeHerb            // #66BB6A - Green
            PastamonType.VEGETABLE -> TypeVegetable  // #8BC34A - Light green
            PastamonType.EGG -> TypeEgg              // #FFF59D - Pale yellow
            PastamonType.POTATO -> TypePotato        // #A1887F - Tan
            PastamonType.FIRE -> TypeFire            // #FF5722 - Orange-red
            PastamonType.ICE -> TypeIce              // #4FC3F7 - Light blue
            PastamonType.ELECTRIC -> TypeElectric    // #FFEB3B - Bright yellow
            PastamonType.DARK -> TypeDark            // #424242 - Dark gray
            PastamonType.LIGHT -> TypeLight          // #FFFDE7 - Bright cream
            PastamonType.PSYCHIC -> TypePsychic      // #AB47BC - Purple
            PastamonType.STEEL -> TypeSteel          // #78909C - Blue-gray
            PastamonType.AIR -> TypeAir              // #B3E5FC - Sky blue
            PastamonType.RICE -> TypeRice            // #F5F5DC - Beige
            PastamonType.PASTRY -> TypePastry        // #DEB887 - Burlywood
            PastamonType.WATER -> TypeWater          // #2196F3 - Blue
            PastamonType.BUG -> TypeBug              // #8BC34A - Light green
        }
    }

    /**
     * Returns a contrasting text color (either dark or light) for readability
     * on the given type's background color.
     */
    fun getOnColor(type: PastamonType): Color {
        return when (type) {
            // Light backgrounds need dark text
            PastamonType.WHEAT -> Color(0xFF442B10)
            PastamonType.CHEESE -> Color(0xFF5D4200)
            PastamonType.CREAM -> Color(0xFF5D5200)
            PastamonType.EGG -> Color(0xFF5D5200)
            PastamonType.LIGHT -> Color(0xFF5D5200)
            PastamonType.ELECTRIC -> Color(0xFF5D5200)
            PastamonType.AIR -> Color(0xFF00344D)
            PastamonType.ICE -> Color(0xFF00344D)
            PastamonType.VEGETABLE -> Color(0xFF1B3D00)
            PastamonType.HERB -> Color(0xFF1B3D1C)

            // Dark backgrounds need light text
            PastamonType.MEAT -> Color(0xFFFFFFFF)
            PastamonType.TOMATO -> Color(0xFFFFFFFF)
            PastamonType.POTATO -> Color(0xFFFFFFFF)
            PastamonType.FIRE -> Color(0xFFFFFFFF)
            PastamonType.DARK -> Color(0xFFFFFFFF)
            PastamonType.PSYCHIC -> Color(0xFFFFFFFF)
            PastamonType.STEEL -> Color(0xFFFFFFFF)
            PastamonType.WATER -> Color(0xFFFFFFFF)
            PastamonType.BUG -> Color(0xFF1B3D00)

            // Light backgrounds (new types)
            PastamonType.RICE -> Color(0xFF5D5200)
            PastamonType.PASTRY -> Color(0xFF5D4200)
        }
    }

    /**
     * Returns a darker shade of the type color for gradients or emphasis.
     */
    fun getDarkColor(type: PastamonType): Color {
        return when (type) {
            PastamonType.WHEAT -> Color(0xFFB8895A)
            PastamonType.CHEESE -> Color(0xFFFFC107)
            PastamonType.MEAT -> Color(0xFF5D4037)
            PastamonType.TOMATO -> Color(0xFFC62828)
            PastamonType.CREAM -> Color(0xFFFFF176)
            PastamonType.HERB -> Color(0xFF388E3C)
            PastamonType.VEGETABLE -> Color(0xFF689F38)
            PastamonType.EGG -> Color(0xFFFFF176)
            PastamonType.POTATO -> Color(0xFF6D4C41)
            PastamonType.FIRE -> Color(0xFFE64A19)
            PastamonType.ICE -> Color(0xFF29B6F6)
            PastamonType.ELECTRIC -> Color(0xFFFDD835)
            PastamonType.DARK -> Color(0xFF212121)
            PastamonType.LIGHT -> Color(0xFFFFF8E1)
            PastamonType.PSYCHIC -> Color(0xFF8E24AA)
            PastamonType.STEEL -> Color(0xFF546E7A)
            PastamonType.AIR -> Color(0xFF81D4FA)
            PastamonType.RICE -> Color(0xFFE8E4C9)
            PastamonType.PASTRY -> Color(0xFFC9A66B)
            PastamonType.WATER -> Color(0xFF1976D2)
            PastamonType.BUG -> Color(0xFF689F38)
        }
    }

    /**
     * Returns a lighter shade of the type color for backgrounds or highlights.
     */
    fun getLightColor(type: PastamonType): Color {
        return when (type) {
            PastamonType.WHEAT -> Color(0xFFE8C99B)
            PastamonType.CHEESE -> Color(0xFFFFE082)
            PastamonType.MEAT -> Color(0xFFBCAAA4)
            PastamonType.TOMATO -> Color(0xFFEF5350)
            PastamonType.CREAM -> Color(0xFFFFFDE7)
            PastamonType.HERB -> Color(0xFF81C784)
            PastamonType.VEGETABLE -> Color(0xFFAED581)
            PastamonType.EGG -> Color(0xFFFFFDE7)
            PastamonType.POTATO -> Color(0xFFD7CCC8)
            PastamonType.FIRE -> Color(0xFFFF8A65)
            PastamonType.ICE -> Color(0xFF81D4FA)
            PastamonType.ELECTRIC -> Color(0xFFFFF59D)
            PastamonType.DARK -> Color(0xFF616161)
            PastamonType.LIGHT -> Color(0xFFFFFFFF)
            PastamonType.PSYCHIC -> Color(0xFFCE93D8)
            PastamonType.STEEL -> Color(0xFFB0BEC5)
            PastamonType.AIR -> Color(0xFFE1F5FE)
            PastamonType.RICE -> Color(0xFFFFFAF0)
            PastamonType.PASTRY -> Color(0xFFEED9B6)
            PastamonType.WATER -> Color(0xFF64B5F6)
            PastamonType.BUG -> Color(0xFFAED581)
        }
    }
}
