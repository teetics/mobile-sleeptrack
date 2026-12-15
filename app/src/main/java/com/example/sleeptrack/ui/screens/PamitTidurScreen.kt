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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableIntStateOf as rememberIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.formatDuration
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

val PAMIT_TIDUR_TEMPLATES = listOf(
    "Mau off HP dulu ya teman-teman, waktunya istirahat biar besok segar. Good night!",
    "Udah jam istirahat nih, mau pamit tidur duluan ya. Jangan pada begadang terus!",
    "Mimpy menyuruhku tidur. Off HP dulu guys, selamat malam semuanya!",
    "Waktunya recharge energi. Selamat tidur teman-teman, have a good rest!",
    "Layar HP dimatikan, saatnya merem. Good night dan sampai jumpa besok!",
    "Udah ngantuk berat, mau merem duluan ya. Jangan lupa istirahat juga!"
)

val JANJI_TIDUR_TEMPLATES = listOf(
    "Janji tidur malam ini: aku akan tidur pukul {bedtime} dan bangun pukul {wake}. Semangat istirahat juga ya teman-teman!",
    "Komitmen malam ini: target tidur jam {bedtime}. Semoga besok bisa bangun segar jam {wake}. Good night!",
    "Malam ini aku janji off gawai lebih awal dan tidur jam {bedtime}. Doakan bisa istirahat nyenyak ya!"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PamitTidurScreen(
    viewModel: SleepViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val profile by viewModel.profile.collectAsState()
    val insightReport by viewModel.insightReport.collectAsState()

    var selectedSection by remember { mutableIntStateOf(0) } // 0: Pamit Tidur, 1: Janji Tidur, 2: Gaya Tidur

    var selectedPamitIndex by remember { mutableIntStateOf(0) }
    var selectedJanjiIndex by remember { mutableIntStateOf(0) }

    val targetBed = profile?.targetBedtime ?: "22:30"
    val targetWk = profile?.targetWake ?: "06:00"

    val currentJanjiText = remember(selectedJanjiIndex, targetBed, targetWk) {
        JANJI_TIDUR_TEMPLATES[selectedJanjiIndex]
            .replace("{bedtime}", targetBed)
            .replace("{wake}", targetWk)
    }

    val styleSummaryText = remember(profile, insightReport) {
        "🌙 Wawasan Tidur Mimpy\n" +
                "Pengguna: ${profile?.nickname ?: "Mahasiswa"}\n" +
                "Gaya Tidur: ${insightReport.sleepStyleTitle}\n" +
                "Keteraturan: ${insightReport.regularityBand} (Simpangan: ${insightReport.bedtimeDeviationMinutes}m)\n" +
                "Rata-rata Tidur: Pukul ${insightReport.averageBedtime}\n" +
                "Deskripsi: ${insightReport.sleepStyleDescription}\n\n" +
                "Yuk pantau tidurmu bersama Mimpy!"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Pamit Tidur & Berbagi",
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
                MimpyImage(
                    pose = MimpyPose.SLEEPY,
                    size = 100.dp
                )

                // Section Selector Tabs (No typing)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val sections = listOf("💬 Pamit Tidur", "🎯 Janji Tidur", "⭐ Gaya Tidur")
                    sections.forEachIndexed { idx, title ->
                        ClayChip(
                            selected = selectedSection == idx,
                            onClick = { selectedSection = idx },
                            modifier = Modifier.weight(1f),
                            selectedContainerColor = MimpyTheme.colors.primaryContainer,
                            selectedContentColor = MimpyTheme.colors.primary
                        ) {
                            Text(
                                text = title,
                                style = MimpyTheme.typography.labelMedium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                when (selectedSection) {
                    0 -> {
                        // Section 1: Pamit Tidur (Min 6 Templates)
                        Text(
                            text = "Pilih Template Pesan Pamit Tidur",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.primary
                        )

                        Text(
                            text = "Pilih template dengan mengetuk chip di bawah (tanpa mengetik), lalu kirim ke grup obrolan:",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textSecondary
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PAMIT_TIDUR_TEMPLATES.forEachIndexed { idx, template ->
                                ClayChip(
                                    selected = selectedPamitIndex == idx,
                                    onClick = { selectedPamitIndex = idx },
                                    modifier = Modifier.fillMaxWidth(),
                                    selectedContainerColor = MimpyTheme.colors.primaryContainer,
                                    selectedContentColor = MimpyTheme.colors.primary
                                ) {
                                    Text(
                                        text = "Template #${idx + 1}: \"$template\"",
                                        style = MimpyTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        ClayCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.surface
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Pratinjau Pesan Terpilih",
                                    style = MimpyTheme.typography.labelMedium,
                                    color = MimpyTheme.colors.textSecondary
                                )
                                Text(
                                    text = "\"${PAMIT_TIDUR_TEMPLATES[selectedPamitIndex]}\"",
                                    style = MimpyTheme.typography.titleMedium,
                                    color = MimpyTheme.colors.textPrimary
                                )
                                ClayButton(
                                    onClick = {
                                        shareTextSafely(
                                            context = context,
                                            text = PAMIT_TIDUR_TEMPLATES[selectedPamitIndex],
                                            title = "Bagikan Pamit Tidur"
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = MimpyTheme.colors.primary,
                                    contentColor = MimpyTheme.colors.background
                                ) {
                                    Text(
                                        text = "Kirim Pamit Tidur",
                                        style = MimpyTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }

                    1 -> {
                        // Section 2: Janji Tidur ke Teman
                        Text(
                            text = "Komitmen Janji Tidur Malam Ini",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.primary
                        )

                        Text(
                            text = "Bagikan target tidur dan bangunmu ke teman agar kamu lebih disiplin:",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textSecondary
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            JANJI_TIDUR_TEMPLATES.forEachIndexed { idx, template ->
                                ClayChip(
                                    selected = selectedJanjiIndex == idx,
                                    onClick = { selectedJanjiIndex = idx },
                                    modifier = Modifier.fillMaxWidth(),
                                    selectedContainerColor = MimpyTheme.colors.primaryContainer,
                                    selectedContentColor = MimpyTheme.colors.primary
                                ) {
                                    Text(
                                        text = "Janji #${idx + 1}",
                                        style = MimpyTheme.typography.labelMedium
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        ClayCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.surface
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Pratinjau Janji Tidur",
                                    style = MimpyTheme.typography.labelMedium,
                                    color = MimpyTheme.colors.textSecondary
                                )
                                Text(
                                    text = "\"$currentJanjiText\"",
                                    style = MimpyTheme.typography.titleMedium,
                                    color = MimpyTheme.colors.textPrimary
                                )
                                ClayButton(
                                    onClick = {
                                        shareTextSafely(
                                            context = context,
                                            text = currentJanjiText,
                                            title = "Bagikan Janji Tidur"
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = MimpyTheme.colors.primary,
                                    contentColor = MimpyTheme.colors.background
                                ) {
                                    Text(
                                        text = "Bagikan Janji Tidur",
                                        style = MimpyTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        // Section 3: Share Weekly Sleep Style Card as Text
                        Text(
                            text = "Bagikan Kartu Gaya Tidur",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.primary
                        )

                        Text(
                            text = "Bagikan ringkasan pencapaian wawasan tidur mingguanmu:",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textSecondary
                        )

                        ClayCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.surface
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Arketipe: ${insightReport.sleepStyleTitle}",
                                    style = MimpyTheme.typography.headlineMedium,
                                    color = MimpyTheme.colors.primary
                                )
                                Text(
                                    text = insightReport.sleepStyleDescription,
                                    style = MimpyTheme.typography.bodyMedium,
                                    color = MimpyTheme.colors.textPrimary
                                )
                                Text(
                                    text = "Pita Keteraturan: ${insightReport.regularityBand} (Rata-rata tidur: ${insightReport.averageBedtime})",
                                    style = MimpyTheme.typography.labelMedium,
                                    color = MimpyTheme.colors.textSecondary
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                ClayButton(
                                    onClick = {
                                        shareTextSafely(
                                            context = context,
                                            text = styleSummaryText,
                                            title = "Bagikan Gaya Tidur"
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    containerColor = MimpyTheme.colors.primary,
                                    contentColor = MimpyTheme.colors.background
                                ) {
                                    Text(
                                        text = "Bagikan Gaya Tidur",
                                        style = MimpyTheme.typography.titleMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "PamitTidurScreen Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun PamitTidurLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        // Preview placeholder
    }
}

@Preview(name = "PamitTidurScreen Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun PamitTidurNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        // Preview placeholder
    }
}
