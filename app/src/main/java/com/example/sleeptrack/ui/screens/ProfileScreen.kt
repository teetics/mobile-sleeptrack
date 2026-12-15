package com.example.sleeptrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.components.ClayButton
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel

@Composable
fun ProfileScreen(
    viewModel: SleepViewModel,
    onNavigateToAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.profile.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Profil Pengguna",
                    style = MimpyTheme.typography.displayLarge,
                    color = MimpyTheme.colors.primary
                )
                Text(
                    text = "Pengaturan & Target Tidur",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            }

            MimpyImage(
                pose = MimpyPose.FRESH,
                size = 70.dp
            )
        }

        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MimpyTheme.colors.surface
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Identitas Pengguna",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.textPrimary
                )
                Text(
                    text = "Nama Panggilan: ${profile?.nickname ?: "Mahasiswa"}",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textPrimary
                )
                Text(
                    text = "Gaya Tidur Awal: ${profile?.initialStyle ?: "Si Teratur"}",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            }
        }

        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MimpyTheme.colors.surface
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Target Jam Tidur",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.textPrimary
                )
                Text(
                    text = "Target Tidur: ${profile?.targetBedtime ?: "22:00"}",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textPrimary
                )
                Text(
                    text = "Target Bangun: ${profile?.targetWake ?: "06:00"}",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textPrimary
                )
            }
        }

        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MimpyTheme.colors.surface
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Keamanan",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.textPrimary
                )
                Text(
                    text = "PIN 4 digit melindungi privasi profilmu di perangkat ini.",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
                ClayButton(
                    onClick = onNavigateToAuth,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.primaryContainer
                ) {
                    Text(
                        text = "Keluar / Kunci PIN (Auth)",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                }
            }
        }
    }
}
