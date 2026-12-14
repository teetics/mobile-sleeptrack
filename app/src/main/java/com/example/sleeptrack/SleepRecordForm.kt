package com.example.sleeptrack

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.ClayChip
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

@Composable
fun SleepRecordForm(
    onSave: (SleepRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    var date by remember { mutableStateOf("") }
    var sleepStart by remember { mutableStateOf("22:00") }
    var wakeUp by remember { mutableStateOf("06:00") }
    var quality by remember { mutableStateOf("") }
    var phoneUsage by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MimpyTheme.colors.primary,
        unfocusedBorderColor = MimpyTheme.colors.outline,
        focusedLabelColor = MimpyTheme.colors.primary,
        unfocusedLabelColor = MimpyTheme.colors.textSecondary,
        focusedTextColor = MimpyTheme.colors.textPrimary,
        unfocusedTextColor = MimpyTheme.colors.textPrimary,
        cursorColor = MimpyTheme.colors.primary
    )

    ClayCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MimpyTheme.colors.surface
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Isi Informasi Tidurmu",
                style = MimpyTheme.typography.headlineMedium,
                color = MimpyTheme.colors.textPrimary
            )

            OutlinedTextField(
                value = date,
                onValueChange = {
                    date = it
                    errorMessage = ""
                },
                label = { Text("Tanggal (YYYY-MM-DD)") },
                placeholder = { Text("2026-10-29") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = textFieldColors
            )

            OutlinedTextField(
                value = sleepStart,
                onValueChange = {
                    sleepStart = it
                    errorMessage = ""
                },
                label = { Text("Mulai Tidur (HH:mm)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii
                ),
                colors = textFieldColors
            )

            OutlinedTextField(
                value = wakeUp,
                onValueChange = {
                    wakeUp = it
                    errorMessage = ""
                },
                label = { Text("Waktu Bangun (HH:mm)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii
                ),
                colors = textFieldColors
            )

            Text(
                text = "Kualitas Tidur",
                style = MimpyTheme.typography.titleMedium,
                color = MimpyTheme.colors.textPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val qualities = listOf(
                    "Baik" to MimpyTheme.colors.mintAccent,
                    "Cukup" to MimpyTheme.colors.peachAccent,
                    "Buruk" to MimpyTheme.colors.lavenderAccent
                )

                qualities.forEach { (option, accentColor) ->
                    ClayChip(
                        selected = (quality == option),
                        onClick = {
                            quality = option
                            errorMessage = ""
                        },
                        selectedContainerColor = accentColor,
                        selectedContentColor = MimpyTheme.colors.textPrimary
                    ) {
                        Text(
                            text = option,
                            style = MimpyTheme.typography.labelMedium
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Menggunakan HP Sebelum Tidur?",
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                    Text(
                        text = if (phoneUsage) "Ya" else "Tidak",
                        style = MimpyTheme.typography.labelMedium,
                        color = MimpyTheme.colors.textSecondary
                    )
                }

                Switch(
                    checked = phoneUsage,
                    onCheckedChange = { phoneUsage = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MimpyTheme.colors.surface,
                        checkedTrackColor = MimpyTheme.colors.primary,
                        uncheckedThumbColor = MimpyTheme.colors.textSecondary,
                        uncheckedTrackColor = MimpyTheme.colors.outline
                    )
                )
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan Tambahan (opsional)") },
                placeholder = {
                    Text("Ceritakan bagaimana tidurmu...")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                colors = textFieldColors
            )

            if (errorMessage.isNotBlank()) {
                Text(
                    text = errorMessage,
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.peachAccent
                )
            }

            ClayButton(
                onClick = {
                    val validationError = validateSleepRecord(
                        date = date,
                        sleepStart = sleepStart,
                        wakeUp = wakeUp,
                        quality = quality
                    )

                    if (validationError != null) {
                        errorMessage = validationError
                    } else {
                        val record = SleepRecord(
                            date = date.trim(),
                            sleepStart = sleepStart,
                            wakeUp = wakeUp,
                            quality = quality,
                            phoneUsage = phoneUsage,
                            note = note.trim()
                        )

                        onSave(record)
                        errorMessage = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                containerColor = MimpyTheme.colors.primary,
                contentColor = MimpyTheme.colors.background
            ) {
                Text(
                    text = "Simpan Catatan",
                    style = MimpyTheme.typography.titleMedium
                )
            }

            ClayButton(
                onClick = {
                    date = ""
                    sleepStart = "22:00"
                    wakeUp = "06:00"
                    quality = ""
                    phoneUsage = false
                    note = ""
                    errorMessage = ""
                },
                modifier = Modifier.fillMaxWidth(),
                containerColor = MimpyTheme.colors.primaryContainer,
                contentColor = MimpyTheme.colors.textPrimary,
                elevation = 2.dp
            ) {
                Text(
                    text = "Reset Form",
                    style = MimpyTheme.typography.titleMedium
                )
            }
        }
    }
}

@Preview(name = "SleepRecordForm Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun SleepRecordFormLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        SleepRecordForm(onSave = {}, modifier = Modifier.padding(16.dp))
    }
}

@Preview(name = "SleepRecordForm Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun SleepRecordFormNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        SleepRecordForm(onSave = {}, modifier = Modifier.padding(16.dp))
    }
}
