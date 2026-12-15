package com.example.sleeptrack.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.data.SleepRecordEntity
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel

@Composable
fun HistoryScreen(
    viewModel: SleepViewModel,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToForm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val records by viewModel.allRecords.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Riwayat Tidur",
            style = MimpyTheme.typography.displayLarge,
            color = MimpyTheme.colors.primary
        )

        Text(
            text = "Daftar catatan tidurmu. Ketuk untuk melihat detail.",
            style = MimpyTheme.typography.bodyMedium,
            color = MimpyTheme.colors.textSecondary
        )

        if (records.isEmpty()) {
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MimpyTheme.colors.surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                        text = "Tekan tombol di bawah untuk menambah catatan baru.",
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textSecondary
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(records, key = { it.id }) { record ->
                    HistoryItemCard(
                        record = record,
                        onClick = { onNavigateToDetail(record.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HistoryItemCard(
    record: SleepRecordEntity,
    onClick: () -> Unit
) {
    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        containerColor = MimpyTheme.colors.surface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Tanggal: ${record.date}",
                    style = MimpyTheme.typography.titleMedium,
                    color = MimpyTheme.colors.primary
                )
                Text(
                    text = record.quality,
                    style = MimpyTheme.typography.labelMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            }
            Text(
                text = "Mulai: ${record.sleepStart}  •  Bangun: ${record.wakeUp ?: "-"}",
                style = MimpyTheme.typography.bodyMedium,
                color = MimpyTheme.colors.textPrimary
            )
            val durationText = record.durationMinutes?.let { "${it / 60}j ${it % 60}m" } ?: "Durasi -"
            Text(
                text = "Durasi: $durationText",
                style = MimpyTheme.typography.bodyMedium,
                color = MimpyTheme.colors.textSecondary
            )
        }
    }
}
