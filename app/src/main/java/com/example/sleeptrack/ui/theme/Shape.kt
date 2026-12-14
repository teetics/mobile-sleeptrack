package com.example.sleeptrack.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Design Token Corner Radii
val ClayCardShape = RoundedCornerShape(28.dp)
val ClayButtonShape = RoundedCornerShape(20.dp)
val ClayChipShape = RoundedCornerShape(16.dp)

val Shapes = Shapes(
    small = ClayChipShape,
    medium = ClayButtonShape,
    large = ClayCardShape
)
