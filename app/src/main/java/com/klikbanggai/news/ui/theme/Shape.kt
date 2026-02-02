package com.klikbanggai.news.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

// Custom shapes for specific components
object AppShapes {
    val CardShape = RoundedCornerShape(16.dp)
    val ChipShape = RoundedCornerShape(50) // Pill shape for modern look
    val ButtonShape = RoundedCornerShape(12.dp)
    val BottomSheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    val ImageShape = RoundedCornerShape(16.dp)
    val SearchBarShape = RoundedCornerShape(28.dp)
    val NavigationPillShape = RoundedCornerShape(50)
}
