package com.example.sleeptrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.theme.ClayCardShape
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

/**
 * Komponen ClayCard dengan Soft Claymorphism (Dual-Shadow & Top-Left Inner Highlight).
 * Corner radius utama: 28.dp
 */
@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MimpyTheme.colors.surface,
    shape: CornerBasedShape = ClayCardShape,
    elevation: Dp = 8.dp,
    highlightColor: Color = MimpyTheme.colors.innerHighlight,
    shadowColor: Color = MimpyTheme.colors.outerShadow,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val highlightBrush = Brush.linearGradient(
        colors = listOf(
            highlightColor,
            highlightColor.copy(alpha = 0.05f),
            Color.Transparent
        )
    )

    val shadowModifier = if (elevation > 0.dp) {
        Modifier.shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
            ambientColor = shadowColor,
            spotColor = shadowColor
        )
    } else {
        Modifier
    }

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(shadowModifier)
            .clip(shape)
            .background(color = containerColor, shape = shape)
            .border(width = 1.5.dp, brush = highlightBrush, shape = shape)
            .then(clickableModifier)
    ) {
        Column(content = content)
    }
}

@Preview(name = "ClayCard Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun ClayCardLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            ClayCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Kartu Tidur Clay",
                        style = MimpyTheme.typography.headlineMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Efek dual-shadow dan inner highlight timbul khas Soft Claymorphism.",
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textSecondary
                    )
                }
            }
        }
    }
}

@Preview(name = "ClayCard Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun ClayCardNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            ClayCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Kartu Ritual Malam",
                        style = MimpyTheme.typography.headlineMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Mode redup malam hari dengan aksen redup ramah mata.",
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textSecondary
                    )
                }
            }
        }
    }
}
