package com.example.sleeptrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Tentang Aplikasi",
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
                    pose = MimpyPose.HAPPY,
                    size = 110.dp
                )

                Text(
                    text = "SleepTrack — Mimpy",
                    style = MimpyTheme.typography.displayLarge,
                    color = MimpyTheme.colors.primary
                )

                Text(
                    text = "Teman tidur reaktif dan edukatif untuk mahasiswa.",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )

                // 1. Version Card
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Versi Aplikasi",
                            style = MimpyTheme.typography.labelMedium,
                            color = MimpyTheme.colors.textSecondary
                        )
                        Text(
                            text = "v1.0 (UAS Release)",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.primary
                        )
                        Text(
                            text = "Proyek Pemrograman Bergerak — Kelompok 4",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                    }
                }

                // 2. Ethics Limit Card
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Batas Etika & Catatan Medis",
                            style = MimpyTheme.typography.labelMedium,
                            color = MimpyTheme.colors.peachAccent
                        )
                        Text(
                            text = "Bukan Alat Medis",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                        Text(
                            text = "Aplikasi Mimpy bersifat edukatif dan mandiri (self-monitoring). Aplikasi ini tidak mendiagnosis insomnia, sleep apnea, maupun gangguan tidur klinis apa pun, serta tidak menggantikan konsultasi tenaga medis atau psikolog profesional.",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                    }
                }

                // 3. Privacy & Local Storage Card
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Privasi & Keamanan Data",
                            style = MimpyTheme.typography.labelMedium,
                            color = MimpyTheme.colors.primary
                        )
                        Text(
                            text = "100% Offline & Lokal",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                        Text(
                            text = "Seluruh data profil, PIN (diamankan dengan hashing SHA-256 + salt), dan catatan tidur disimpan 100% secara lokal di perangkat Anda menggunakan Room Database tanpa mengirimkan data apa pun ke server eksternal.",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

@Preview(name = "AboutScreen Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun AboutLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        // Preview placeholder
    }
}

@Preview(name = "AboutScreen Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun AboutNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        // Preview placeholder
    }
}
