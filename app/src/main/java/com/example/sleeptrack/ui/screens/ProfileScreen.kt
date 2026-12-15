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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.ClayChip
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.components.PinNumpad
import com.example.sleeptrack.ui.components.SoftGradientBackground
import com.example.sleeptrack.ui.components.TimePickerField
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: SleepViewModel,
    onNavigateToAbout: () -> Unit,
    onNavigateToAuth: () -> Unit,
    onNavigateToOnboarding: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.profile.collectAsState()

    var nickname by remember { mutableStateOf("") }
    var selectedAvatarId by remember { mutableIntStateOf(0) }
    var targetBedtime by remember { mutableStateOf("22:30") }
    var targetWake by remember { mutableStateOf("06:30") }

    var showPinDialog by remember { mutableStateOf(false) }
    var pinStep by remember { mutableIntStateOf(1) } // 1: Old PIN, 2: New PIN
    var oldPinInput by remember { mutableStateOf("") }
    var newPinInput by remember { mutableStateOf("") }

    var showDeleteStep1 by remember { mutableStateOf(false) }
    var showDeleteStep2 by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(profile) {
        if (profile != null) {
            nickname = profile!!.nickname
            selectedAvatarId = profile!!.avatarId
            targetBedtime = profile!!.targetBedtime
            targetWake = profile!!.targetWake
        }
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

    val currentPose = AVATAR_POSES.getOrNull(selectedAvatarId)?.first ?: MimpyPose.HAPPY

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Profil Pengguna",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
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
                MimpyImage(
                    pose = currentPose,
                    size = 100.dp
                )

                // 1. Identity & Edit Profile Card
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Identitas & Avatar",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.textPrimary
                        )

                        OutlinedTextField(
                            value = nickname,
                            onValueChange = { nickname = it; errorMessage = "" },
                            label = { Text("Nama Panggilan") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = textFieldColors
                        )

                        Text(
                            text = "Pilih Avatar Mimpy",
                            style = MimpyTheme.typography.labelMedium,
                            color = MimpyTheme.colors.textSecondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AVATAR_POSES.forEachIndexed { id, (pose, label) ->
                                val isSelected = selectedAvatarId == id
                                ClayChip(
                                    selected = isSelected,
                                    onClick = { selectedAvatarId = id },
                                    modifier = Modifier.weight(1f),
                                    selectedContainerColor = MimpyTheme.colors.primaryContainer,
                                    selectedContentColor = MimpyTheme.colors.primary
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        MimpyImage(pose = pose, size = 32.dp, floatingEnabled = false)
                                        Text(text = label, style = MimpyTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }

                        ClayButton(
                            onClick = {
                                viewModel.updateProfileInfo(
                                    nickname = nickname,
                                    avatarId = selectedAvatarId,
                                    targetBedtime = targetBedtime,
                                    targetWake = targetWake,
                                    onSuccess = {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Profil berhasil diperbarui")
                                        }
                                    },
                                    onError = { err ->
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(err)
                                        }
                                    }
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.primary,
                            contentColor = MimpyTheme.colors.background
                        ) {
                            Text(text = "Simpan Perubahan Profil", style = MimpyTheme.typography.titleMedium)
                        }
                    }
                }

                // 2. Target Bedtime & Wake Time Card
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Target Waktu Tidur & Bangun",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.textPrimary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TimePickerField(
                                selectedTime = targetBedtime,
                                onTimeSelected = { targetBedtime = it },
                                label = "Target Tidur",
                                modifier = Modifier.weight(1f)
                            )
                            TimePickerField(
                                selectedTime = targetWake,
                                onTimeSelected = { targetWake = it },
                                label = "Target Bangun",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        ClayButton(
                            onClick = {
                                viewModel.updateProfileInfo(
                                    nickname = nickname,
                                    avatarId = selectedAvatarId,
                                    targetBedtime = targetBedtime,
                                    targetWake = targetWake,
                                    onSuccess = {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Target waktu berhasil diperbarui")
                                        }
                                    },
                                    onError = { err ->
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(err)
                                        }
                                    }
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.primaryContainer,
                            contentColor = MimpyTheme.colors.textPrimary
                        ) {
                            Text(text = "Simpan Target Waktu", style = MimpyTheme.typography.titleMedium)
                        }
                    }
                }

                // 3. Security & App Actions Card
                ClayCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.surface
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Keamanan & Pengaturan",
                            style = MimpyTheme.typography.headlineMedium,
                            color = MimpyTheme.colors.textPrimary
                        )

                        ClayButton(
                            onClick = {
                                pinStep = 1
                                oldPinInput = ""
                                newPinInput = ""
                                errorMessage = ""
                                showPinDialog = true
                            },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.primaryContainer,
                            contentColor = MimpyTheme.colors.textPrimary
                        ) {
                            Text(text = "Ganti PIN Keamanan", style = MimpyTheme.typography.titleMedium)
                        }

                        ClayButton(
                            onClick = {
                                viewModel.seedDemoData(
                                    onSuccess = {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Data demo 14 hari berhasil ditambahkan.")
                                        }
                                    },
                                    onError = { err ->
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(err)
                                        }
                                    }
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.primaryContainer,
                            contentColor = MimpyTheme.colors.textPrimary
                        ) {
                            Text(text = "Isi Data Demo (14 Malam)", style = MimpyTheme.typography.titleMedium)
                        }

                        ClayButton(
                            onClick = onNavigateToAbout,
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.surface,
                            contentColor = MimpyTheme.colors.textPrimary
                        ) {
                            Text(text = "Tentang Aplikasi", style = MimpyTheme.typography.titleMedium)
                        }

                        ClayButton(
                            onClick = {
                                viewModel.logout {
                                    onNavigateToAuth()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.surface,
                            contentColor = MimpyTheme.colors.textSecondary
                        ) {
                            Text(text = "Keluar (Ganti / Pilih Profil)", style = MimpyTheme.typography.titleMedium)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        ClayButton(
                            onClick = { showDeleteStep1 = true },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.peachAccent,
                            contentColor = MimpyTheme.colors.textPrimary
                        ) {
                            Text(text = "Hapus Semua Data", style = MimpyTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }

    // Change PIN Dialog (Two-step with PinNumpad)
    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = {
                Text(
                    text = if (pinStep == 1) "Verifikasi PIN Lama" else "Buat PIN Baru (4-Digit)",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.textPrimary
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (pinStep == 1) {
                        PinNumpad(
                            pin = oldPinInput,
                            onPinChanged = { oldPinInput = it; errorMessage = "" },
                            onPinComplete = { entered ->
                                viewModel.changeProfilePin(
                                    oldPin = entered,
                                    newPin = "0000",
                                    onSuccess = {},
                                    onError = { err ->
                                        if (err == "PIN lama tidak sesuai") {
                                            errorMessage = err
                                            oldPinInput = ""
                                        } else {
                                            pinStep = 2
                                            errorMessage = ""
                                        }
                                    }
                                )
                            },
                            title = ""
                        )
                    } else {
                        PinNumpad(
                            pin = newPinInput,
                            onPinChanged = { newPinInput = it; errorMessage = "" },
                            onPinComplete = { newPin ->
                                viewModel.changeProfilePin(
                                    oldPin = oldPinInput,
                                    newPin = newPin,
                                    onSuccess = {
                                        showPinDialog = false
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("PIN berhasil diubah")
                                        }
                                    },
                                    onError = { err ->
                                        errorMessage = err
                                        newPinInput = ""
                                    }
                                )
                            },
                            title = ""
                        )
                    }

                    if (errorMessage.isNotBlank()) {
                        Text(
                            text = errorMessage,
                            style = MimpyTheme.typography.bodyMedium,
                            color = MimpyTheme.colors.peachAccent
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text(text = "Batal", style = MimpyTheme.typography.titleMedium, color = MimpyTheme.colors.textSecondary)
                }
            },
            containerColor = MimpyTheme.colors.surface
        )
    }

    // Delete Step 1 Dialog
    if (showDeleteStep1) {
        AlertDialog(
            onDismissRequest = { showDeleteStep1 = false },
            title = {
                Text(
                    text = "Hapus Semua Data?",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Peringatan: Seluruh catatan tidur dan data profil pada perangkat ini akan dihapus permanen. Lanjutkan?",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteStep1 = false
                        showDeleteStep2 = true
                    }
                ) {
                    Text(text = "Lanjutkan", style = MimpyTheme.typography.titleMedium, color = MimpyTheme.colors.peachAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteStep1 = false }) {
                    Text(text = "Batal", style = MimpyTheme.typography.titleMedium, color = MimpyTheme.colors.textSecondary)
                }
            },
            containerColor = MimpyTheme.colors.surface
        )
    }

    // Delete Step 2 Dialog (Final Confirmation)
    if (showDeleteStep2) {
        AlertDialog(
            onDismissRequest = { showDeleteStep2 = false },
            title = {
                Text(
                    text = "Konfirmasi Akhir",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.peachAccent
                )
            },
            text = {
                Text(
                    text = "Tindakan ini TIDAK DAPAT DIBATALKAN. Seluruh data lokal akan hilang sepenuhnya dan Anda akan dikembalikan ke layar awal.",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textPrimary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteStep2 = false
                        viewModel.wipeAllData {
                            onNavigateToOnboarding()
                        }
                    }
                ) {
                    Text(text = "Ya, Hapus Semua", style = MimpyTheme.typography.titleMedium, color = MimpyTheme.colors.peachAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteStep2 = false }) {
                    Text(text = "Batal", style = MimpyTheme.typography.titleMedium, color = MimpyTheme.colors.textSecondary)
                }
            },
            containerColor = MimpyTheme.colors.surface
        )
    }
}

@Preview(name = "ProfileScreen Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun ProfileScreenLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        // Preview placeholder
    }
}

@Preview(name = "ProfileScreen Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun ProfileScreenNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        // Preview placeholder
    }
}
