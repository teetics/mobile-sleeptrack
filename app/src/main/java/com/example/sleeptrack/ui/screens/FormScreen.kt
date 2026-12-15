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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.sleeptrack.data.SleepRecordEntity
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
import com.example.sleeptrack.validateSleepRecord
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormScreen(
    recordId: Long?,
    viewModel: SleepViewModel,
    onSaveComplete: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeProfile by viewModel.profile.collectAsState()
    val isEditMode = recordId != null && recordId > 0L

    var date by remember { mutableStateOf(todayDateString()) }
    var sleepStart by remember { mutableStateOf("22:30") }
    var wakeUp by remember { mutableStateOf("06:30") }
    var quality by remember { mutableStateOf("Baik") }
    var reasonsList by remember { mutableStateOf<List<String>>(emptyList()) }
    var phoneUsage by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }

    var initialRecord by remember { mutableStateOf<SleepRecordEntity?>(null) }

    var dateError by remember { mutableStateOf("") }
    var timeError by remember { mutableStateOf("") }
    var noteError by remember { mutableStateOf("") }
    var generalError by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(recordId, activeProfile) {
        if (isEditMode) {
            val loaded = viewModel.getRecordById(recordId)
            if (loaded != null) {
                initialRecord = loaded
                date = loaded.date
                sleepStart = loaded.sleepStart
                wakeUp = loaded.wakeUp ?: "06:30"
                quality = loaded.quality.ifBlank { "Baik" }
                phoneUsage = loaded.phoneUsage
                reasonsList = if (loaded.reasons.isNotBlank()) {
                    loaded.reasons.split(",").map { it.trim() }.filter { it.isNotBlank() }
                } else emptyList()
                note = loaded.note
            }
        } else {
            sleepStart = activeProfile?.targetBedtime ?: "22:30"
            wakeUp = activeProfile?.targetWake ?: "06:30"
        }
    }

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
                        text = if (isEditMode) "Ubah Catatan Tidur" else "Tambah Catatan Tidur",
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
                            text = if (isEditMode) "Formulir Ubah Catatan" else "Formulir Catat Tidur",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.textPrimary
                        )

                        // 1. Tanggal (DatePickerField)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            DatePickerField(
                                selectedDate = date,
                                onDateSelected = {
                                    date = it
                                    dateError = ""
                                    generalError = ""
                                },
                                label = "Tanggal Tidur"
                            )
                            if (dateError.isNotBlank()) {
                                Text(
                                    text = dateError,
                                    style = MimpyTheme.typography.labelMedium,
                                    color = MimpyTheme.colors.peachAccent
                                )
                            }
                        }

                        // 2. Jam Tidur & Jam Bangun (TimePickerFields)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TimePickerField(
                                    selectedTime = sleepStart,
                                    onTimeSelected = {
                                        sleepStart = it
                                        timeError = ""
                                        generalError = ""
                                    },
                                    label = "Mulai Tidur",
                                    modifier = Modifier.weight(1f)
                                )

                                TimePickerField(
                                    selectedTime = wakeUp,
                                    onTimeSelected = {
                                        wakeUp = it
                                        timeError = ""
                                        generalError = ""
                                    },
                                    label = "Waktu Bangun",
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // Live Real-Time Duration Card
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
                                        text = if (calculatedDuration != null) formatDuration(calculatedDuration) else "Jam tidak valid",
                                        style = MimpyTheme.typography.titleMedium,
                                        color = if (calculatedDuration != null && calculatedDuration in 60..960) {
                                            MimpyTheme.colors.primary
                                        } else {
                                            MimpyTheme.colors.peachAccent
                                        }
                                    )
                                }
                            }

                            if (timeError.isNotBlank()) {
                                Text(
                                    text = timeError,
                                    style = MimpyTheme.typography.labelMedium,
                                    color = MimpyTheme.colors.peachAccent
                                )
                            } else if (calculatedDuration == null) {
                                Text(
                                    text = "Jam tidur dan jam bangun tidak boleh sama.",
                                    style = MimpyTheme.typography.labelMedium,
                                    color = MimpyTheme.colors.peachAccent
                                )
                            } else if (calculatedDuration !in 60..960) {
                                Text(
                                    text = "Durasi tidur harus antara 1 jam (60m) sampai 16 jam (960m).",
                                    style = MimpyTheme.typography.labelMedium,
                                    color = MimpyTheme.colors.peachAccent
                                )
                            }
                        }

                        // 3. Kualitas Tidur (QualityEmojiSelector)
                        QualityEmojiSelector(
                            selectedQuality = quality,
                            onQualitySelected = {
                                quality = it
                                generalError = ""
                            }
                        )

                        // 4. Alasan Begadang (ReasonChips)
                        ReasonChips(
                            selectedReasons = reasonsList,
                            onReasonsChanged = { reasonsList = it }
                        )

                        // 5. Penggunaan Gawai (PhoneToggle)
                        PhoneToggle(
                            phoneUsage = phoneUsage,
                            onPhoneUsageChanged = { phoneUsage = it }
                        )

                        // 6. Catatan (OutlinedTextField)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedTextField(
                                value = note,
                                onValueChange = {
                                    if (it.length <= 200) {
                                        note = it
                                        noteError = ""
                                        generalError = ""
                                    } else {
                                        noteError = "Catatan maksimal 200 karakter."
                                    }
                                },
                                label = { Text("Catatan Tambahan (opsional)") },
                                placeholder = { Text("Ceritakan kondisi tidurmu hari ini...") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2,
                                colors = textFieldColors,
                                supportingText = {
                                    Text(
                                        text = "${note.length}/200",
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.End,
                                        style = MimpyTheme.typography.labelMedium,
                                        color = if (note.length > 200) MimpyTheme.colors.peachAccent else MimpyTheme.colors.textSecondary
                                    )
                                }
                            )

                            if (noteError.isNotBlank()) {
                                Text(
                                    text = noteError,
                                    style = MimpyTheme.typography.labelMedium,
                                    color = MimpyTheme.colors.peachAccent
                                )
                            }
                        }

                        if (generalError.isNotBlank()) {
                            Text(
                                text = generalError,
                                style = MimpyTheme.typography.bodyMedium,
                                color = MimpyTheme.colors.peachAccent
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Action Buttons: Simpan, Batal, Reset
                        ClayButton(
                            onClick = {
                                val valErr = validateSleepRecord(
                                    date = date,
                                    sleepStart = sleepStart,
                                    wakeUp = wakeUp,
                                    quality = quality,
                                    note = note,
                                    reasons = reasonsList
                                )

                                if (valErr != null) {
                                    generalError = valErr
                                    if (valErr.contains("Tanggal")) dateError = valErr
                                    if (valErr.contains("Durasi") || valErr.contains("Waktu")) timeError = valErr
                                    if (valErr.contains("Catatan")) noteError = valErr

                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Gagal menyimpan: $valErr")
                                    }
                                } else {
                                    val duration = calculatedDuration ?: 480
                                    val reasonsStr = reasonsList.joinToString(",")
                                    val currentRecordId = recordId ?: 0L
                                    val isEditing = currentRecordId > 0L

                                    val recordToSave = SleepRecordEntity(
                                        id = currentRecordId,
                                        profileId = activeProfile?.id ?: 1L,
                                        date = date.trim(),
                                        sleepStart = sleepStart,
                                        wakeUp = wakeUp,
                                        durationMinutes = duration,
                                        quality = quality,
                                        phoneUsage = phoneUsage,
                                        reasons = reasonsStr,
                                        note = note.trim(),
                                        status = "DONE",
                                        startedAt = initialRecord?.startedAt ?: System.currentTimeMillis()
                                    )

                                    coroutineScope.launch {
                                        val result = viewModel.saveSleepRecord(recordToSave)
                                        result.fold(
                                            onSuccess = {
                                                val msg = if (isEditing) "Catatan tidur berhasil diperbarui" else "Catatan tidur berhasil disimpan"
                                                snackbarHostState.showSnackbar(msg)
                                                onSaveComplete()
                                            },
                                            onFailure = { err ->
                                                val errMsg = err.message ?: "Gagal menyimpan catatan."
                                                generalError = errMsg
                                                dateError = errMsg
                                                snackbarHostState.showSnackbar(errMsg)
                                            }
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.primary,
                            contentColor = MimpyTheme.colors.background
                        ) {
                            Text(
                                text = if (isEditMode) "Simpan Perubahan" else "Simpan Catatan",
                                style = MimpyTheme.typography.titleMedium
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ClayButton(
                                onClick = onBack,
                                modifier = Modifier.weight(1f),
                                containerColor = MimpyTheme.colors.primaryContainer,
                                contentColor = MimpyTheme.colors.textPrimary
                            ) {
                                Text(
                                    text = "Batal",
                                    style = MimpyTheme.typography.titleMedium
                                )
                            }

                            ClayButton(
                                onClick = {
                                    if (isEditMode && initialRecord != null) {
                                        val rec = initialRecord!!
                                        date = rec.date
                                        sleepStart = rec.sleepStart
                                        wakeUp = rec.wakeUp ?: "06:30"
                                        quality = rec.quality.ifBlank { "Baik" }
                                        phoneUsage = rec.phoneUsage
                                        reasonsList = if (rec.reasons.isNotBlank()) {
                                            rec.reasons.split(",").map { it.trim() }.filter { it.isNotBlank() }
                                        } else emptyList()
                                        note = rec.note
                                    } else {
                                        date = todayDateString()
                                        sleepStart = activeProfile?.targetBedtime ?: "22:30"
                                        wakeUp = activeProfile?.targetWake ?: "06:30"
                                        quality = "Baik"
                                        phoneUsage = false
                                        reasonsList = emptyList()
                                        note = ""
                                    }
                                    dateError = ""
                                    timeError = ""
                                    noteError = ""
                                    generalError = ""
                                },
                                modifier = Modifier.weight(1f),
                                containerColor = MimpyTheme.colors.primaryContainer,
                                contentColor = MimpyTheme.colors.textPrimary
                            ) {
                                Text(
                                    text = "Reset",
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

@Preview(name = "FormScreen Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun FormScreenLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        // FormScreen Preview
    }
}

@Preview(name = "FormScreen Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun FormScreenNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        // FormScreen Preview
    }
}
