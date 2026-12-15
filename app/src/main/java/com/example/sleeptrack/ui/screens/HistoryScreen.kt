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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.data.SleepRecordEntity
import com.example.sleeptrack.formatDuration
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.ClayChip
import com.example.sleeptrack.ui.components.DateRangeField
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.components.SoftGradientBackground
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel

@Composable
fun HistoryScreen(
    viewModel: SleepViewModel,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToForm: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rawRecords by viewModel.allRecords.collectAsState()
    val doneRecords = remember(rawRecords) { rawRecords.filter { it.status == "DONE" } }

    var startDate by remember { mutableStateOf<String?>(null) }
    var endDate by remember { mutableStateOf<String?>(null) }
    var selectedQuality by remember { mutableStateOf("Semua") } // "Semua", "Baik", "Cukup", "Buruk"
    var phoneFilter by remember { mutableStateOf<Boolean?>(null) } // null = Semua, true = Pakai Gawai, false = Tanpa Gawai
    var sortDescending by remember { mutableStateOf(true) } // true = Terbaru, false = Terlama

    val filteredRecords = remember(doneRecords, startDate, endDate, selectedQuality, phoneFilter, sortDescending) {
        doneRecords.filter { record ->
            val matchesStart = startDate == null || record.date >= startDate!!
            val matchesEnd = endDate == null || record.date <= endDate!!
            val matchesQuality = selectedQuality == "Semua" || record.quality.equals(selectedQuality, ignoreCase = true)
            val matchesPhone = phoneFilter == null || record.phoneUsage == phoneFilter

            matchesStart && matchesEnd && matchesQuality && matchesPhone
        }.sortedWith(
            if (sortDescending) {
                compareByDescending<SleepRecordEntity> { it.date }.thenByDescending { it.startedAt }
            } else {
                compareBy<SleepRecordEntity> { it.date }.thenBy { it.startedAt }
            }
        )
    }

    val isFilterActive = startDate != null || endDate != null || selectedQuality != "Semua" || phoneFilter != null || !sortDescending

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToForm,
                containerColor = MimpyTheme.colors.primary,
                contentColor = MimpyTheme.colors.background
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah Catatan Tidur"
                )
            }
        },
        containerColor = MimpyTheme.colors.background
    ) { innerPadding ->
        SoftGradientBackground(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Title
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Riwayat Tidur",
                            style = MimpyTheme.typography.displayLarge,
                            color = MimpyTheme.colors.primary
                        )
                        Text(
                            text = "Kelola dan filter catatan tidurmu",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textSecondary
                        )
                    }

                    if (isFilterActive) {
                        ClayChip(
                            selected = true,
                            onClick = {
                                startDate = null
                                endDate = null
                                selectedQuality = "Semua"
                                phoneFilter = null
                                sortDescending = true
                            },
                            selectedContainerColor = MimpyTheme.colors.primaryContainer,
                            selectedContentColor = MimpyTheme.colors.primary
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset",
                                modifier = Modifier.padding(end = 2.dp)
                            )
                            Text("Reset", style = MimpyTheme.typography.labelMedium)
                        }
                    }
                }

                // Filter & Sort Panel (No-typing components)
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Filter & Urutan",
                            style = MimpyTheme.typography.titleMedium,
                            color = MimpyTheme.colors.textPrimary
                        )

                        // 1. Date Range Filter
                        DateRangeField(
                            startDate = startDate,
                            endDate = endDate,
                            onRangeSelected = { start, end ->
                                startDate = start
                                endDate = end
                            },
                            label = "Rentang Tanggal"
                        )

                        // 2. Quality Filter Chips
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Kualitas Tidur",
                                style = MimpyTheme.typography.labelMedium,
                                color = MimpyTheme.colors.textSecondary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Semua", "Baik", "Cukup", "Buruk").forEach { qOption ->
                                    val isSelected = selectedQuality == qOption
                                    ClayChip(
                                        selected = isSelected,
                                        onClick = { selectedQuality = qOption },
                                        modifier = Modifier.weight(1f),
                                        selectedContainerColor = when (qOption) {
                                            "Baik" -> MimpyTheme.colors.mintAccent
                                            "Cukup" -> MimpyTheme.colors.peachAccent
                                            "Buruk" -> MimpyTheme.colors.lavenderAccent
                                            else -> MimpyTheme.colors.primaryContainer
                                        },
                                        selectedContentColor = MimpyTheme.colors.textPrimary
                                    ) {
                                        Text(
                                            text = qOption,
                                            style = MimpyTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }

                        // 3. Phone Usage Filter Chips
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Penggunaan Gawai",
                                style = MimpyTheme.typography.labelMedium,
                                color = MimpyTheme.colors.textSecondary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val phoneOptions = listOf(
                                    Triple("Semua", null, MimpyTheme.colors.primaryContainer),
                                    Triple("Pakai", true, MimpyTheme.colors.peachAccent),
                                    Triple("Tanpa", false, MimpyTheme.colors.mintAccent)
                                )
                                phoneOptions.forEach { (label, value, color) ->
                                    val isSelected = phoneFilter == value
                                    ClayChip(
                                        selected = isSelected,
                                        onClick = { phoneFilter = value },
                                        modifier = Modifier.weight(1f),
                                        selectedContainerColor = color,
                                        selectedContentColor = MimpyTheme.colors.textPrimary
                                    ) {
                                        Text(
                                            text = label,
                                            style = MimpyTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }

                        // 4. Sort Order Chips
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Urutan Waktu",
                                style = MimpyTheme.typography.labelMedium,
                                color = MimpyTheme.colors.textSecondary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ClayChip(
                                    selected = sortDescending,
                                    onClick = { sortDescending = true },
                                    modifier = Modifier.weight(1f),
                                    selectedContainerColor = MimpyTheme.colors.primaryContainer,
                                    selectedContentColor = MimpyTheme.colors.primary
                                ) {
                                    Text("Terbaru (Desc)", style = MimpyTheme.typography.labelMedium)
                                }

                                ClayChip(
                                    selected = !sortDescending,
                                    onClick = { sortDescending = false },
                                    modifier = Modifier.weight(1f),
                                    selectedContainerColor = MimpyTheme.colors.primaryContainer,
                                    selectedContentColor = MimpyTheme.colors.primary
                                ) {
                                    Text("Terlama (Asc)", style = MimpyTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                // Empty States & Records List
                if (rawRecords.isEmpty()) {
                    // Empty State 1 — No Data At All
                    ClayCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MimpyTheme.colors.surface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            MimpyImage(
                                pose = MimpyPose.SLEEPY,
                                size = 110.dp
                            )
                            Text(
                                text = "Belum Ada Catatan Tidur",
                                style = MimpyTheme.typography.headlineMedium,
                                color = MimpyTheme.colors.textPrimary
                            )
                            Text(
                                text = "Mulai catat tidurmu pertama kali bersama Mimpy untuk memantau kebiasaan istirahatmu.",
                                style = MimpyTheme.typography.bodyMedium,
                                color = MimpyTheme.colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            ClayButton(
                                onClick = onNavigateToForm,
                                containerColor = MimpyTheme.colors.primary,
                                contentColor = MimpyTheme.colors.background
                            ) {
                                Text(
                                    text = "Catat Tidur Pertama",
                                    style = MimpyTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                } else if (filteredRecords.isEmpty()) {
                    // Empty State 2 — Filter Results Empty
                    ClayCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MimpyTheme.colors.surface
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            MimpyImage(
                                pose = MimpyPose.LATE_NIGHT,
                                size = 110.dp
                            )
                            Text(
                                text = "Tidak Ada Catatan yang Sesuai",
                                style = MimpyTheme.typography.headlineMedium,
                                color = MimpyTheme.colors.textPrimary
                            )
                            Text(
                                text = "Tidak ditemukan catatan tidur yang cocok dengan kombinasi filter dan rentang tanggal yang kamu pilih.",
                                style = MimpyTheme.typography.bodyMedium,
                                color = MimpyTheme.colors.textSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            ClayButton(
                                onClick = {
                                    startDate = null
                                    endDate = null
                                    selectedQuality = "Semua"
                                    phoneFilter = null
                                    sortDescending = true
                                },
                                containerColor = MimpyTheme.colors.primary,
                                contentColor = MimpyTheme.colors.background
                            ) {
                                Text(
                                    text = "Reset Filter",
                                    style = MimpyTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                } else {
                    // Records List
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredRecords, key = { it.id }) { record ->
                            HistoryItemCard(
                                record = record,
                                onClick = { onNavigateToDetail(record.id) }
                            )
                        }
                    }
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
    val qualityEmoji = when (record.quality) {
        "Baik" -> "😊 Baik"
        "Cukup" -> "😐 Cukup"
        "Buruk" -> "😫 Buruk"
        else -> record.quality.ifBlank { "Belum dinilai" }
    }

    val phoneBadge = if (record.phoneUsage) "📱 Pakai Gawai" else "🌙 Tanpa Gawai"

    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        containerColor = MimpyTheme.colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = record.date,
                    style = MimpyTheme.typography.titleMedium,
                    color = MimpyTheme.colors.primary
                )
                Text(
                    text = qualityEmoji,
                    style = MimpyTheme.typography.labelMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            }

            Text(
                text = "Tidur: ${record.sleepStart}  •  Bangun: ${record.wakeUp ?: "-"}",
                style = MimpyTheme.typography.bodyMedium,
                color = MimpyTheme.colors.textPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Durasi: ${formatDuration(record.durationMinutes)}",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textPrimary
                )
                Text(
                    text = phoneBadge,
                    style = MimpyTheme.typography.labelMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            }

            if (record.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Catatan: ${record.note}",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            }
        }
    }
}

@Preview(name = "HistoryScreen Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun HistoryScreenLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        // Preview placeholder
    }
}

@Preview(name = "HistoryScreen Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun HistoryScreenNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        // Preview placeholder
    }
}
