package com.example.sleeptrack.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.R
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

/**
 * Pose maskot Mimpy sesuai spesifikasi Aset Maskot Mimpy (design-tokens.md).
 */
enum class MimpyPose(
    @param:DrawableRes val drawableRes: Int,
    val description: String
) {
    SLEEPY(R.drawable.mimpy_mengantuk, "Mimpy Mengantuk"),
    FRESH(R.drawable.mimpy_segar, "Mimpy Segar"),
    LATE_NIGHT(R.drawable.mimpy_begadang, "Mimpy Begadang"),
    HAPPY(R.drawable.mimpy_senang, "Mimpy Senang"),
    SLEEPING(R.drawable.mimpy_tidur, "Mimpy Tidur")
}

/**
 * Komponen MimpyImage dengan Animasi Melayang (Floating Animation).
 */
@Composable
fun MimpyImage(
    pose: MimpyPose,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    floatingEnabled: Boolean = true,
    contentDescription: String? = pose.description
) {
    MimpyImage(
        drawableRes = pose.drawableRes,
        modifier = modifier,
        size = size,
        floatingEnabled = floatingEnabled,
        contentDescription = contentDescription
    )
}

/**
 * Overload MimpyImage untuk merender drawable resource khusus dengan animasi melayang.
 */
@Composable
fun MimpyImage(
    @DrawableRes drawableRes: Int,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    floatingEnabled: Boolean = true,
    contentDescription: String? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "mimpyFloatingTransition")

    val offsetY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mimpyOffsetY"
    )

    val floatingModifier = if (floatingEnabled) {
        Modifier.graphicsLayer {
            translationY = offsetY.dp.toPx()
        }
    } else {
        Modifier
    }

    Image(
        painter = painterResource(id = drawableRes),
        contentDescription = contentDescription,
        modifier = modifier
            .size(size)
            .then(floatingModifier)
    )
}

@Preview(name = "MimpyImage Poses Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun MimpyImagePosesLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MimpyImage(pose = MimpyPose.HAPPY, size = 80.dp)
                Text("Senang", style = MimpyTheme.typography.labelMedium)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MimpyImage(pose = MimpyPose.FRESH, size = 80.dp)
                Text("Segar", style = MimpyTheme.typography.labelMedium)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MimpyImage(pose = MimpyPose.SLEEPY, size = 80.dp)
                Text("Mengantuk", style = MimpyTheme.typography.labelMedium)
            }
        }
    }
}

@Preview(name = "MimpyImage Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun MimpyImageNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MimpyImage(pose = MimpyPose.SLEEPING, size = 90.dp)
                Text(
                    "Tidur Pulas",
                    style = MimpyTheme.typography.labelMedium,
                    color = MimpyTheme.colors.textPrimary
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MimpyImage(pose = MimpyPose.LATE_NIGHT, size = 90.dp)
                Text(
                    "Begadang",
                    style = MimpyTheme.typography.labelMedium,
                    color = MimpyTheme.colors.textPrimary
                )
            }
        }
    }
}
