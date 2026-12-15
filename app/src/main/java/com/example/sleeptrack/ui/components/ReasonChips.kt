package com.example.sleeptrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

data class ReasonOption(
    val code: String,
    val label: String,
    val icon: String
)

val REASON_OPTIONS = listOf(
    ReasonOption("tugas", "Tugas & Belajar", "📚"),
    ReasonOption("gawai", "Bermain Gawai", "📱"),
    ReasonOption("kafein", "Konsumsi Kafein", "☕"),
    ReasonOption("pikiran", "Banyak Pikiran", "💭"),
    ReasonOption("nongkrong", "Aktivitas Sosial", "👥"),
    ReasonOption("tenang", "Suasana Tenang", "🌙")
)

/**
 * Pemilih alasan begadang / faktor sebelum tidur multi-pilih menggunakan FlowRow & ClayChip.
 * Kode alasan sinkron dengan SleepInsightsEngine & VALID_REASONS.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReasonChips(
    selectedReasons: List<String>,
    onReasonsChanged: (List<String>) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Faktor Sebelum Tidur"
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                style = MimpyTheme.typography.titleMedium,
                color = MimpyTheme.colors.textPrimary
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            REASON_OPTIONS.forEach { option ->
                val isSelected = option.code in selectedReasons

                ClayChip(
                    selected = isSelected,
                    onClick = {
                        val newSelection = if (isSelected) {
                            selectedReasons - option.code
                        } else {
                            selectedReasons + option.code
                        }
                        onReasonsChanged(newSelection)
                    },
                    selectedContainerColor = MimpyTheme.colors.primaryContainer,
                    selectedContentColor = MimpyTheme.colors.primary,
                    unselectedContainerColor = MimpyTheme.colors.surface,
                    unselectedContentColor = MimpyTheme.colors.textSecondary
                ) {
                    Text(
                        text = "${option.icon} ${option.label}",
                        style = MimpyTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Preview(name = "ReasonChips Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun ReasonChipsLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ReasonChips(
                selectedReasons = listOf("tugas", "kafein"),
                onReasonsChanged = {}
            )
        }
    }
}

@Preview(name = "ReasonChips Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun ReasonChipsNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ReasonChips(
                selectedReasons = listOf("gawai", "pikiran"),
                onReasonsChanged = {}
            )
        }
    }
}
