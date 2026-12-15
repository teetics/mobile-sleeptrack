package com.example.sleeptrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

data class QualityOption(
    val level: String,
    val emoji: String,
    val label: String
)

val QUALITY_OPTIONS = listOf(
    QualityOption("Baik", "😊", "Baik"),
    QualityOption("Cukup", "😐", "Cukup"),
    QualityOption("Buruk", "😫", "Buruk")
)

/**
 * Pemilih kualitas tidur 3 level (Buruk, Cukup, Baik) beserta emoji dalam gaya Soft Claymorphism.
 */
@Composable
fun QualityEmojiSelector(
    selectedQuality: String,
    onQualitySelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Kualitas Tidur"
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QUALITY_OPTIONS.forEach { option ->
                val isSelected = selectedQuality == option.level

                val accentColor = when (option.level) {
                    "Baik" -> MimpyTheme.colors.mintAccent
                    "Cukup" -> MimpyTheme.colors.peachAccent
                    else -> MimpyTheme.colors.lavenderAccent
                }

                ClayChip(
                    selected = isSelected,
                    onClick = { onQualitySelected(option.level) },
                    modifier = Modifier.weight(1f),
                    selectedContainerColor = accentColor,
                    selectedContentColor = MimpyTheme.colors.textPrimary,
                    unselectedContainerColor = MimpyTheme.colors.surface,
                    unselectedContentColor = MimpyTheme.colors.textSecondary
                ) {
                    Text(
                        text = "${option.emoji} ${option.label}",
                        style = MimpyTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Preview(name = "QualityEmojiSelector Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun QualityEmojiSelectorLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            QualityEmojiSelector(
                selectedQuality = "Baik",
                onQualitySelected = {}
            )
            QualityEmojiSelector(
                selectedQuality = "Cukup",
                onQualitySelected = {}
            )
        }
    }
}

@Preview(name = "QualityEmojiSelector Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun QualityEmojiSelectorNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            QualityEmojiSelector(
                selectedQuality = "Buruk",
                onQualitySelected = {}
            )
        }
    }
}
