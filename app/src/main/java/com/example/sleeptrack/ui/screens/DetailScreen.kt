package com.example.sleeptrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.data.SleepRecordEntity
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    recordId: Long,
    viewModel: SleepViewModel,
    onNavigateToEdit: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var record by remember { mutableStateOf<SleepRecordEntity?>(null) }

    LaunchedEffect(recordId) {
        record = viewModel.getRecordById(recordId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detail Catatan Tidur",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = MimpyTheme.colors.textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MimpyTheme.colors.background
                )
            )
        },
        containerColor = MimpyTheme.colors.background
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val currentRecord = record
            if (currentRecord != null) {
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Catatan #${currentRecord.id}",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.primary
                        )
                        Text(
                            text = "Tanggal: ${currentRecord.date}",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                        Text(
                            text = "Tidur: ${currentRecord.sleepStart}  •  Bangun: ${currentRecord.wakeUp ?: "-"}",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                        val durationText = currentRecord.durationMinutes?.let { "${it / 60}j ${it % 60}m" } ?: "-"
                        Text(
                            text = "Durasi Tidur: $durationText",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                        Text(
                            text = "Kualitas Tidur: ${currentRecord.quality}",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                        Text(
                            text = "Gawai Sebelum Tidur: ${if (currentRecord.phoneUsage) "Ya" else "Tidak"}",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textSecondary
                        )
                        if (currentRecord.note.isNotBlank()) {
                            Text(
                                text = "Catatan: ${currentRecord.note}",
                                style = MimpyTheme.typography.bodyMedium,
                                color = MimpyTheme.colors.textPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        ClayButton(
                            onClick = { onNavigateToEdit(currentRecord.id) },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.primary
                        ) {
                            Text(
                                text = "Edit Catatan Ini",
                                style = MimpyTheme.typography.titleMedium,
                                color = MimpyTheme.colors.background
                            )
                        }

                        ClayButton(
                            onClick = {
                                viewModel.deleteRecord(currentRecord) { onBack() }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.primaryContainer
                        ) {
                            Text(
                                text = "Hapus Catatan",
                                style = MimpyTheme.typography.titleMedium,
                                color = MimpyTheme.colors.textPrimary
                            )
                        }
                    }
                }
            } else {
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MimpyImage(
                            pose = MimpyPose.SLEEPY,
                            size = 80.dp
                        )
                        Text(
                            text = "Catatan #$recordId",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.primary
                        )
                        Text(
                            text = "Halaman Detail Catatan Tidur (Placeholder). Layar ini disembunyikan dari bottom bar.",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textSecondary
                        )
                        ClayButton(
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.primaryContainer
                        ) {
                            Text(
                                text = "Kembali ke Riwayat",
                                style = MimpyTheme.typography.titleMedium,
                                color = MimpyTheme.colors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
