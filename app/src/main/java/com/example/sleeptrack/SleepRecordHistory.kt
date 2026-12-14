package com.example.sleeptrack

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

@Composable
fun SleepRecordHistory(
    records: List<SleepRecord>,
    modifier: Modifier = Modifier
) {
    if (records.isEmpty()) {
        ClayCard(
            modifier = modifier.fillMaxWidth(),
            containerColor = MimpyTheme.colors.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MimpyImage(
                    pose = MimpyPose.SLEEPY,
                    size = 100.dp
                )

                Text(
                    text = "Belum Ada Catatan Tidur",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.textPrimary
                )

                Text(
                    text = "Catatan yang kamu simpan akan muncul di sini bersama Mimpy.",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            }
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            itemsIndexed(records) { index, record ->
                SleepRecordCard(
                    record = record,
                    number = index + 1
                )
            }
        }
    }
}

@Composable
private fun SleepRecordCard(
    record: SleepRecord,
    number: Int
) {
    val duration = calculateSleepDuration(
        sleepStart = record.sleepStart,
        wakeUp = record.wakeUp ?: ""
    )

    val durationText = if (duration != null) {
        "${duration / 60} jam ${duration % 60} menit"
    } else {
        "Durasi tidak tersedia"
    }

    ClayCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MimpyTheme.colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Catatan #$number",
                style = MimpyTheme.typography.titleMedium,
                color = MimpyTheme.colors.primary
            )

            Text(
                text = "Tanggal: ${record.date}",
                style = MimpyTheme.typography.bodyMedium,
                color = MimpyTheme.colors.textPrimary
            )

            Text(
                text = "Tidur: ${record.sleepStart}  •  Bangun: ${record.wakeUp ?: "-"}",
                style = MimpyTheme.typography.bodyMedium,
                color = MimpyTheme.colors.textPrimary
            )

            Text(
                text = "Durasi: $durationText",
                style = MimpyTheme.typography.bodyMedium,
                color = MimpyTheme.colors.textPrimary
            )

            Text(
                text = "Kualitas Tidur: ${record.quality}",
                style = MimpyTheme.typography.bodyMedium,
                color = MimpyTheme.colors.textPrimary
            )

            Text(
                text = "Menggunakan ponsel sebelum tidur: " +
                        if (record.phoneUsage) "Ya" else "Tidak",
                style = MimpyTheme.typography.bodyMedium,
                color = MimpyTheme.colors.textSecondary
            )

            if (record.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Catatan: ${record.note}",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textPrimary
                )
            }
        }
    }
}

@Preview(name = "SleepRecordHistory Empty Light", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun SleepRecordHistoryEmptyLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        SleepRecordHistory(records = emptyList(), modifier = Modifier.padding(16.dp))
    }
}

@Preview(name = "SleepRecordHistory List Light", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun SleepRecordHistoryListLightPreview() {
    val sampleRecords = listOf(
        SleepRecord(
            date = "2026-10-29",
            sleepStart = "22:00",
            wakeUp = "06:00",
            quality = "Baik",
            phoneUsage = false,
            note = "Tidur nyenyak sekali."
        )
    )
    SleepTrackTheme(darkTheme = false) {
        SleepRecordHistory(records = sampleRecords, modifier = Modifier.padding(16.dp))
    }
}
