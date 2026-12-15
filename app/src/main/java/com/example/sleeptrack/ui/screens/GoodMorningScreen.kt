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
import com.example.sleeptrack.calculateSleepDuration
import com.example.sleeptrack.formatDuration
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.PhoneToggle
import com.example.sleeptrack.ui.components.QualityEmojiSelector
import com.example.sleeptrack.ui.components.ReasonChips
import com.example.sleeptrack.ui.components.SoftGradientBackground
import com.example.sleeptrack.ui.components.TimePickerField
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoodMorningScreen(
    viewModel: SleepViewModel,
    onCompleteSuccess: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val openRecord by viewModel.openRecord.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()

    var wakeUp by remember {
        mutableStateOf(SimpleDateFormat("HH:mm", Locale.US).format(Date()))
    }
    var quality by remember { mutableStateOf("Baik") }
    var reasonsList by remember { mutableStateOf<List<String>>(emptyList()) }
    var phoneUsage by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    var showOver16HoursDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(openRecord) {
        if (viewModel.isOver16Hours(openRecord)) {
            showOver16HoursDialog = true
        }
    }

    val calculatedDuration = remember(openRecord?.sleepStart, wakeUp) {
        if (openRecord != null) {
            calculateSleepDuration(openRecord!!.sleepStart, wakeUp)
        } else null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Ritual Selamat Pagi",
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
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Selamat Pagi!",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.textPrimary
                        )

                        Text(
                            text = "Konfirmasi jam bangun dan kualitas tidurmu untuk menyelesaikan sesi istirahat malam.",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textSecondary
                        )

                        TimePickerField(
                            selectedTime = wakeUp,
                            onTimeSelected = { wakeUp = it; errorMessage = "" },
                            label = "Waktu Bangun"
                        )

                        ClayCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = if (calculatedDuration != null && calculatedDuration in 60..960) {
                                MimpyTheme.colors.primaryContainer
                            } else {
                                MimpyTheme.colors.peachAccent.copy(alpha = 0.2f)
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Durasi Tidur",
                                    style = MimpyTheme.typography.labelMedium,
                                    color = MimpyTheme.colors.textSecondary
                                )
                                Text(
                                    text = if (calculatedDuration != null) formatDuration(calculatedDuration) else "Waktu tidak valid",
                                    style = MimpyTheme.typography.titleMedium,
                                    color = if (calculatedDuration != null && calculatedDuration in 60..960) {
                                        MimpyTheme.colors.primary
                                    } else {
                                        MimpyTheme.colors.peachAccent
                                    }
                                )
                            }
                        }

                        QualityEmojiSelector(
                            selectedQuality = quality,
                            onQualitySelected = { quality = it }
                        )

                        ReasonChips(
                            selectedReasons = reasonsList,
                            onReasonsChanged = { reasonsList = it }
                        )

                        PhoneToggle(
                            phoneUsage = phoneUsage,
                            onPhoneUsageChanged = { phoneUsage = it }
                        )

                        if (errorMessage.isNotBlank()) {
                            Text(
                                text = errorMessage,
                                style = MimpyTheme.typography.bodyMedium,
                                color = MimpyTheme.colors.peachAccent
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        ClayButton(
                            onClick = {
                                if (!isSubmitting) {
                                    viewModel.completeGoodMorningRitual(
                                        wakeUp = wakeUp,
                                        quality = quality,
                                        reasons = reasonsList,
                                        phoneUsage = phoneUsage,
                                        onSuccess = {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Selamat pagi! Sesi tidur berhasil diselesaikan.")
                                                onCompleteSuccess()
                                            }
                                        },
                                        onError = { err ->
                                            errorMessage = err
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
                                text = "Selesaikan Tidur",
                                style = MimpyTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }

    if (showOver16HoursDialog) {
        AlertDialog(
            onDismissRequest = { showOver16HoursDialog = false },
            title = {
                Text(
                    text = "Lupa tekan pagi?",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Sesi tidurmu telah berjalan lebih dari 16 jam. Silakan sesuaikan jam bangun yang sebenarnya di bawah ini.",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showOver16HoursDialog = false }) {
                    Text(
                        text = "OK, Mengerti",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.primary
                    )
                }
            },
            containerColor = MimpyTheme.colors.surface
        )
    }
}

@Preview(name = "GoodMorningScreen Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun GoodMorningLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        // Preview placeholder
    }
}

@Preview(name = "GoodMorningScreen Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun GoodMorningNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        // Preview placeholder
    }
}
