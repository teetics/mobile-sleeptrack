package com.example.sleeptrack.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

/**
 * Komponen dropdown read-only (100% tanpa keyboard) yang menampilkan nilai terpilih dalam container bergaya clay
 * dan membuka DropdownMenu pilihan opsi saat diklik.
 */
@Composable
fun DropdownField(
    selectedValue: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Pilihan",
    placeholder: String = "Pilih Opsi",
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        ClayCard(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled) { expanded = true },
            containerColor = MimpyTheme.colors.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (label.isNotBlank()) {
                        Text(
                            text = label,
                            style = MimpyTheme.typography.labelMedium,
                            color = MimpyTheme.colors.textSecondary
                        )
                    }
                    Text(
                        text = selectedValue.ifBlank { placeholder },
                        style = MimpyTheme.typography.bodyMedium,
                        color = if (selectedValue.isNotBlank()) MimpyTheme.colors.textPrimary else MimpyTheme.colors.textSecondary
                    )
                }

                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = label,
                    tint = MimpyTheme.colors.primary
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .background(MimpyTheme.colors.surface)
        ) {
            options.forEach { option ->
                val isSelected = option == selectedValue

                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            style = MimpyTheme.typography.bodyMedium,
                            color = if (isSelected) MimpyTheme.colors.primary else MimpyTheme.colors.textPrimary
                        )
                    },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Preview(name = "DropdownField Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun DropdownFieldLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DropdownField(
                selectedValue = "Baik",
                options = listOf("Baik", "Cukup", "Buruk"),
                onOptionSelected = {},
                label = "Kualitas Tidur"
            )
            DropdownField(
                selectedValue = "",
                options = listOf("Si Teratur", "Nokturnal Sosial", "Pejuang Deadline"),
                onOptionSelected = {},
                label = "Gaya Tidur awal"
            )
        }
    }
}

@Preview(name = "DropdownField Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun DropdownFieldNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DropdownField(
                selectedValue = "Si Teratur",
                options = listOf("Si Teratur", "Nokturnal Sosial", "Pejuang Deadline"),
                onOptionSelected = {},
                label = "Gaya Tidur"
            )
        }
    }
}
