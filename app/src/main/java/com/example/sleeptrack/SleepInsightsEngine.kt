package com.example.sleeptrack

import com.example.sleeptrack.data.SleepRecordEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

data class DashboardSummary(
    val totalRecords: Int,
    val averageDurationMinutes: Int,
    val mostFrequentQuality: String?,
    val phoneUsageCount: Int
)

data class SleepInsightReport(
    val dashboard: DashboardSummary,
    val averageBedtime: String,
    val averageWakeTime: String,
    val bedtimeDeviationMinutes: Int,
    val regularityBand: String,
    val sleepStyleTitle: String,
    val sleepStyleDescription: String,
    val mascotPose: String,
    val topReasons: List<Pair<String, Int>>,
    val isPatternUnlocked: Boolean,
    val remainingRecordsForPattern: Int,
    val patternObservationText: String?,
    val insightCards: List<InsightCardData>
)

data class InsightCardData(
    val title: String,
    val description: String,
    val tag: String
)

object SleepInsightsEngine {

    const val MIN_RECORDS_FOR_STYLE = 3
    const val MIN_RECORDS_FOR_PATTERN = 14

    /**
     * Ringkasan dashboard 4 metrik utama dari daftar catatan selesai.
     * Aturan seri kualitas: Baik > Cukup > Buruk.
     */
    fun computeDashboard(records: List<SleepRecordEntity>): DashboardSummary {
        val done = records.filter { it.status == "DONE" }
        if (done.isEmpty()) {
            return DashboardSummary(
                totalRecords = 0,
                averageDurationMinutes = 0,
                mostFrequentQuality = null,
                phoneUsageCount = 0
            )
        }

        val durations = done.mapNotNull {
            it.durationMinutes ?: calculateSleepDuration(it.sleepStart, it.wakeUp ?: "")
        }
        val avgDur = if (durations.isNotEmpty()) durations.average().roundToInt() else 0

        val qualityPriority = mapOf("Baik" to 1, "Cukup" to 2, "Buruk" to 3)
        val qualityCounts = done
            .filter { it.quality in VALID_QUALITIES }
            .groupingBy { it.quality }
            .eachCount()

        val mostFreqQuality = qualityCounts.keys.minWithOrNull { a, b ->
            val countCompare = (qualityCounts[b] ?: 0).compareTo(qualityCounts[a] ?: 0)
            if (countCompare != 0) countCompare
            else (qualityPriority[a] ?: 99).compareTo(qualityPriority[b] ?: 99)
        }

        val phoneCount = done.count { it.phoneUsage }

        return DashboardSummary(
            totalRecords = done.size,
            averageDurationMinutes = avgDur,
            mostFrequentQuality = mostFreqQuality,
            phoneUsageCount = phoneCount
        )
    }

    /**
     * Pita keteraturan jam tidur berbasis simpangan rata-rata menit sejak 18:00 (minimal 3 catatan).
     */
    fun computeRegularityBand(records: List<SleepRecordEntity>): Pair<Int, String> {
        val done = records.filter { it.status == "DONE" }
        val bedtimeRelList = done.mapNotNull { RitualLogic.minutesSince1800(it.sleepStart) }
        if (bedtimeRelList.size < MIN_RECORDS_FOR_STYLE) {
            return 0 to "Belum cukup data"
        }
        val avgRel = bedtimeRelList.average()
        val deviation = bedtimeRelList.map { abs(it - avgRel) }.average().roundToInt()
        val band = when {
            deviation <= 30 -> "Teratur"
            deviation <= 60 -> "Mulai bergeser"
            else -> "Berantakan"
        }
        return deviation to band
    }

