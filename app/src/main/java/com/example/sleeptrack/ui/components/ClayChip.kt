package com.example.sleeptrack.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.theme.ClayChipShape
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

/**
 * Komponen ClayChip dengan bentuk membulat 16.dp, efek soft clay shadow & highlight.
 * Mendukung status terpilih (selected) dan tidak terpilih (unselected).
 */
@Composable
fun ClayChip(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: CornerBasedShape = ClayChipShape,
    selectedContainerColor: Color = MimpyTheme.colors.primaryContainer,
    selectedContentColor: Color = MimpyTheme.colors.primary,
    unselectedContainerColor: Color = MimpyTheme.colors.surface,
    unselectedContentColor: Color = MimpyTheme.colors.textSecondary,
    highlightColor: Color = MimpyTheme.colors.innerHighlight,
    shadowColor: Color = MimpyTheme.colors.outerShadow,
    content: @Composable RowScope.() -> Unit
) {
    val containerColor = if (selected) selectedContainerColor else unselectedContainerColor
    val contentColor = if (selected) selectedContentColor else unselectedContentColor
    val targetElevation: Dp = if (selected) 4.dp else 2.dp

    val elevation by animateDpAsState(
        targetValue = targetElevation,
        label = "clayChipElevation"
    )

    val highlightBrush = Brush.linearGradient(
        colors = listOf(
            highlightColor,
            highlightColor.copy(alpha = 0.05f),
            Color.Transparent
        )
    )

    val clickableModifier = if (enabled) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                clip = false,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .background(color = containerColor, shape = shape)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                brush = if (selected) highlightBrush else Brush.linearGradient(
                    listOf(MimpyTheme.colors.outline, MimpyTheme.colors.outline.copy(alpha = 0.5f))
                ),
                shape = shape
            )
            .then(clickableModifier)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                content()
            }
        }
    }
}

@Preview(name = "ClayChip Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun ClayChipLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ClayChip(selected = true, onClick = {}) {
                Text(
                    text = "Baik (Terpilih)",
                    style = MimpyTheme.typography.labelMedium
                )
            }
            ClayChip(selected = false, onClick = {}) {
                Text(
                    text = "Cukup",
                    style = MimpyTheme.typography.labelMedium
                )
            }
            ClayChip(selected = false, onClick = {}) {
                Text(
                    text = "Buruk",
                    style = MimpyTheme.typography.labelMedium
                )
            }
        }
    }
}

@Preview(name = "ClayChip Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun ClayChipNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ClayChip(selected = true, onClick = {}) {
                Text(
                    text = "Tidur Nyenyak",
                    style = MimpyTheme.typography.labelMedium
                )
            }
            ClayChip(selected = false, onClick = {}) {
                Text(
                    text = "Begadang",
                    style = MimpyTheme.typography.labelMedium
                )
            }
        }
    }
}
