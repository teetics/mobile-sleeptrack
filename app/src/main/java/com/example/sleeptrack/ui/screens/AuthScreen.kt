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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.ClayChip
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.components.PinNumpad
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: SleepViewModel,
    onAuthSuccess: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToOnboarding: () -> Unit = {},
    navController: NavHostController? = null
) {
    val rawProfiles by viewModel.allProfiles.collectAsState()
    val profiles = rawProfiles ?: emptyList()
    val activeId by viewModel.activeProfileId.collectAsState()

    var selectedProfileId by remember { mutableStateOf<Long?>(null) }
    var inputPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(profiles, activeId) {
        if (selectedProfileId == null && profiles.isNotEmpty()) {
            val matchingActive = profiles.find { it.id == activeId }
            selectedProfileId = matchingActive?.id ?: profiles.first().id
        }
    }

    val selectedProfile = profiles.find { it.id == selectedProfileId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Autentikasi PIN",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (navController != null && navController.previousBackStackEntry != null) {
                                navController.popBackStack()
                            } else {
                                onBack()
                            }
                        }
                    ) {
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
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val currentPose = selectedProfile?.let {
                AVATAR_POSES.getOrNull(it.avatarId)?.first
            } ?: MimpyPose.HAPPY

            MimpyImage(
                pose = currentPose,
                size = 100.dp
            )

            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MimpyTheme.colors.surface
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Pilih Profil Pengguna",
                        style = MimpyTheme.typography.headlineMedium,
                        color = MimpyTheme.colors.textPrimary
                    )

                    if (profiles.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            profiles.forEach { profileItem ->
                                val isSelected = profileItem.id == selectedProfileId
                                val avatarPose = AVATAR_POSES.getOrNull(profileItem.avatarId)?.first ?: MimpyPose.HAPPY

                                ClayChip(
                                    selected = isSelected,
                                    onClick = {
                                        selectedProfileId = profileItem.id
                                        inputPin = ""
                                        errorMessage = ""
                                    },
                                    modifier = Modifier.weight(1f),
                                    selectedContainerColor = MimpyTheme.colors.primaryContainer,
                                    selectedContentColor = MimpyTheme.colors.primary
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        MimpyImage(pose = avatarPose, size = 32.dp, floatingEnabled = false)
                                        Text(
                                            text = profileItem.nickname,
                                            style = MimpyTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (selectedProfile != null) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Masukkan PIN untuk '${selectedProfile.nickname}'",
                            style = MimpyTheme.typography.titleMedium,
                            color = MimpyTheme.colors.textPrimary
                        )

                        PinNumpad(
                            pin = inputPin,
                            onPinChanged = {
                                inputPin = it
                                errorMessage = ""
                            },
                            onPinComplete = { pinToTest ->
                                coroutineScope.launch {
                                    val result = viewModel.loginWithPin(selectedProfile.id, pinToTest)
                                    result.fold(
                                        onSuccess = { onAuthSuccess() },
                                        onFailure = {
                                            errorMessage = it.message ?: "PIN salah. Silakan coba lagi."
                                            inputPin = ""
                                        }
                                    )
                                }
                            },
                            title = ""
                        )

                        if (errorMessage.isNotBlank()) {
                            Text(
                                text = errorMessage,
                                style = MimpyTheme.typography.bodyMedium,
                                color = MimpyTheme.colors.peachAccent
                            )
                        }

                        ClayButton(
                            onClick = {
                                coroutineScope.launch {
                                    val result = viewModel.loginWithPin(selectedProfile.id, inputPin)
                                    result.fold(
                                        onSuccess = { onAuthSuccess() },
                                        onFailure = {
                                            errorMessage = it.message ?: "PIN salah. Silakan coba lagi."
                                            inputPin = ""
                                        }
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MimpyTheme.colors.primary
                        ) {
                            Text(
                                text = "Konfirmasi Masuk",
                                style = MimpyTheme.typography.titleMedium,
                                color = MimpyTheme.colors.background
                            )
                        }
                    }

                    ClayButton(
                        onClick = onNavigateToOnboarding,
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MimpyTheme.colors.primaryContainer
                    ) {
                        Text(
                            text = "+ Buat Profil Baru",
                            style = MimpyTheme.typography.titleMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}