    /**
     * Klasifikasi Gaya Tidur sesuai urutan prioritas wajib:
     * < 3 catatan -> Belum cukup data
     * 1. Si Teratur
     * 2. Nokturnal Sosial (akhir pekan minimal 90 menit lebih larut)
     * 3. Pejuang Deadline (alasan terbanyak tugas)
     * 4. Pemburu Layar (gawai pada minimal 60% catatan)
     * 5. Penjelajah Malam
     */
    fun sleepStyle(records: List<SleepRecordEntity>): Triple<String, String, String> {
        val done = records.filter { it.status == "DONE" }
        if (done.size < MIN_RECORDS_FOR_STYLE) {
            return Triple(
                "Belum cukup data",
                "Catat minimal 3 malam tidur selesai agar Mimpy bisa mengenali Gaya Tidurmu.",
                "mimpy_senang"
            )
        }

        val (deviation, _) = computeRegularityBand(done)
        val durations = done.mapNotNull {
            it.durationMinutes ?: calculateSleepDuration(it.sleepStart, it.wakeUp ?: "")
        }
        val avgDuration = if (durations.isNotEmpty()) durations.average().roundToInt() else 0

        // 1. Si Teratur: simpangan <= 30 menit dan durasi rata-rata >= 420 menit (7 jam)
        if (deviation <= 30 && avgDuration >= 420) {
            return Triple(
                "Si Teratur",
                "Jam tidurmu konsisten dengan selisih di bawah 30 menit dan durasi istirahatmu terjaga.",
                "mimpy_segar"
            )
        }

        // 2. Nokturnal Sosial: rata-rata jam tidur akhir pekan (Sabtu/Minggu) >= 90 menit lebih larut dari hari kerja
        val weekendBedtimes = done.filter { isWeekendDate(it.date) }
            .mapNotNull { RitualLogic.minutesSince1800(it.sleepStart) }
        val weekdayBedtimes = done.filter { !isWeekendDate(it.date) }
            .mapNotNull { RitualLogic.minutesSince1800(it.sleepStart) }
        if (weekendBedtimes.isNotEmpty() && weekdayBedtimes.isNotEmpty()) {
            val diffWeekend = weekendBedtimes.average() - weekdayBedtimes.average()
            if (diffWeekend >= 90.0) {
                return Triple(
                    "Nokturnal Sosial",
                    "Pada akhir pekan jam tidurmu bergeser 90 menit lebih larut dibandingkan hari kuliah biasa.",
                    "mimpy_begadang"
                )
            }
        }

        // 3. Pejuang Deadline: alasan terbanyak adalah "tugas"
        val reasons = topReasons(done)
        if (reasons.isNotEmpty() && reasons.first().first == "tugas") {
            return Triple(
                "Pejuang Deadline",
                "Tugas kuliah menjadi pemicu paling sering yang menggeser jam istirahat malammu.",
                "mimpy_begadang"
            )
        }

        // 4. Pemburu Layar: penggunaan gawai >= 60% catatan
        val phonePercent = (done.count { it.phoneUsage } * 100.0) / done.size
        if (phonePercent >= 60.0) {
            return Triple(
                "Pemburu Layar",
                "Lebih dari 60% sesi tidurmu diawali interaksi gawai sebelum memejamkan mata.",
                "mimpy_mengantuk"
            )
        }

        // 5. Penjelajah Malam (default terakhir)
        return Triple(
            "Penjelajah Malam",
            "Pola tidurmu dinamis mengikuti ritme aktivitas harianmu. Menjaga jam bangun tetap stabil dapat membantu tubuh beradaptasi.",
            "mimpy_tidur"
        )
    }

