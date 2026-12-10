package com.example.sleeptrack

import com.example.sleeptrack.data.SleepRecordEntity

object RitualLogic {

    /**
     * Ketukan 1: Ritual "Selamat Malam" -> membuat sesi tidur aktif berstatus OPEN.
     */
    fun startGoodNightRitual(
        profileId: Long,
        date: String,
        sleepStart: String,
        phoneUsage: Boolean = false,
        reasons: List<String> = emptyList(),
        startedAt: Long = System.currentTimeMillis()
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
            startedAt = startedAt
        )
    }

    /**
     * Ketukan 2: Ritual "Selamat Pagi" -> menutup sesi OPEN menjadi DONE dan menghitung durasi otomatis.
     */
    fun completeGoodMorningRitual(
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

        if (duration !in 60..1200) {
            return Result.failure(IllegalArgumentException("Durasi tidur harus antara 1 sampai 20 jam."))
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

    fun parseReasons(raw: String): List<String> =
        raw.split(",").map { it.trim() }.filter { it.isNotBlank() }
}