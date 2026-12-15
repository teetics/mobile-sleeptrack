package com.example.sleeptrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: SleepViewModel,
    onAuthSuccess: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController? = null
) {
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
                            if (navController != null) {
                                if (navController.previousBackStackEntry != null) {
                                    navController.popBackStack()
                                }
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
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            MimpyImage(
                pose = MimpyPose.SLEEPY,
                size = 100.dp
            )

            Spacer(modifier = Modifier.height(16.dp))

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
                        text = "Masukkan PIN 4-Digit",
                        style = MimpyTheme.typography.headlineMedium,
                        color = MimpyTheme.colors.textPrimary
                    )

                    Text(
                        text = "Layar ini disembunyikan dari bottom navigation bar.",
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textSecondary
                    )

                    ClayButton(
                        onClick = onAuthSuccess,
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MimpyTheme.colors.primary
                    ) {
                        Text(
                            text = "Konfirmasi Masuk",
                            style = MimpyTheme.typography.titleMedium,
                            color = MimpyTheme.colors.background
                        )
                    }

                    ClayButton(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MimpyTheme.colors.primaryContainer
                    ) {
                        Text(
                            text = "Kembali",
                            style = MimpyTheme.typography.titleMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}
