package com.example.sleeptrack.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

/**
 * Komponen sakelar/kartu interaktif read-only untuk penggunaan gawai sebelum tidur (phoneUsage: Boolean).
 */
@Composable
fun PhoneToggle(
    phoneUsage: Boolean,
    onPhoneUsageChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Menggunakan HP Sebelum Tidur?",
    subtitle: String? = null
) {
    ClayCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onPhoneUsageChanged(!phoneUsage) },
        containerColor = MimpyTheme.colors.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Smartphone,
                    contentDescription = title,
                    tint = if (phoneUsage) MimpyTheme.colors.primary else MimpyTheme.colors.textSecondary
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                    Text(
                        text = subtitle ?: if (phoneUsage) "Ya, berinteraksi dengan gawai" else "Tidak, langsung tidur",
                        style = MimpyTheme.typography.labelMedium,
                        color = MimpyTheme.colors.textSecondary
                    )
                }
            }

            Switch(
                checked = phoneUsage,
                onCheckedChange = onPhoneUsageChanged,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MimpyTheme.colors.surface,
                    checkedTrackColor = MimpyTheme.colors.primary,
                    uncheckedThumbColor = MimpyTheme.colors.textSecondary,
                    uncheckedTrackColor = MimpyTheme.colors.outline
                )
            )
        }
    }
}

@Preview(name = "PhoneToggle Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun PhoneToggleLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PhoneToggle(
                phoneUsage = true,
                onPhoneUsageChanged = {}
            )
            PhoneToggle(
                phoneUsage = false,
                onPhoneUsageChanged = {}
            )
        }
    }
}

@Preview(name = "PhoneToggle Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun PhoneToggleNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PhoneToggle(
                phoneUsage = true,
                onPhoneUsageChanged = {}
            )
        }
    }
}
