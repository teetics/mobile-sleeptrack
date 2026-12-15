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
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.viewmodel.SleepViewModel

@Composable
fun InsightsScreen(
    viewModel: SleepViewModel,
    modifier: Modifier = Modifier
) {
    val totalCount by viewModel.totalCount.collectAsState()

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
                    text = "Wawasan Tidur",
                    style = MimpyTheme.typography.displayLarge,
                    color = MimpyTheme.colors.primary
                )
                Text(
                    text = "Analisis gaya tidur & rekomendasi",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            }

            MimpyImage(
                pose = MimpyPose.LATE_NIGHT,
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
                    text = "Gaya Tidur Utama",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.textPrimary
                )
                Text(
                    text = "Berdasarkan $totalCount catatan terakhir, pola tidurmu menunjukkan arketipe 'Si Teratur'.",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )
            }
        }

        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MimpyTheme.colors.primaryContainer
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Tips & Evaluasi",
                    style = MimpyTheme.typography.headlineMedium,
                    color = MimpyTheme.colors.primary
                )
                Text(
                    text = "Kurangi penggunaan gawai sebelum tidur untuk meningkatkan kualitas tidur secara signifikan.",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textPrimary
                )
            }
        }
    }
}
