package com.example.sleeptrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

/**
 * Keypad angka khusus PIN 4 digit (100% tanpa TextField & tanpa keyboard sistem).
 * Menggunakan ClayButton taktil dan indikator 4 titik PIN.
 */
@Composable
fun PinNumpad(
    pin: String,
    onPinChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
    onPinComplete: (String) -> Unit = {},
    title: String = "Masukkan PIN 4-Digit"
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        if (title.isNotBlank()) {
            Text(
                text = title,
                style = MimpyTheme.typography.headlineMedium,
                color = MimpyTheme.colors.textPrimary
            )
        }

        // 4-Digit PIN Indicator Dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(4) { index ->
                val isFilled = index < pin.length

                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(
                            if (isFilled) MimpyTheme.colors.primary else MimpyTheme.colors.primaryContainer
                        )
                        .border(
                            width = 1.5.dp,
                            color = if (isFilled) MimpyTheme.colors.primary else MimpyTheme.colors.outline,
                            shape = CircleShape
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Numpad Grid (1-9, C, 0, ⌫)
        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("C", "0", "DEL")
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            rows.forEach { rowKeys ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowKeys.forEach { key ->
                        ClayButton(
                            onClick = {
                                when (key) {
                                    "C" -> onPinChanged("")
                                    "DEL" -> {
                                        if (pin.isNotEmpty()) {
                                            onPinChanged(pin.dropLast(1))
                                        }
                                    }
                                    else -> {
                                        if (pin.length < 4) {
                                            val newPin = pin + key
                                            onPinChanged(newPin)
                                            if (newPin.length == 4) {
                                                onPinComplete(newPin)
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.size(72.dp),
                            containerColor = MimpyTheme.colors.surface,
                            contentColor = MimpyTheme.colors.textPrimary,
                            elevation = 4.dp
                        ) {
                            when (key) {
                                "DEL" -> {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                        contentDescription = "Hapus Angka",
                                        tint = MimpyTheme.colors.primary
                                    )
                                }
                                "C" -> {
                                    Text(
                                        text = "C",
                                        style = MimpyTheme.typography.titleMedium,
                                        color = MimpyTheme.colors.textSecondary
                                    )
                                }
                                else -> {
                                    Text(
                                        text = key,
                                        style = MimpyTheme.typography.headlineMedium,
                                        color = MimpyTheme.colors.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "PinNumpad Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun PinNumpadLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PinNumpad(
                pin = "12",
                onPinChanged = {}
            )
        }
    }
}

@Preview(name = "PinNumpad Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun PinNumpadNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PinNumpad(
                pin = "1234",
                onPinChanged = {}
            )
        }
    }
}
