package com.example.sleeptrack

import java.text.SimpleDateFormat
import java.util.Locale

val VALID_QUALITIES = listOf("Buruk", "Cukup", "Baik")
val VALID_REASONS = listOf("tugas", "gawai", "kafein", "pikiran", "nongkrong", "tenang")

fun calculateSleepDuration(
    sleepStart: String,
    wakeUp: String
): Int? {
    val startParts = sleepStart.split(":")
    val wakeParts = wakeUp.split(":")

    if (startParts.size != 2 || wakeParts.size != 2) {
        return null
    }

    val startHour = startParts[0].toIntOrNull() ?: return null
    val startMinute = startParts[1].toIntOrNull() ?: return null
    val wakeHour = wakeParts[0].toIntOrNull() ?: return null
    val wakeMinute = wakeParts[1].toIntOrNull() ?: return null

    if (
        startHour !in 0..23 ||
        wakeHour !in 0..23 ||
        startMinute !in 0..59 ||
        wakeMinute !in 0..59
    ) {
        return null
    }

    val startTotal = startHour * 60 + startMinute
    val wakeTotal = wakeHour * 60 + wakeMinute

    if (wakeTotal == startTotal) return null

    val duration = if (wakeTotal > startTotal) {
        wakeTotal - startTotal
    } else {
        wakeTotal + 24 * 60 - startTotal
    }

    return duration
}

fun isValidCalendarDate(date: String): Boolean {
    if (!Regex("""^\d{4}-\d{2}-\d{2}$""").matches(date)) return false
    return try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }
        sdf.parse(date) != null
    } catch (_: Exception) {
        false
    }
}

fun validateSleepRecord(
    date: String,
    sleepStart: String,
    wakeUp: String,
    quality: String,
    note: String = "",
    reasons: List<String> = emptyList(),
    isDuplicateDate: Boolean = false
): String? {
    val trimmedDate = date.trim()
    if (trimmedDate.isBlank()) return "Tanggal harus diisi."
    if (!isValidCalendarDate(trimmedDate)) {
        return "Format tanggal tidak valid (gunakan YYYY-MM-DD)."
    }
    if (isDuplicateDate) {
        return "Catatan untuk tanggal ini sudah ada."
    }

    val duration = calculateSleepDuration(sleepStart, wakeUp)
        ?: return "Waktu tidur atau bangun tidak valid."

    if (duration !in 60..1200) {
        return "Durasi tidur harus antara 1 sampai 20 jam."
    }

    if (quality !in VALID_QUALITIES) {
        return "Pilih kualitas tidur yang tersedia."
    }

    if (reasons.any { it !in VALID_REASONS }) {
        return "Pilihan faktor tidur tidak dikenali."
    }

    if (note.length > 200) {
        return "Catatan maksimal 200 karakter."
    }

    return null
}

fun formatDuration(minutes: Int?): String {
    if (minutes == null || minutes <= 0) return "-"
    val hours = minutes / 60
    val mins = minutes % 60
    return if (mins == 0) "$hours jam" else "$hours jam $mins menit"
}