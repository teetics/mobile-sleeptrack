package com.example.sleeptrack

import com.example.sleeptrack.data.SleepRecordEntity
import kotlin.math.abs
import kotlin.math.roundToInt

data class SleepInsightReport(
    val completedCount: Int,
    val averageDurationMinutes: Int,
    val averageBedtime: String,
    val averageWakeTime: String,
    val bedtimeConsistencyMinutes: Int,
    val phoneUsagePercentage: Int,
    val goodQualityWithPhonePercent: Int,
    val goodQualityWithoutPhonePercent: Int,
    val topReason: String?,
    val reasonCounts: Map<String, Int>,
    val sleepStyleTitle: String,
    val sleepStyleDescription: String,
    val mascotPose: String,
    val insightCards: List<InsightCardData>
)

data class InsightCardData(
    val title: String,
    val description: String,
    val tag: String
)

object SleepInsightsEngine {

    fun analyze(
        records: List<SleepRecordEntity>,
        fallbackStyle: String = "Penjelajah Malam"
    ): SleepInsightReport {
        val doneRecords = records.filter { it.status == "DONE" }
        if (doneRecords.isEmpty()) {
            return SleepInsightReport(
                completedCount = 0,
                averageDurationMinutes = 0,
                averageBedtime = "-",
                averageWakeTime = "-",
                bedtimeConsistencyMinutes = 0,
                phoneUsagePercentage = 0,
                goodQualityWithPhonePercent = 0,
                goodQualityWithoutPhonePercent = 0,
                topReason = null,
                reasonCounts = emptyMap(),
                sleepStyleTitle = fallbackStyle,
                sleepStyleDescription = "Belum ada riwayat tidur selesai. Mulai catat tidurmu untuk membaca pola kebiasaanmu.",
                mascotPose = "mimpy_senang",
                insightCards = listOf(
                    InsightCardData(
                        title = "Mulai Ritual Tidur Pertamamu",
                        description = "Gunakan tombol Selamat Malam saat hendak tidur dan Selamat Pagi saat bangun untuk membentuk pola data.",
                        tag = "Awal"
                    )
                )
            )
        }

        val durations = doneRecords.mapNotNull {
            it.durationMinutes ?: calculateSleepDuration(it.sleepStart, it.wakeUp ?: "")
        }
        val avgDuration = if (durations.isNotEmpty()) durations.average().roundToInt() else 0

        val bedtimeRelList = doneRecords.mapNotNull { RitualLogic.minutesSince1800(it.sleepStart) }
        val avgBedtimeRel = if (bedtimeRelList.isNotEmpty()) bedtimeRelList.average().roundToInt() else 0
        val avgBedtime = formatFromMinutesSince1800(avgBedtimeRel)

        val consistency = if (bedtimeRelList.size >= 2) {
            bedtimeRelList.map { abs(it - avgBedtimeRel) }.average().roundToInt()
        } else {
            0
        }

        val wakeMinsList = doneRecords.mapNotNull { parseClockMinutes(it.wakeUp ?: "") }
        val avgWakeMins = if (wakeMinsList.isNotEmpty()) wakeMinsList.average().roundToInt() else 0
        val avgWakeTime = formatClockMinutes(avgWakeMins)

        val phoneRecords = doneRecords.filter { it.phoneUsage }
        val noPhoneRecords = doneRecords.filter { !it.phoneUsage }
        val phoneUsagePct = ((phoneRecords.size * 100.0) / doneRecords.size).roundToInt()

        val goodWithPhonePct = if (phoneRecords.isNotEmpty()) {
            ((phoneRecords.count { it.quality == "Baik" } * 100.0) / phoneRecords.size).roundToInt()
        } else {
            0
        }
        val goodWithoutPhonePct = if (noPhoneRecords.isNotEmpty()) {
            ((noPhoneRecords.count { it.quality == "Baik" } * 100.0) / noPhoneRecords.size).roundToInt()
        } else {
            0
        }

        val reasonCounts = mutableMapOf<String, Int>()
        doneRecords.forEach { rec ->
            RitualLogic.parseReasons(rec.reasons).forEach { reason ->
                reasonCounts[reason] = (reasonCounts[reason] ?: 0) + 1
            }
        }
        val topReasonEntry = reasonCounts.maxByOrNull { it.value }
        val topReason = topReasonEntry?.key

        val (styleTitle, styleDesc, pose) = classifySleepStyle(
            avgDurationMinutes = avgDuration,
            avgBedtimeRelMinutes = avgBedtimeRel,
            consistencyMinutes = consistency,
            phoneUsagePercent = phoneUsagePct,
            topReason = topReason
        )

        val cards = buildInsightCards(
            avgDuration = avgDuration,
            consistency = consistency,
            phoneUsagePct = phoneUsagePct,
            goodWithPhonePct = goodWithPhonePct,
            goodWithoutPhonePct = goodWithoutPhonePct,
            hasBothPhoneGroups = phoneRecords.isNotEmpty() && noPhoneRecords.isNotEmpty(),
            topReason = topReason,
            topReasonCount = topReasonEntry?.value ?: 0
        )

        return SleepInsightReport(
            completedCount = doneRecords.size,
            averageDurationMinutes = avgDuration,
            averageBedtime = avgBedtime,
            averageWakeTime = avgWakeTime,
            bedtimeConsistencyMinutes = consistency,
            phoneUsagePercentage = phoneUsagePct,
            goodQualityWithPhonePercent = goodWithPhonePct,
            goodQualityWithoutPhonePercent = goodWithoutPhonePct,
            topReason = topReason,
            reasonCounts = reasonCounts,
            sleepStyleTitle = styleTitle,
            sleepStyleDescription = styleDesc,
            mascotPose = pose,
            insightCards = cards
        )
    }

