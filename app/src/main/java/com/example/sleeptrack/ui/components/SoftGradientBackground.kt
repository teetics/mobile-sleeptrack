package com.example.sleeptrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

/**
 * Modifier extension untuk menerapkan latar belakang gradien lembut berbasis token warna.
 */
fun Modifier.softGradientBackground(): Modifier = composed {
    val gradientBrush = Brush.verticalGradient(
        colors = listOf(
            MimpyTheme.colors.gradientTop,
            MimpyTheme.colors.gradientBottom
        )
    )
    this.background(brush = gradientBrush)
}

/**
 * Container Composable dengan latar gradien lembut berbasis token warna MimpyTheme.
 */
@Composable
fun SoftGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .softGradientBackground(),
        content = content
    )
}

@Preview(name = "SoftGradientBackground Light Mode", showBackground = true)
@Composable
fun SoftGradientBackgroundLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        SoftGradientBackground {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Latar Gradien Lembut (Light Mode)",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                ClayCard {
                    Text(
                        text = "Konten di atas latar gradien lembut.",
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Preview(name = "SoftGradientBackground Night Mode", showBackground = true)
@Composable
fun SoftGradientBackgroundNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        SoftGradientBackground {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Latar Gradien Lembut (Night Mode)",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.textPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                ClayCard {
                    Text(
                        text = "Mode malam dengan nuansa redup ramah mata.",
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textPrimary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}
