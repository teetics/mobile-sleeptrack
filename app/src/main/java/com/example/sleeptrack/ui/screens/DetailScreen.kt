package com.example.sleeptrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.SleepInsightsEngine
import com.example.sleeptrack.data.SleepRecordEntity
import com.example.sleeptrack.formatDuration
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.ClayChip
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.components.SoftGradientBackground
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    recordId: Long,
    viewModel: SleepViewModel,
    onNavigateToEdit: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val recordState = viewModel.observeRecordById(recordId).collectAsState(initial = null)
    val record = recordState.value

    var isLoading by remember { mutableStateOf(true) }
    var isDeleting by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(recordId, record) {
        if (recordId <= 0L) {
            onBack()
            return@LaunchedEffect
        }
        kotlinx.coroutines.delay(150)
        isLoading = false
        if (record == null && !isDeleting) {
            onBack()
        }
    }

    val mascotPose = when (record?.quality) {
        "Baik" -> MimpyPose.FRESH
        "Cukup" -> MimpyPose.HAPPY
        "Buruk" -> MimpyPose.SLEEPY
        else -> MimpyPose.HAPPY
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
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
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
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (record != null) {
                    MimpyImage(
                        pose = mascotPose,
                        size = 100.dp
                    )

                    ClayCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MimpyTheme.colors.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Tanggal: ${record.date}",
                                    style = MimpyTheme.typography.headlineMedium,
                                    color = MimpyTheme.colors.primary
                                )
                                Text(
                                    text = when (record.quality) {
                                        "Baik" -> "😊 Baik"
                                        "Cukup" -> "😐 Cukup"
                                        "Buruk" -> "😫 Buruk"
                                        else -> record.quality
                                    },
                                    style = MimpyTheme.typography.titleMedium,
                                    color = MimpyTheme.colors.textPrimary
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Mulai Tidur",
                                        style = MimpyTheme.typography.labelMedium,
                                        color = MimpyTheme.colors.textSecondary
                                    )
                                    Text(
                                        text = record.sleepStart,
                                        style = MimpyTheme.typography.titleMedium,
                                        color = MimpyTheme.colors.textPrimary
                                    )
                                }
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Waktu Bangun",
                                        style = MimpyTheme.typography.labelMedium,
                                        color = MimpyTheme.colors.textSecondary
                                    )
                                    Text(
                                        text = record.wakeUp ?: "-",
                                        style = MimpyTheme.typography.titleMedium,
                                        color = MimpyTheme.colors.textPrimary
                                    )
                                }
                            }

                            ClayCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = MimpyTheme.colors.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Durasi Tidur",
                                        style = MimpyTheme.typography.labelMedium,
                                        color = MimpyTheme.colors.textSecondary
                                    )
                                    Text(
                                        text = formatDuration(record.durationMinutes),
                                        style = MimpyTheme.typography.headlineMedium,
                                        color = MimpyTheme.colors.primary
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Faktor Sebelum Tidur",
                                    style = MimpyTheme.typography.labelMedium,
                                    color = MimpyTheme.colors.textSecondary
                                )
                                val reasons = if (record.reasons.isNotBlank()) {
                                    record.reasons.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                } else emptyList()

                                if (reasons.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        reasons.forEach { code ->
                                            ClayChip(
                                                selected = false,
                                                onClick = {},
                                                unselectedContainerColor = MimpyTheme.colors.background,
                                                unselectedContentColor = MimpyTheme.colors.textPrimary
                                            ) {
                                                Text(
                                                    text = SleepInsightsEngine.reasonLabel(code),
                                                    style = MimpyTheme.typography.labelMedium
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "Tidak ada alasan tercatat",
                                        style = MimpyTheme.typography.bodyMedium,
                                        color = MimpyTheme.colors.textPrimary
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Penggunaan Gawai Sebelum Tidur",
                                    style = MimpyTheme.typography.labelMedium,
                                    color = MimpyTheme.colors.textSecondary
                                )
                                Text(
                                    text = if (record.phoneUsage) "📱 Pakai Gawai" else "🌙 Tanpa Gawai",
                                    style = MimpyTheme.typography.bodyMedium,
                                    color = MimpyTheme.colors.textPrimary
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Catatan Tambahan",
                                    style = MimpyTheme.typography.labelMedium,
                                    color = MimpyTheme.colors.textSecondary
                                )
                                Text(
                                    text = if (record.note.isNotBlank()) record.note else "Tidak ada catatan tambahan",
                                    style = MimpyTheme.typography.bodyMedium,
                                    color = MimpyTheme.colors.textPrimary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    ClayButton(
                        onClick = { onNavigateToEdit(record.id) },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MimpyTheme.colors.primary,
                        contentColor = MimpyTheme.colors.background
                    ) {
                        Text(
                            text = "Ubah Catatan",
                            style = MimpyTheme.typography.titleMedium
                        )
                    }

                    ClayButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MimpyTheme.colors.peachAccent,
                        contentColor = MimpyTheme.colors.textPrimary
                    ) {
                        Text(
                            text = "Hapus Catatan",
                            style = MimpyTheme.typography.titleMedium
                        )
                    }
                } else if (isLoading) {
                    MimpyImage(pose = MimpyPose.HAPPY, size = 90.dp)
                    Text(
                        text = "Memuat detail catatan...",
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textSecondary
                    )
                }
            }
        }
    }

    if (showDeleteDialog && record != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(
                    text = "Hapus Catatan Tidur?",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Tindakan ini akan menghapus catatan tanggal ${record.date} secara permanen dan tidak dapat dibatalkan.",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        isDeleting = true
                        coroutineScope.launch {
                            viewModel.deleteRecord(record) {
                                coroutineScope.launch {
                                    snackbarHostState.showSnackbar("Catatan tidur berhasil dihapus")
                                    onBack()
                                }
                            }
                        }
                    }
                ) {
                    Text(
                        text = "Hapus",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.peachAccent
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(
                        text = "Batal",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textSecondary
                    )
                }
            },
            containerColor = MimpyTheme.colors.surface
        )
    }
}

@Preview(name = "DetailScreen Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun DetailScreenLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        // Preview placeholder
    }
}

@Preview(name = "DetailScreen Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun DetailScreenNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        // Preview placeholder
    }
}
