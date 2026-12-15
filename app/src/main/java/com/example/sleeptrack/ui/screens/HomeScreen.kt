package com.example.sleeptrack.ui.screens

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel

@Composable
fun HomeScreen(
    viewModel: SleepViewModel,
    onNavigateToForm: () -> Unit,
    onNavigateToAuth: () -> Unit,
    onNavigateToGoodNight: () -> Unit,
    onNavigateToGoodMorning: () -> Unit,
    onNavigateToCatchUp: () -> Unit,
    onNavigateToPamit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalCount by viewModel.totalCount.collectAsState()
    val avgDuration by viewModel.averageDuration.collectAsState()
    val openRecord by viewModel.openRecord.collectAsState()

    val averageHours = (avgDuration?.toInt() ?: 0) / 60
    val averageMinutes = (avgDuration?.toInt() ?: 0) % 60

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Selamat Datang!",
                    style = MimpyTheme.typography.displayLarge,
                    color = MimpyTheme.colors.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Beranda • Teman tidur untuk mahasiswa",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            }

            MimpyImage(
                pose = MimpyPose.HAPPY,
                size = 80.dp
            )
        }

        // Active Session Banner if OPEN record exists
        if (openRecord != null) {
            ClayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState(), enabled = false),
                containerColor = MimpyTheme.colors.primaryContainer,
                onClick = onNavigateToGoodNight
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sesi Tidur Aktif (OPEN)",
                            style = MimpyTheme.typography.titleMedium,
                            color = MimpyTheme.colors.primary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Mulai sejak ${openRecord?.sleepStart}. Ketuk untuk ke Ritual Malam / Pagi.",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                    }
                    MimpyImage(pose = MimpyPose.SLEEPING, size = 50.dp, floatingEnabled = false)
                }
            }
        }

        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MimpyTheme.colors.surface
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Ringkasan Singkat",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ClayCard(
                        modifier = Modifier.weight(1f),
                        containerColor = MimpyTheme.colors.primaryContainer
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Total Catatan",
                                style = MimpyTheme.typography.labelMedium,
                                color = MimpyTheme.colors.textSecondary
                            )
                            Text(
                                text = "$totalCount",
                                style = MimpyTheme.typography.displayLarge,
                                color = MimpyTheme.colors.primary
                            )
                        }
                    }

                    ClayCard(
                        modifier = Modifier.weight(1f),
                        containerColor = MimpyTheme.colors.primaryContainer
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Rata-rata Tidur",
                                style = MimpyTheme.typography.labelMedium,
                                color = MimpyTheme.colors.textSecondary
                            )
                            Text(
                                text = "${averageHours}j ${averageMinutes}m",
                                style = MimpyTheme.typography.displayLarge,
                                color = MimpyTheme.colors.primary
                            )
                        }
                    }
                }
            }
        }

        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MimpyTheme.colors.surface
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ritual & Aksi",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.textPrimary
                )

                ClayButton(
                    onClick = onNavigateToGoodNight,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.primary
                ) {
                    Text(
                        text = "🌙 Ritual Selamat Malam",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.background
                    )
                }

                ClayButton(
                    onClick = onNavigateToGoodMorning,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.primaryContainer
                ) {
                    Text(
                        text = "☀️ Ritual Selamat Pagi",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                }

                ClayButton(
                    onClick = onNavigateToCatchUp,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Text(
                        text = "📅 Isi Susulan Tidur",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                }

                ClayButton(
                    onClick = onNavigateToPamit,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.primaryContainer
                ) {
                    Text(
                        text = "💬 Kirim Pamit Tidur",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                }

                ClayButton(
                    onClick = onNavigateToForm,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Text(
                        text = "+ Tambah Catatan Tidur (Form)",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                }

                ClayButton(
                    onClick = onNavigateToAuth,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Text(
                        text = "Ke Layar Autentikasi / PIN (Auth)",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                }
            }
        }
    }
}
