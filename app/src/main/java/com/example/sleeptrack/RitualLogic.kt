package com.example.sleeptrack

import com.example.sleeptrack.data.SleepRecordEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object RitualLogic {

    private const val SIXTEEN_HOURS_MILLIS = 16L * 60L * 60L * 1000L

    /**
     * Ketukan 1: Ritual "Selamat Malam" -> membuat sesi tidur aktif berstatus OPEN.
     */
    fun startSleep(
        profileId: Long,
        nowMillis: Long = System.currentTimeMillis(),
        date: String = todayDateString(nowMillis),
        sleepStart: String = formatTimeFromMillis(nowMillis),
        phoneUsage: Boolean = false,
        reasons: List<String> = emptyList()
    ): SleepRecordEntity {
        return SleepRecordEntity(
            profileId = profileId,
            date = date.trim(),
            sleepStart = sleepStart.trim(),
            wakeUp = null,
            durationMinutes = null,
            quality = "",
            phoneUsage = phoneUsage,
            reasons = reasons.filter { it in VALID_REASONS }.joinToString(","),
            note = "",
            status = "OPEN",
            startedAt = nowMillis
        )
    }

    /**
     * Ketukan 2: Ritual "Selamat Pagi" -> menutup sesi OPEN menjadi DONE dan menghitung durasi.
     */
    fun finishSleep(
        openRecord: SleepRecordEntity,
        wakeUp: String,
        quality: String,
        phoneUsage: Boolean = openRecord.phoneUsage,
        reasons: List<String> = parseReasons(openRecord.reasons),
        note: String = ""
    ): Result<SleepRecordEntity> {
        if (openRecord.status != "OPEN") {
            return Result.failure(IllegalStateException("Tidak ada sesi tidur aktif (OPEN)."))
        }
        val trimmedWake = wakeUp.trim()
        val duration = calculateSleepDuration(openRecord.sleepStart, trimmedWake)
            ?: return Result.failure(IllegalArgumentException("Jam bangun tidak valid."))

        if (duration !in 60..960) {
            return Result.failure(IllegalArgumentException("Durasi tidur harus antara 1 sampai 16 jam."))
        }
        if (quality !in VALID_QUALITIES) {
            return Result.failure(IllegalArgumentException("Pilih kualitas tidur yang tersedia."))
        }
        if (note.length > 200) {
            return Result.failure(IllegalArgumentException("Catatan maksimal 200 karakter."))
        }

        val completed = openRecord.copy(
            wakeUp = trimmedWake,
            durationMinutes = duration,
            quality = quality,
            phoneUsage = phoneUsage,
            reasons = reasons.filter { it in VALID_REASONS }.joinToString(","),
            note = note.trim(),
            status = "DONE"
        )
        return Result.success(completed)
    }

    /**
     * Mendeteksi catatan OPEN yang menggantung lebih dari 16 jam (lupa tekan Selamat Pagi).
     */
    fun isStaleOpen(
        record: SleepRecordEntity,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        if (record.status != "OPEN") return false
        return (nowMillis - record.startedAt) > SIXTEEN_HOURS_MILLIS
    }

    /**
     * Status Pamit Tidur: membandingkan jam tidur aktual terhadap target jam tidur profil.
     */
    fun evaluatePamitStatus(actualBedtime: String, targetBedtime: String): String {
        val actualRel = minutesSince1800(actualBedtime) ?: return "Jadwal Belum Terbaca"
        val targetRel = minutesSince1800(targetBedtime) ?: return "Jadwal Belum Terbaca"
        val diff = actualRel - targetRel

        return when {
            diff <= 15 -> "Pamit Tepat Waktu"
            diff <= 60 -> "Pamit Sedikit Larut"
            else -> "Pamit Begadang"
        }
    }

    fun minutesSince1800(time: String): Int? {
        val parts = time.split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        val total = h * 60 + m
        return if (total >= 18 * 60) total - 18 * 60 else total + 6 * 60
    }

    fun formatTimeFromMillis(nowMillis: Long): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.US)
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return sdf.format(cal.time)
    }

    fun parseReasons(raw: String): List<String> =
        raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
}