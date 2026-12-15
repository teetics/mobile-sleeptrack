package com.example.sleeptrack.ui.screens

import android.content.Intent
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.sleeptrack.ui.components.ClayCard
import com.example.sleeptrack.ui.components.MimpyImage
import com.example.sleeptrack.ui.components.MimpyPose
import com.example.sleeptrack.ui.components.SoftGradientBackground
import com.example.sleeptrack.ui.theme.MimpyTheme
import com.example.sleeptrack.ui.theme.SleepTrackTheme

val PAMIT_TIDUR_TEMPLATES = listOf(
    "Mau off HP dulu ya teman-teman, waktunya istirahat biar besok segar. Good night!",
    "Udah jam istirahat nih, mau pamit tidur duluan ya. Jangan pada begadang terus!",
    "Mimpy menyuruhku tidur. Off HP dulu guys, selamat malam semuanya!",
    "Waktunya recharge energi. Selamat tidur teman-teman, have a good rest!",
    "Layar HP dimatikan, saatnya merem. Good night dan sampai jumpa besok!",
    "Udah ngantuk berat, mau merem duluan ya. Jangan lupa istirahat juga!"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PamitTidurScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Pamit Tidur",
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
                    pose = MimpyPose.SLEEPY,
                    size = 100.dp
                )

                Text(
                    text = "Kirim Pesan Pamit Tidur",
                    style = MimpyTheme.typography.displayLarge,
                    color = MimpyTheme.colors.primary
                )

                Text(
                    text = "Pilih template pesan di bawah dan bagikan ke grup obrolan (WhatsApp/LINE/Telegram) agar kamu lebih mudah lepas dari gawai:",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )

                Spacer(modifier = Modifier.height(4.dp))

                PAMIT_TIDUR_TEMPLATES.forEachIndexed { index, template ->
                    ClayCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, template)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Bagikan Pamit Tidur")
                                context.startActivity(shareIntent)
                            },
                        containerColor = MimpyTheme.colors.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Template #${index + 1}",
                                    style = MimpyTheme.typography.titleMedium,
                                    color = MimpyTheme.colors.primary
                                )
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Bagikan",
                                    tint = MimpyTheme.colors.primary
                                )
                            }
                            Text(
                                text = "\"$template\"",
                                style = MimpyTheme.typography.bodyMedium,
                                color = MimpyTheme.colors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "PamitTidurScreen Light Mode", showBackground = true, backgroundColor = 0xFFFDFBF7)
@Composable
fun PamitTidurLightPreview() {
    SleepTrackTheme(darkTheme = false) {
        // Preview placeholder
    }
}

@Preview(name = "PamitTidurScreen Night Mode", showBackground = true, backgroundColor = 0xFF141625)
@Composable
fun PamitTidurNightPreview() {
    SleepTrackTheme(darkTheme = true) {
        // Preview placeholder
    }
}