    /**
     * Daftar alasan terbanyak dari catatan selesai, diurutkan dari yang paling sering.
     */
    fun topReasons(records: List<SleepRecordEntity>): List<Pair<String, Int>> {
        val counts = mutableMapOf<String, Int>()
        records.filter { it.status == "DONE" }.forEach { rec ->
            RitualLogic.parseReasons(rec.reasons).forEach { code ->
                counts[code] = (counts[code] ?: 0) + 1
            }
        }
        return counts.entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }
    }

    /**
     * Menentukan Gaya Tidur Awal berdasarkan jawaban 5 chip kuis onboarding.
     */
    fun initialStyleFromQuiz(answers: List<String>): String {
        val normalized = answers.map { it.lowercase().trim() }
        return when {
            normalized.count { it.contains("teratur") || it.contains("awal") || it.contains("tepat") } >= 3 ->
                "Si Teratur"
            normalized.any { it.contains("akhir pekan") || it.contains("nongkrong") || it.contains("sosial") } ->
                "Nokturnal Sosial"
            normalized.any { it.contains("tugas") || it.contains("deadline") || it.contains("belajar") } ->
                "Pejuang Deadline"
            normalized.any { it.contains("gawai") || it.contains("hp") || it.contains("layar") || it.contains("scroll") } ->
                "Pemburu Layar"
            else -> "Penjelajah Malam"
        }
    }

    fun analyze(
        records: List<SleepRecordEntity>,
        fallbackStyle: String = "Penjelajah Malam"
    ): SleepInsightReport {
        val done = records.filter { it.status == "DONE" }
        val dashboard = computeDashboard(done)
        val (deviation, regularityBand) = computeRegularityBand(done)
        val (styleTitle, styleDesc, pose) = if (done.isEmpty()) {
            Triple(
                fallbackStyle,
                "Belum ada catatan tidur selesai. Mulai ritual tidurmu untuk melihat analisis kebiasaan.",
                "mimpy_senang"
            )
        } else {
            sleepStyle(done)
        }

        val bedtimeRelList = done.mapNotNull { RitualLogic.minutesSince1800(it.sleepStart) }
        val avgBedtime = if (bedtimeRelList.isNotEmpty()) {
            formatFromMinutesSince1800(bedtimeRelList.average().roundToInt())
        } else {
            "-"
        }

        val wakeMinsList = done.mapNotNull { parseClockMinutes(it.wakeUp ?: "") }
        val avgWakeTime = if (wakeMinsList.isNotEmpty()) {
            formatClockMinutes(wakeMinsList.average().roundToInt())
        } else {
            "-"
        }

        val reasons = topReasons(done)
        val remaining = (MIN_RECORDS_FOR_PATTERN - done.size).coerceAtLeast(0)
        val unlocked = done.size >= MIN_RECORDS_FOR_PATTERN

        val patternObservation = if (unlocked) {
            val phoneRecords = done.filter { it.phoneUsage }
            val noPhoneRecords = done.filter { !it.phoneUsage }
            val goodWithPhone = if (phoneRecords.isNotEmpty()) {
                ((phoneRecords.count { it.quality == "Baik" } * 100.0) / phoneRecords.size).roundToInt()
            } else {
                0
            }
            val goodWithoutPhone = if (noPhoneRecords.isNotEmpty()) {
                ((noPhoneRecords.count { it.quality == "Baik" } * 100.0) / noPhoneRecords.size).roundToInt()
            } else {
                0
            }
            "Berdasarkan ${done.size} catatan tidurmu, kualitas tidur Baik tercatat sebesar $goodWithoutPhone% saat tanpa gawai dan $goodWithPhone% saat menggunakan gawai sebelum tidur. Pengamatan ini bersifat edukatif dan bukan diagnosis medis."
        } else {
            null
        }

        val cards = mutableListOf<InsightCardData>()
        if (done.isNotEmpty()) {
            cards.add(
                InsightCardData(
                    title = "Pita Keteraturan: $regularityBand",
                    description = "Rata-rata jam tidurmu pukul $avgBedtime dengan variasi simpangan $deviation menit.",
                    tag = "Ritme"
                )
            )
            if (reasons.isNotEmpty()) {
                val (topCode, topCount) = reasons.first()
                cards.add(
                    InsightCardData(
                        title = "Alasan Terbanyak: ${reasonLabel(topCode)}",
                        description = "Tercatat pada $topCount dari ${done.size} malam tidur sebagai faktor sebelum tidur.",
                        tag = "Faktor"
                    )
                )
            }
            cards.add(
                InsightCardData(
                    title = if (unlocked) "Pola Tidurmu Terbuka" else "Butuh $remaining catatan lagi",
                    description = patternObservation
                        ?: "Lengkapi $MIN_RECORDS_FOR_PATTERN catatan tidur selesai untuk membuka ringkasan Pola Tidurmu (saat ini ${done.size}/14).",
                    tag = "Pola"
                )
            )
        }

        return SleepInsightReport(
            dashboard = dashboard,
            averageBedtime = avgBedtime,
            averageWakeTime = avgWakeTime,
            bedtimeDeviationMinutes = deviation,
            regularityBand = regularityBand,
            sleepStyleTitle = styleTitle,
            sleepStyleDescription = styleDesc,
            mascotPose = pose,
            topReasons = reasons,
            isPatternUnlocked = unlocked,
            remainingRecordsForPattern = remaining,
            patternObservationText = patternObservation,
            insightCards = cards
        )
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

    private fun isWeekendDate(date: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = sdf.parse(date) ?: return false
            val cal = Calendar.getInstance().apply { time = parsed }
            val day = cal.get(Calendar.DAY_OF_WEEK)
            day == Calendar.SATURDAY || day == Calendar.SUNDAY
        } catch (_: Exception) {
            false
        }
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