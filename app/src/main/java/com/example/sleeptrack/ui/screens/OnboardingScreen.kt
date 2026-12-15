package com.example.sleeptrack.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.sleeptrack.ui.viewmodel.SleepViewModel
import kotlinx.coroutines.launch

data class QuizQuestion(
    val title: String,
    val options: List<String>
)

val QUIZ_QUESTIONS = listOf(
    QuizQuestion(
        title = "1. Kapan kamu biasanya tidur saat hari kuliah?",
        options = listOf("Tepat Waktu (22:00-23:00)", "Agak Larut (23:00-01:00)", "Sering Begadang (> 01:00)")
    ),
    QuizQuestion(
        title = "2. Bagaimana pola tidurmu saat akhir pekan?",
        options = listOf("Sama Seperti Hari Biasa", "Lebih Larut karena Nongkrong", "Balas Dendam Tidur Seharian")
    ),
    QuizQuestion(
        title = "3. Apa pemicu utama yang membuatmu tidur terlambat?",
        options = listOf("Tugas & Deadline Kuliah", "Asyik Main HP/Gawai", "Insomnia / Banyak Pikiran")
    ),
    QuizQuestion(
        title = "4. Apakah kamu sering menggunakan HP sebelum memejamkan mata?",
        options = listOf("Hampir Selalu Scroll HP", "Hanya Dengar Musik/Podcast", "Jarang / Langsung Tidur")
    ),
    QuizQuestion(
        title = "5. Bagaimana perasaanmu saat bangun pagi biasanya?",
        options = listOf("Segar & Bersemangat", "Masih Mengantuk & Lemas", "Pusing / Kurang Tidur")
    )
)

val AVATAR_POSES = listOf(
    MimpyPose.HAPPY to "Ceria",
    MimpyPose.FRESH to "Segar",
    MimpyPose.SLEEPY to "Mengantuk",
    MimpyPose.LATE_NIGHT to "Begadang",
    MimpyPose.SLEEPING to "Tidur"
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun OnboardingScreen(
    viewModel: SleepViewModel,
    onNavigateToAuth: () -> Unit,
    onNavigateToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableStateOf(1) }

    val quizAnswers = remember { mutableStateListOf("", "", "", "", "") }

    var nickname by remember { mutableStateOf("") }
    var selectedAvatarId by remember { mutableStateOf(0) }
    var targetBedtime by remember { mutableStateOf("22:30") }
    var targetWake by remember { mutableStateOf("06:00") }
    var pin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    SoftGradientBackground(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedContent(
                targetState = step,
                label = "onboardingStepAnimation"
            ) { currentStep ->
                when (currentStep) {
                    1 -> Slide1(
                        onNext = { step = 2 },
                        onSkipToAuth = onNavigateToAuth
                    )
                    2 -> Slide2(
                        onNext = { step = 3 },
                        onBack = { step = 1 }
                    )
                    3 -> Slide3Quiz(
                        answers = quizAnswers,
                        onAnswerSelected = { index, answer ->
                            quizAnswers[index] = answer
                        },
                        onNext = { step = 4 },
                        onBack = { step = 2 }
                    )
                    4 -> Step4ProfileSetup(
                        nickname = nickname,
                        onNicknameChange = {
                            nickname = it
                            errorMessage = ""
                        },
                        selectedAvatarId = selectedAvatarId,
                        onAvatarSelected = { selectedAvatarId = it },
                        targetBedtime = targetBedtime,
                        onBedtimeChange = { targetBedtime = it },
                        targetWake = targetWake,
                        onWakeChange = { targetWake = it },
                        pin = pin,
                        onPinChange = {
                            pin = it
                            errorMessage = ""
                        },
                        errorMessage = errorMessage,
                        viewModel = viewModel,
                        quizAnswers = quizAnswers,
                        onSuccess = onNavigateToHome,
                        onError = { errorMessage = it },
                        onBack = { step = 3 }
                    )
                }
            }
        }
    }
}

