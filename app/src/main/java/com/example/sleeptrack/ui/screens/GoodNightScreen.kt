package com.example.sleeptrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoodNightScreen(
    viewModel: SleepViewModel,
    onNavigateToPamit: () -> Unit,
    onNavigateToGoodMorning: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val openRecord by viewModel.openRecord.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Ritual Selamat Malam",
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
                if (openRecord == null) {
                    MimpyImage(
                        pose = MimpyPose.SLEEPY,
                        size = 120.dp
                    )

                    ClayCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MimpyTheme.colors.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "Waktunya Istirahat",
                                style = MimpyTheme.typography.displayLarge,
                                color = MimpyTheme.colors.primary
                            )

                            Text(
                                text = "Tekan tombol 'Mulai Tidur Sekarang' untuk memulai sesi ritual malam. Layar akan diredupkan dan Mimpy menemanimu beristirahat.",
                                style = MimpyTheme.typography.bodyMedium,
                                color = MimpyTheme.colors.textSecondary
                            )

                            ClayButton(
                                onClick = {
                                    if (!isSubmitting) {
                                        viewModel.startGoodNightRitual(
                                            onSuccess = {
                                                coroutineScope.launch {
                                                    snackbarHostState.showSnackbar("Sesi tidur dimulai. Selamat malam!")
                                                }
                                            },
                                            onError = { err ->
                                                coroutineScope.launch {
                                                    snackbarHostState.showSnackbar(err)
                                                }
                                            }
                                        )
                                    }
                                },
                                enabled = !isSubmitting,
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = MimpyTheme.colors.primary,
                                contentColor = MimpyTheme.colors.background
                            ) {
                                Text(
                                    text = "Mulai Tidur Sekarang",
                                    style = MimpyTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                } else {
                    MimpyImage(
                        pose = MimpyPose.SLEEPING,
                        size = 130.dp
                    )

                    ClayCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MimpyTheme.colors.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "Sedang Tidur...",
                                style = MimpyTheme.typography.displayLarge,
                                color = MimpyTheme.colors.primary
                            )

                            Text(
                                text = "Tanggal: ${openRecord?.date}\nMulai Tidur: ${openRecord?.sleepStart}",
                                style = MimpyTheme.typography.bodyMedium,
                                color = MimpyTheme.colors.textPrimary
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            ClayButton(
                                onClick = onNavigateToPamit,
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = MimpyTheme.colors.primaryContainer,
                                contentColor = MimpyTheme.colors.textPrimary
                            ) {
                                Text(
                                    text = "Kirim Pamit Tidur",
                                    style = MimpyTheme.typography.titleMedium
                                )
                            }

                            ClayButton(
                                onClick = onNavigateToGoodMorning,
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = MimpyTheme.colors.primary,
                                contentColor = MimpyTheme.colors.background
                            ) {
                                Text(
                                    text = "Bangun / Selamat Pagi",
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

@Preview(name = "GoodNightScreen Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun GoodNightLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        // Preview placeholder
    }
}

@Preview(name = "GoodNightScreen Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun GoodNightNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        // Preview placeholder
    }
}
