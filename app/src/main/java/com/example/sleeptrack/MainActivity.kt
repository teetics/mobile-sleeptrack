package com.example.sleeptrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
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
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.components.SoftGradientBackground
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            SleepTrackTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MimpyTheme.colors.background
                ) { innerPadding ->
                    SoftGradientBackground(
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        SleepTrackHome()
                    }
                }
            }
        }
    }
}

@Composable
fun SleepTrackHome(modifier: Modifier = Modifier) {
    var records by remember {
        mutableStateOf<List<SleepRecord>>(emptyList())
    }

    var savedMessage by remember {
        mutableStateOf("")
    }

    val summary = calculateSleepSummary(records)

    val averageHours = summary.averageDurationMinutes / 60
    val averageMinutes = summary.averageDurationMinutes % 60

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SleepTrack",
                    style = MimpyTheme.typography.displayLarge,
                    color = MimpyTheme.colors.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Kenali kebiasaan tidurmu, mulai hari ini.",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            }

            MimpyImage(
                pose = MimpyPose.HAPPY,
                size = 80.dp
            )
        }

        SectionTitle("Ringkasan Tidur")

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryCard(
                title = "Total Catatan",
                value = summary.totalRecords.toString(),
                modifier = Modifier.weight(1f)
            )

            SummaryCard(
                title = "Rata-rata Tidur",
                value = "${averageHours}j ${averageMinutes}m",
                modifier = Modifier.weight(1f)
            )
        }

        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MimpyTheme.colors.surface
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    text = "Kualitas Tidur",
                    style = MimpyTheme.typography.titleMedium,
                    color = MimpyTheme.colors.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Baik: ${summary.goodQualityCount}  •  " +
                            "Cukup: ${summary.fairQualityCount}  •  " +
                            "Buruk: ${summary.poorQualityCount}",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            }
        }

        SectionTitle("Catat Tidurmu")

        SleepRecordForm(
            onSave = { record ->
                records = records + record
                savedMessage =
                    "Catatan berhasil disimpan. Total catatan sementara: ${records.size}"
            }
        )

        if (savedMessage.isNotBlank()) {
            Text(
                text = savedMessage,
                style = MimpyTheme.typography.bodyMedium,
                color = MimpyTheme.colors.mintAccent
            )
        }

        SectionTitle("Riwayat Tidur")

        SleepRecordHistory(records = records)

        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MimpyTheme.colors.primaryContainer
        ) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    text = "Tips Tidur Sehat",
                    style = MimpyTheme.typography.titleMedium,
                    color = MimpyTheme.colors.primary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Usahakan tidur dan bangun pada waktu yang teratur. " +
                            "Kurangi penggunaan ponsel menjelang tidur dan ciptakan " +
                            "lingkungan tidur yang nyaman. Catatan ini membantu " +
                            "mengenali kebiasaan tidur, bukan mendiagnosis gangguan tidur.",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textPrimary
                )
            }
        }

        Text(
            text = "SleepTrack • Catatan kebiasaan tidur",
            style = MimpyTheme.typography.labelMedium,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            color = MimpyTheme.colors.textSecondary
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MimpyTheme.typography.headlineMedium,
        color = MimpyTheme.colors.textPrimary
    )
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    ClayCard(
        modifier = modifier,
        containerColor = MimpyTheme.colors.surface
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MimpyTheme.typography.labelMedium,
                color = MimpyTheme.colors.textSecondary
            )
            Text(
                text = value,
                style = MimpyTheme.typography.displayLarge,
                color = MimpyTheme.colors.primary
            )
        }
    }
}

@Preview(name = "SleepTrackHome Light Mode", showBackground = true)
@Composable
fun SleepTrackHomeLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        SoftGradientBackground {
            SleepTrackHome()
        }
    }
}

@Preview(name = "SleepTrackHome Night Mode", showBackground = true)
@Composable
fun SleepTrackHomeNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        SoftGradientBackground {
            SleepTrackHome()
        }
    }
}