@Composable
private fun Slide1(
    onNext: () -> Unit,
    onSkipToAuth: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        MimpyImage(
            pose = MimpyPose.HAPPY,
            size = 120.dp
        )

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
                    text = "Selamat Datang di Mimpy!",
                    style = MimpyTheme.typography.displayLarge,
                    color = MimpyTheme.colors.primary
                )

                Text(
                    text = "Mimpy adalah teman tidur khusus mahasiswa. Membantu kamu memantau kebiasaan tidur secara mandiri, 100% offline & privat.",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )

                ClayButton(
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.primary
                ) {
                    Text(
                        text = "Lanjut (Slide 2/3)",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.background
                    )
                }

                ClayButton(
                    onClick = onSkipToAuth,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.primaryContainer
                ) {
                    Text(
                        text = "Sudah Ada Profil? Login PIN",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun Slide2(
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        MimpyImage(
            pose = MimpyPose.SLEEPY,
            size = 110.dp
        )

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
                    text = "Ritual 2 Ketukan & Pamit Tidur",
                    style = MimpyTheme.typography.displayLarge,
                    color = MimpyTheme.colors.primary
                )

                Text(
                    text = "1. 'Selamat Malam': Tekan saat hendak tidur untuk meredupkan layar.\n" +
                            "2. 'Pamit Tidur': Kirim pesan pamit ramah ke grup obrolan agar berhenti main HP.\n" +
                            "3. 'Selamat Pagi': Konfirmasi jam bangun & rasakan kesegaranmu!",
                    style = MimpyTheme.typography.bodyMedium,
                    color = MimpyTheme.colors.textSecondary
                )

                ClayButton(
                    onClick = onNext,
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.primary
                ) {
                    Text(
                        text = "Isi Kuis Gaya Tidur (Slide 3/3)",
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
                        text = "Kembali ke Slide 1",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun Slide3Quiz(
    answers: List<String>,
    onAnswerSelected: (Int, String) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        MimpyImage(
            pose = MimpyPose.LATE_NIGHT,
            size = 90.dp
        )

        Text(
            text = "Kuis Gaya Tidur Awal",
            style = MimpyTheme.typography.displayLarge,
            color = MimpyTheme.colors.primary
        )

        Text(
            text = "Pilih jawaban yang paling menggambarkan kebiasaanmu (tanpa mengetik):",
            style = MimpyTheme.typography.bodyMedium,
            color = MimpyTheme.colors.textSecondary
        )

        QUIZ_QUESTIONS.forEachIndexed { index, quiz ->
            ClayCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MimpyTheme.colors.surface
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = quiz.title,
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textPrimary
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        quiz.options.forEach { option ->
                            val isSelected = answers[index] == option

                            ClayChip(
                                selected = isSelected,
                                onClick = { onAnswerSelected(index, option) },
                                modifier = Modifier.fillMaxWidth(),
                                selectedContainerColor = MimpyTheme.colors.primaryContainer,
                                selectedContentColor = MimpyTheme.colors.primary,
                                unselectedContainerColor = MimpyTheme.colors.background,
                                unselectedContentColor = MimpyTheme.colors.textSecondary
                            ) {
                                Text(
                                    text = option,
                                    style = MimpyTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }

        ClayButton(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth(),
            containerColor = MimpyTheme.colors.primary
        ) {
            Text(
                text = "Lanjut Buat Profil",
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
                text = "Kembali ke Slide 2",
                style = MimpyTheme.typography.titleMedium,
                color = MimpyTheme.colors.textPrimary
            )
        }
    }
}

@Composable
private fun Step4ProfileSetup(
    nickname: String,
    onNicknameChange: (String) -> Unit,
    selectedAvatarId: Int,
    onAvatarSelected: (Int) -> Unit,
    targetBedtime: String,
    onBedtimeChange: (String) -> Unit,
    targetWake: String,
    onWakeChange: (String) -> Unit,
    pin: String,
    onPinChange: (String) -> Unit,
    errorMessage: String,
    viewModel: SleepViewModel,
    quizAnswers: List<String>,
    onSuccess: () -> Unit,
    onError: (String) -> Unit,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MimpyTheme.colors.primary,
        unfocusedBorderColor = MimpyTheme.colors.outline,
        focusedLabelColor = MimpyTheme.colors.primary,
        unfocusedLabelColor = MimpyTheme.colors.textSecondary,
        focusedTextColor = MimpyTheme.colors.textPrimary,
        unfocusedTextColor = MimpyTheme.colors.textPrimary,
        cursorColor = MimpyTheme.colors.primary
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Buat Profil Pengguna",
            style = MimpyTheme.typography.displayLarge,
            color = MimpyTheme.colors.primary
        )

        ClayCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = MimpyTheme.colors.surface
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "1. Nama Panggilan (2-20 karakter)",
                    style = MimpyTheme.typography.titleMedium,
                    color = MimpyTheme.colors.textPrimary
                )

                OutlinedTextField(
                    value = nickname,
                    onValueChange = onNicknameChange,
                    label = { Text("Nama Panggilan") },
                    placeholder = { Text("Contoh: Titis / Xander") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = textFieldColors
                )

                Text(
                    text = "2. Pilih Avatar Maskot Mimpy",
                    style = MimpyTheme.typography.titleMedium,
                    color = MimpyTheme.colors.textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AVATAR_POSES.forEachIndexed { id, (pose, label) ->
                        val isSelected = selectedAvatarId == id

                        ClayChip(
                            selected = isSelected,
                            onClick = { onAvatarSelected(id) },
                            modifier = Modifier.weight(1f),
                            selectedContainerColor = MimpyTheme.colors.primaryContainer,
                            selectedContentColor = MimpyTheme.colors.primary
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                MimpyImage(pose = pose, size = 36.dp, floatingEnabled = false)
                                Text(
                                    text = label,
                                    style = MimpyTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "3. Target Jam Tidur & Bangun",
                    style = MimpyTheme.typography.titleMedium,
                    color = MimpyTheme.colors.textPrimary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TimePickerField(
                        selectedTime = targetBedtime,
                        onTimeSelected = onBedtimeChange,
                        label = "Target Tidur",
                        modifier = Modifier.weight(1f)
                    )

                    TimePickerField(
                        selectedTime = targetWake,
                        onTimeSelected = onWakeChange,
                        label = "Target Bangun",
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = "4. Buat PIN Keamanan (4-Digit)",
                    style = MimpyTheme.typography.titleMedium,
                    color = MimpyTheme.colors.textPrimary
                )

                PinNumpad(
                    pin = pin,
                    onPinChanged = onPinChange,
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
                            val res = viewModel.createProfile(
                                nickname = nickname,
                                avatarId = selectedAvatarId,
                                pin = pin,
                                targetBedtime = targetBedtime,
                                targetWake = targetWake,
                                quizAnswers = quizAnswers
                            )
                            res.fold(
                                onSuccess = { onSuccess() },
                                onFailure = { onError(it.message ?: "Gagal membuat profil.") }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = MimpyTheme.colors.primary
                ) {
                    Text(
                        text = "Mulai Menggunakan Mimpy",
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
                        text = "Kembali ke Kuis",
                        style = MimpyTheme.typography.titleMedium,
                        color = MimpyTheme.colors.textPrimary
                    )
                }
            }
        }
    }
}
