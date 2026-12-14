package com.example.sleeptrack.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.theme.ClayButtonShape
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

/**
 * Komponen ClayButton dengan Efek Ditekan (Pressed Effect), Dual-Shadow, dan Highlight.
 * Corner radius tombol: 20.dp
 */
@Composable
fun ClayButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MimpyTheme.colors.primary,
    contentColor: Color = Color.White,
    shape: CornerBasedShape = ClayButtonShape,
    elevation: Dp = 6.dp,
    highlightColor: Color = MimpyTheme.colors.innerHighlight,
    shadowColor: Color = MimpyTheme.colors.outerShadow,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    content: @Composable RowScope.() -> Unit
) {
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.95f else 1f,
        animationSpec = spring(stiffness = 500f),
        label = "clayButtonScale"
    )

    val currentElevation by animateDpAsState(
        targetValue = if (isPressed && enabled) 2.dp else if (enabled) elevation else 0.dp,
        label = "clayButtonElevation"
    )

    val actualContainerColor = if (enabled) {
        containerColor
    } else {
        containerColor.copy(alpha = 0.5f)
    }

    val highlightBrush = Brush.linearGradient(
        colors = listOf(
            highlightColor,
            highlightColor.copy(alpha = 0.05f),
            Color.Transparent
        )
    )

    val clickableModifier = if (enabled) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = currentElevation,
                shape = shape,
                clip = false,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .background(color = actualContainerColor, shape = shape)
            .border(width = 1.5.dp, brush = highlightBrush, shape = shape)
            .then(clickableModifier)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                content()
            }
        }
    }
}

@Preview(name = "ClayButton Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun ClayButtonLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ClayButton(onClick = {}) {
                Text(
                    text = "Mulai Ritual Tidur",
                    style = MimpyTheme.typography.titleMedium
                )
            }
        }
    }
}

@Preview(name = "ClayButton Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun ClayButtonNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ClayButton(
                onClick = {},
                contentColor = MimpyTheme.colors.background
            ) {
                Text(
                    text = "Selamat Malam",
                    style = MimpyTheme.typography.titleMedium
                )
            }
        }
    }
}
