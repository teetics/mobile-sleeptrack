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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.components.SoftGradientBackground
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme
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
    val profile by viewModel.profile.collectAsState()
    val openRecord by viewModel.openRecord.collectAsState()
    val insightReport by viewModel.insightReport.collectAsState()

    val dashboard = insightReport.dashboard

    // Dynamic mascot pose determination
    val dynamicPose = rememberDynamicPose(openRecord, dashboard.averageDurationMinutes, dashboard.mostFrequentQuality, dashboard.totalRecords)

    val averageHours = dashboard.averageDurationMinutes / 60
    val averageMinutes = dashboard.averageDurationMinutes % 60

    val qualityWithEmoji = when (dashboard.mostFrequentQuality) {
        "Baik" -> "😊 Baik"
        "Cukup" -> "😐 Cukup"
        "Buruk" -> "😫 Buruk"
        else -> "-"
    }

    SoftGradientBackground(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with dynamic mascot
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Halo, ${profile?.nickname ?: "Mahasiswa"}!",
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
                    pose = dynamicPose,
                    size = 85.dp
                )
            }

            // Active Session Banner if OPEN record exists
            if (openRecord != null) {
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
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

            // 4 Summary Metrics (2x2 Grid)
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MimpyTheme.colors.surface
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ringkasan Tidur Reaktif",
                        style = MimpyTheme.typography.headlineMedium,
                        color = MimpyTheme.colors.textPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryBox(
                            title = "Total Catatan",
                            value = "${dashboard.totalRecords}",
                            modifier = Modifier.weight(1f)
                        )
                        SummaryBox(
                            title = "Rata-rata Durasi",
                            value = if (dashboard.totalRecords > 0) "${averageHours}j ${averageMinutes}m" else "-",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryBox(
                            title = "Kualitas Terbanyak",
                            value = qualityWithEmoji,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryBox(
                            title = "Catatan Gawai",
                            value = "${dashboard.phoneUsageCount} malam",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Pita Keteraturan & Cerita Pagi Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ClayCard(
                    modifier = Modifier.weight(1f),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Pita Keteraturan",
                            style = MimpyTheme.typography.labelMedium,
                            color = MimpyTheme.colors.textSecondary
                        )
                        Text(
                            text = insightReport.regularityBand,
                            style = MimpyTheme.typography.titleMedium,
                            color = MimpyTheme.colors.primary
                        )
                    }
                }

                ClayCard(
                    modifier = Modifier.weight(1f),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Cerita Pagi Mimpy",
                            style = MimpyTheme.typography.labelMedium,
                            color = MimpyTheme.colors.textSecondary
                        )
                        Text(
                            text = if (dashboard.totalRecords > 0) "Gaya tidurmu '${insightReport.sleepStyleTitle}' terpantau stabil." else "Belum ada catatan selesai.",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                    }
                }
            }

            // Quick Actions & Rituals
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MimpyTheme.colors.surface
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Ritual & Aksi Cepat",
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
                        containerColor = MimpyTheme.colors.primaryContainer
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
                        containerColor = MimpyTheme.colors.primaryContainer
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
                            text = "Ganti Profil / Login PIN",
                            style = MimpyTheme.typography.titleMedium,
                            color = MimpyTheme.colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryBox(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    ClayCard(
        modifier = modifier,
        containerColor = MimpyTheme.colors.primaryContainer
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MimpyTheme.typography.labelMedium,
                color = MimpyTheme.colors.textSecondary
            )
            Text(
                text = value,
                style = MimpyTheme.typography.titleMedium,
                color = MimpyTheme.colors.primary
            )
        }
    }
}

@Composable
private fun rememberDynamicPose(
    openRecord: com.example.sleeptrack.data.SleepRecordEntity?,
    avgDurationMinutes: Int,
    mostFrequentQuality: String?,
    totalRecords: Int
): MimpyPose {
    return remember(openRecord, avgDurationMinutes, mostFrequentQuality, totalRecords) {
        when {
            openRecord != null -> MimpyPose.SLEEPING
            totalRecords == 0 -> MimpyPose.HAPPY
            avgDurationMinutes < 420 || mostFrequentQuality == "Buruk" -> MimpyPose.LATE_NIGHT
            else -> MimpyPose.FRESH
        }
    }
}

@Preview(name = "HomeScreen Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun HomeScreenLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        // Preview placeholder
    }
}

@Preview(name = "HomeScreen Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun HomeScreenNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        // Preview placeholder
    }
}