    private fun classifySleepStyle(
        avgDurationMinutes: Int,
        avgBedtimeRelMinutes: Int,
        consistencyMinutes: Int,
        phoneUsagePercent: Int,
        topReason: String?
    ): Triple<String, String, String> {
        // 360 menit sejak 18:00 = pukul 00:00 (tengah malam)
        return when {
            avgDurationMinutes >= 420 && consistencyMinutes <= 35 && avgBedtimeRelMinutes <= 330 -> Triple(
                "Penjaga Ritme Teratur",
                "Jam tidurmu stabil dengan durasi ideal 7 jam lebih. Tubuhmu memiliki ritme istirahat yang konsisten.",
                "mimpy_segar"
            )
            avgBedtimeRelMinutes > 360 && (topReason == "tugas" || avgDurationMinutes < 390) -> Triple(
                "Pejuang Deadline",
                "Kamu sering tidur lewat tengah malam karena tuntutan aktivitas atau tugas. Sisipkan jeda pemulihan di hari berikutnya.",
                "mimpy_begadang"
            )
            phoneUsagePercent >= 65 -> Triple(
                "Penjelajah Layar Malam",
                "Sebagian besar sesi tidurmu diawali interaksi gawai. Coba letakkan ponsel 20 menit lebih awal sebelum tidur.",
                "mimpy_mengantuk"
            )
            consistencyMinutes > 50 -> Triple(
                "Pengelana Waktu Tidur",
                "Jam mulai tidurmu berubah-ubah antar hari. Menyamakan jam bangun pagi dapat membantu menstabilkan ritme.",
                "mimpy_tidur"
            )
            else -> Triple(
                "Penyeimbang Harian",
                "Pola tidurmu cukup adaptif dengan kesibukan harian. Pertahankan kebiasaan jeda tenang sebelum memejamkan mata.",
                "mimpy_senang"
            )
        }
    }

    private fun buildInsightCards(
        avgDuration: Int,
        consistency: Int,
        phoneUsagePct: Int,
        goodWithPhonePct: Int,
        goodWithoutPhonePct: Int,
        hasBothPhoneGroups: Boolean,
        topReason: String?,
        topReasonCount: Int
    ): List<InsightCardData> {
        val list = mutableListOf<InsightCardData>()

        // 1. Evaluasi Durasi
        val durationCard = when {
            avgDuration >= 420 -> InsightCardData(
                title = "Durasi Istirahat Terpenuhi",
                description = "Rata-rata tidurmu ${formatDuration(avgDuration)}, berada dalam rentang istirahat harian yang baik untuk mahasiswa.",
                tag = "Durasi"
            )
            avgDuration >= 360 -> InsightCardData(
                title = "Durasi Mendekati Target",
                description = "Rata-rata tidurmu ${formatDuration(avgDuration)}. Menambah 30–45 menit dapat membuat pagi terasa lebih bugar.",
                tag = "Durasi"
            )
            else -> InsightCardData(
                title = "Porsi Tidur Masih Singkat",
                description = "Rata-rata tidurmu ${formatDuration(avgDuration)}. Pertimbangkan memajukan jam Pamit Tidur secara bertahap.",
                tag = "Durasi"
            )
        }
        list.add(durationCard)

        // 2. Korelasi Gawai vs Kualitas Tidur
        if (hasBothPhoneGroups) {
            list.add(
                InsightCardData(
                    title = "Pengaruh Gawai Sebelum Tidur",
                    description = "Kualitas tidur Baik tercatat $goodWithoutPhonePct% saat tanpa gawai, dibandingkan $goodWithPhonePct% saat memakai gawai.",
                    tag = "Gawai"
                )
            )
        } else {
            list.add(
                InsightCardData(
                    title = "Kebiasaan Gawai Malam Hari",
                    description = "$phoneUsagePct% sesi tidurmu diawali penggunaan gawai. Redupkan layar menjelang waktu Pamit Tidur.",
                    tag = "Gawai"
                )
            )
        }

        // 3. Faktor Pemicu Utama & Konsistensi
        if (topReason != null && topReasonCount > 0) {
            list.add(
                InsightCardData(
                    title = "Faktor Paling Sering: ${reasonLabel(topReason)}",
                    description = "Faktor '${reasonLabel(topReason)}' muncul pada $topReasonCount catatan tidurmu sebagai konteks utama malam hari.",
                    tag = "Faktor"
                )
            )
        } else {
            list.add(
                InsightCardData(
                    title = "Konsistensi Jadwal Tidur",
                    description = "Selisih variasi jam tidurmu rata-rata $consistency menit dari kebiasaan biasanya.",
                    tag = "Ritme"
                )
            )
        }

        return list
    }

    fun reasonLabel(code: String): String = when (code) {
        "tugas" -> "Tugas & Belajar"
        "gawai" -> "Bermain Gawai"
        "kafein" -> "Konsumsi Kafein"
        "pikiran" -> "Banyak Pikiran"
        "nongkrong" -> "Aktivitas Sosial"
        "tenang" -> "Suasana Tenang"
        else -> code.replaceFirstChar { it.uppercase() }
    }

    private fun parseClockMinutes(time: String): Int? {
        val parts = time.split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    private fun formatClockMinutes(totalMinutes: Int): String {
        val normalized = ((totalMinutes % 1440) + 1440) % 1440
        val h = normalized / 60
        val m = normalized % 60
        return "%02d:%02d".format(h, m)
    }

    private fun formatFromMinutesSince1800(relMinutes: Int): String {
        val clockMinutes = (18 * 60 + relMinutes) % 1440
        return formatClockMinutes(clockMinutes)
    }
}