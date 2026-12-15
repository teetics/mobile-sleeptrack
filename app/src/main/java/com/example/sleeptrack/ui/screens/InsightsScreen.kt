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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.SleepInsightsEngine
import com.example.sleeptrack.shareTextSafely
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.ClayChip
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.components.SoftGradientBackground
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel
import androidx.compose.ui.platform.LocalContext

private fun poseFromString(poseStr: String?): MimpyPose = when (poseStr) {
    "mimpy_segar" -> MimpyPose.FRESH
    "mimpy_senang" -> MimpyPose.HAPPY
    "mimpy_begadang" -> MimpyPose.LATE_NIGHT
    "mimpy_mengantuk" -> MimpyPose.SLEEPY
    "mimpy_tidur" -> MimpyPose.SLEEPING
    else -> MimpyPose.HAPPY
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InsightsScreen(
    viewModel: SleepViewModel,
    modifier: Modifier = Modifier
) {
    val insightReport by viewModel.insightReport.collectAsState()
    val totalDone = insightReport.dashboard.totalRecords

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Wawasan Tidur",
                        style = MimpyTheme.typography.displayLarge,
                        color = MimpyTheme.colors.primary
                    )
                    Text(
                        text = "Analisis dan kebiasaan istirahatmu",
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textSecondary
                    )
                }

                MimpyImage(
                    pose = poseFromString(insightReport.mascotPose),
                    size = 75.dp
                )
            }

            // 1. Weekly Sleep Style Card
            val profile by viewModel.profile.collectAsState()
            val context = LocalContext.current

            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MimpyTheme.colors.surface
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Gaya Tidur Mingguan",
                        style = MimpyTheme.typography.labelMedium,
                        color = MimpyTheme.colors.textSecondary
                    )
                    Text(
                        text = insightReport.sleepStyleTitle,
                        style = MimpyTheme.typography.headlineMedium,
                        color = MimpyTheme.colors.primary
                    )
                    Text(
                        text = insightReport.sleepStyleDescription,
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textPrimary
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    ClayButton(
                        onClick = {
                            val shareText = "🌙 Wawasan Tidur Mimpy\n" +
                                    "Pengguna: ${profile?.nickname ?: "Mahasiswa"}\n" +
                                    "Gaya Tidur: ${insightReport.sleepStyleTitle}\n" +
                                    "Keteraturan: ${insightReport.regularityBand} (Simpangan: ${insightReport.bedtimeDeviationMinutes}m)\n" +
                                    "Rata-rata Tidur: Pukul ${insightReport.averageBedtime}\n" +
                                    "Deskripsi: ${insightReport.sleepStyleDescription}\n\n" +
                                    "Yuk pantau tidurmu bersama Mimpy!"
                            shareTextSafely(context, shareText, "Bagikan Gaya Tidur")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MimpyTheme.colors.primaryContainer,
                        contentColor = MimpyTheme.colors.textPrimary
                    ) {
                        Text(
                            text = "Bagikan Gaya Tidur",
                            style = MimpyTheme.typography.titleMedium
                        )
                    }
                }
            }

            // 2. Regularity Band Card
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MimpyTheme.colors.surface
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Pita Keteraturan Jadwal",
                        style = MimpyTheme.typography.labelMedium,
                        color = MimpyTheme.colors.textSecondary
                    )
                    Text(
                        text = insightReport.regularityBand,
                        style = MimpyTheme.typography.headlineMedium,
                        color = MimpyTheme.colors.primary
                    )
                    Text(
                        text = "Rata-rata tidur pukul ${insightReport.averageBedtime} dengan variasi simpangan ${insightReport.bedtimeDeviationMinutes} menit.",
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                }
            }

            // 3. Top Reasons Card
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MimpyTheme.colors.surface
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Faktor / Alasan Sering Muncul",
                        style = MimpyTheme.typography.labelMedium,
                        color = MimpyTheme.colors.textSecondary
                    )

                    val topReasons = insightReport.topReasons
                    if (topReasons.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            topReasons.forEach { (code, count) ->
                                ClayChip(
                                    selected = true,
                                    onClick = {},
                                    selectedContainerColor = MimpyTheme.colors.primaryContainer,
                                    selectedContentColor = MimpyTheme.colors.primary
                                ) {
                                    Text(
                                        text = "${SleepInsightsEngine.reasonLabel(code)} ($count x)",
                                        style = MimpyTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "Belum ada faktor begadang yang tercatat.",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textSecondary
                        )
                    }
                }
            }

            // 4. Sleep Pattern Card (Requires >= 14 records)
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MimpyTheme.colors.primaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Pola Tidurmu (Analisis 14 Malam)",
                        style = MimpyTheme.typography.headlineMedium,
                        color = MimpyTheme.colors.primary
                    )

                    if (!insightReport.isPatternUnlocked) {
                        val remaining = insightReport.remainingRecordsForPattern
                        val progress = (totalDone.toFloat() / 14f).coerceIn(0f, 1f)

                        Text(
                            text = "Butuh $remaining catatan lagi untuk membuka analisis mendalam Pola Tidurmu (saat ini $totalDone/14).",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textPrimary
                        )

                        Spacer(modifier = Modifier.height(2.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = MimpyTheme.colors.primary,
                            trackColor = MimpyTheme.colors.surface
                        )
                    } else {
                        Text(
                            text = insightReport.patternObservationText ?: "Analisis pola tidur terbuka.",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                    }
                }
            }

            // 5. Educational Disclaimer Banner
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MimpyTheme.colors.surface
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Catatan Edukatif",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.primary
                    )
                    Text(
                        text = "Seluruh wawasan (insight) dan pengamatan pada aplikasi Mimpy bersifat edukatif dan mandiri, serta tidak menggantikan diagnosis medis profesional.",
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textSecondary
                    )
                }
            }
        }
    }
}

@Preview(name = "InsightsScreen Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun InsightsLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        // Preview placeholder
    }
}

@Preview(name = "InsightsScreen Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun InsightsNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        // Preview placeholder
    }
}
