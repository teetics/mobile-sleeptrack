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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.calculateSleepDuration
import com.example.sleeptrack.formatDuration
import com.example.sleeptrack.todayDateString
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.DatePickerField
import com.example.sleeptrack.ui.components.PhoneToggle
import com.example.sleeptrack.ui.components.QualityEmojiSelector
import com.example.sleeptrack.ui.components.ReasonChips
import com.example.sleeptrack.ui.components.SoftGradientBackground
import com.example.sleeptrack.ui.components.TimePickerField
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatchUpScreen(
    viewModel: SleepViewModel,
    onSaveSuccess: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeProfile by viewModel.profile.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()

    var date by remember { mutableStateOf(todayDateString()) }
    var sleepStart by remember { mutableStateOf(activeProfile?.targetBedtime ?: "22:30") }
    var wakeUp by remember { mutableStateOf(activeProfile?.targetWake ?: "06:30") }
    var quality by remember { mutableStateOf("Baik") }
    var reasonsList by remember { mutableStateOf<List<String>>(emptyList()) }
    var phoneUsage by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val calculatedDuration = remember(sleepStart, wakeUp) {
        calculateSleepDuration(sleepStart, wakeUp)
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MimpyTheme.colors.primary,
        unfocusedBorderColor = MimpyTheme.colors.outline,
        focusedLabelColor = MimpyTheme.colors.primary,
        unfocusedLabelColor = MimpyTheme.colors.textSecondary,
        focusedTextColor = MimpyTheme.colors.textPrimary,
        unfocusedTextColor = MimpyTheme.colors.textPrimary,
        cursorColor = MimpyTheme.colors.primary
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Isi Susulan Tidur",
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
                            text = "Formulir Isi Susulan",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.textPrimary
                        )

                        Text(
                            text = "Catat hari yang terlewat dengan memilih tanggal serta jam tidur dan bangun targetmu.",
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.textSecondary
                        )

                        DatePickerField(
                            selectedDate = date,
                            onDateSelected = { date = it; errorMessage = "" },
                            label = "Tanggal Tidur Lampau"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TimePickerField(
                                selectedTime = sleepStart,
                                onTimeSelected = { sleepStart = it; errorMessage = "" },
                                label = "Mulai Tidur",
                                modifier = Modifier.weight(1f)
                            )
                            TimePickerField(
                                selectedTime = wakeUp,
                                onTimeSelected = { wakeUp = it; errorMessage = "" },
                                label = "Waktu Bangun",
                                modifier = Modifier.weight(1f)
                            )
                        }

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
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Durasi Terhitung:",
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

                        OutlinedTextField(
                            value = note,
                            onValueChange = { if (it.length <= 200) note = it },
                            label = { Text("Catatan Tambahan (opsional)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            colors = textFieldColors,
                            supportingText = {
                                Text(
                                    text = "${note.length}/200",
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.End,
                                    style = MimpyTheme.typography.labelMedium,
                                    color = MimpyTheme.colors.textSecondary
                                )
                            }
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
                                    viewModel.saveCatchUpRecord(
                                        date = date,
                                        sleepStart = sleepStart,
                                        wakeUp = wakeUp,
                                        quality = quality,
                                        reasons = reasonsList,
                                        phoneUsage = phoneUsage,
                                        note = note,
                                        onSuccess = {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Isi susulan berhasil disimpan.")
                                                onSaveSuccess()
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
                                text = "Simpan Isi Susulan",
                                style = MimpyTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "CatchUpScreen Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun CatchUpLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        // Preview placeholder
    }
}

@Preview(name = "CatchUpScreen Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun CatchUpNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        // Preview placeholder
    }
}
