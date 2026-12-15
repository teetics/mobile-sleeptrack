package com.example.sleeptrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.components.SoftGradientBackground
import com.example.sleeptrack.ui.theme.MimpyTheme

@Composable
fun OnboardingScreen(
    onNavigateToAuth: () -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    SoftGradientBackground(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            MimpyImage(
                pose = MimpyPose.HAPPY,
                size = 120.dp
            )

            Spacer(modifier = Modifier.height(24.dp))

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
                        text = "Onboarding Mimpy (SleepTrack HT-04)",
                        style = MimpyTheme.typography.displayLarge,
                        color = MimpyTheme.colors.primary
                    )

                    Text(
                        text = "Kenali kebiasaan tidurmu, bangun lebih segar. Teman tidur offline-first untuk mahasiswa.",
                        style = MimpyTheme.typography.bodyMedium,
                        color = MimpyTheme.colors.textSecondary
                    )

                    ClayButton(
                        onClick = onNavigateToAuth,
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MimpyTheme.colors.primary
                    ) {
                        Text(
                            text = "Lanjut ke Autentikasi / PIN",
                            style = MimpyTheme.typography.titleMedium,
                            color = MimpyTheme.colors.background
                        )
                    }

                    ClayButton(
                        onClick = onNavigateToHome,
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MimpyTheme.colors.primaryContainer
                    ) {
                        Text(
                            text = "Lewati ke Beranda",
                            style = MimpyTheme.typography.titleMedium,
                            color = MimpyTheme.colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}
