package com.example.sleeptrack

import com.example.sleeptrack.data.DemoData
import com.example.sleeptrack.data.SleepRecordEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepUtilsTest {

    // --- 1. Durasi & Validasi ---

    @Test
    fun sleepDurationAcrossMidnight() {
        assertEquals(480, calculateSleepDuration("22:00", "06:00"))
    }

    @Test
    fun sleepDurationSameDay() {
        assertEquals(120, calculateSleepDuration("21:00", "23:00"))
    }

    @Test
    fun sleepDurationWithMinutes() {
        assertEquals(450, calculateSleepDuration("23:30", "07:00"))
    }

    @Test
    fun sameSleepAndWakeTimeIsInvalid() {
        assertNull(calculateSleepDuration("22:00", "22:00"))
    }

    @Test
    fun invalidTimeIsRejected() {
        assertNull(calculateSleepDuration("25:00", "06:00"))
    }

    @Test
    fun blankDateIsRejected() {
        assertEquals(
            "Tanggal harus diisi.",
            validateSleepRecord("", "22:00", "06:00", "Baik", todayDate = "2026-12-10")
        )
    }

    @Test
    fun invalidCalendarDateIsRejected() {
        assertEquals(
            "Format tanggal tidak valid (gunakan YYYY-MM-DD).",
            validateSleepRecord("2026-02-30", "22:00", "06:00", "Baik", todayDate = "2026-12-10")
        )
    }

    @Test
    fun futureDateIsRejected() {
        assertEquals(
            "Tanggal tidak boleh di masa depan.",
            validateSleepRecord("2026-12-15", "22:00", "06:00", "Baik", todayDate = "2026-12-10")
        )
    }

    @Test
    fun duplicateDateIsRejected() {
        assertEquals(
            "Catatan untuk tanggal ini sudah ada.",
            validateSleepRecord("2026-10-27", "22:00", "06:00", "Baik", isDuplicateDate = true, todayDate = "2026-12-10")
        )
    }

    @Test
    fun durationBoundary1HourAnd16HoursAccepted() {
        assertNull(validateSleepRecord("2026-10-27", "23:00", "00:00", "Cukup", todayDate = "2026-12-10"))
        assertNull(validateSleepRecord("2026-10-27", "20:00", "12:00", "Baik", todayDate = "2026-12-10"))
    }

    @Test
    fun durationOutside1To16HoursIsRejected() {
        assertEquals(
            "Durasi tidur harus antara 1 sampai 16 jam.",
            validateSleepRecord("2026-10-27", "23:30", "00:00", "Buruk", todayDate = "2026-12-10")
        )
        assertEquals(
            "Durasi tidur harus antara 1 sampai 16 jam.",
            validateSleepRecord("2026-10-27", "19:00", "12:00", "Buruk", todayDate = "2026-12-10")
        )
    }

    @Test
    fun noteOver200CharsIsRejected() {
        val longNote = "a".repeat(201)
        assertEquals(
            "Catatan maksimal 200 karakter.",
            validateSleepRecord("2026-10-27", "22:00", "06:00", "Baik", note = longNote, todayDate = "2026-12-10")
        )
    }

    @Test
    fun nicknameValidationChecksLength() {
        assertEquals("Nama panggilan harus diisi.", validateNickname(" "))
        assertEquals("Nama panggilan harus 2 sampai 20 karakter.", validateNickname("A"))
        assertEquals("Nama panggilan harus 2 sampai 20 karakter.", validateNickname("A".repeat(21)))
        assertNull(validateNickname("Titis"))
    }

    @Test
    fun invalidQualityIsRejected() {
        assertEquals(
            "Pilih kualitas tidur yang tersedia.",
            validateSleepRecord("2026-10-27", "22:00", "06:00", "Bagus", todayDate = "2026-12-10")
        )
    }

    @Test
    fun validRecordPassesValidation() {
        assertNull(
            validateSleepRecord(
                date = "2026-10-27",
                sleepStart = "22:00",
                wakeUp = "06:00",
                quality = "Baik",
                note = "Tidur nyenyak",
                reasons = listOf("tenang"),
                todayDate = "2026-12-10"
            )
        )
    }

    // --- 2. Ringkasan UTS ---

    @Test
    fun emptySummaryHasZeroValues() {
        val summary = calculateSleepSummary(emptyList())
        assertEquals(0, summary.totalRecords)
        assertEquals(0, summary.averageDurationMinutes)
        assertEquals(0, summary.goodQualityCount)
        assertEquals(0, summary.fairQualityCount)
        assertEquals(0, summary.poorQualityCount)
    }

    @Test
    fun summaryCountsRecordsAndQuality() {
        val records = listOf(
            SleepRecord(date = "2026-10-27", sleepStart = "22:00", wakeUp = "06:00", quality = "Baik", phoneUsage = false, note = ""),
            SleepRecord(date = "2026-10-28", sleepStart = "23:00", wakeUp = "06:00", quality = "Baik", phoneUsage = true, note = ""),
            SleepRecord(date = "2026-10-29", sleepStart = "00:00", wakeUp = "06:00", quality = "Cukup", phoneUsage = true, note = "")
        )
        val summary = calculateSleepSummary(records)
        assertEquals(3, summary.totalRecords)
        assertEquals(420, summary.averageDurationMinutes)
        assertEquals(2, summary.goodQualityCount)
        assertEquals(1, summary.fairQualityCount)
        assertEquals(0, summary.poorQualityCount)
    }

    // --- 3. Ritual, Stale OPEN, Konversi 18:00, & PIN ---

    @Test
    fun ritualStartAndFinishSleepFlow() {
        val startMillis = 1733840000000L
        val openSession = RitualLogic.startSleep(
            profileId = 1L,
            nowMillis = startMillis,
            date = "2026-12-10",
            sleepStart = "23:15",
            phoneUsage = true,
            reasons = listOf("tugas", "gawai")
        )
        assertEquals("OPEN", openSession.status)
        assertNull(openSession.wakeUp)

        val result = RitualLogic.finishSleep(
            openRecord = openSession,
            wakeUp = "06:15",
            quality = "Baik",
            note = "Bangun tepat waktu"
        )
        assertTrue(result.isSuccess)
        val done = result.getOrThrow()
        assertEquals("DONE", done.status)
        assertEquals(420, done.durationMinutes)
    }

    @Test
    fun staleOpenDetectedAfter16Hours() {
        val startMillis = 1000L
        val openSession = RitualLogic.startSleep(
            profileId = 1L,
            nowMillis = startMillis,
            date = "2026-12-10",
            sleepStart = "23:00"
        )
        val fifteenHoursLater = startMillis + (15L * 3600L * 1000L)
        val seventeenHoursLater = startMillis + (17L * 3600L * 1000L)

        assertFalse(RitualLogic.isStaleOpen(openSession, fifteenHoursLater))
        assertTrue(RitualLogic.isStaleOpen(openSession, seventeenHoursLater))
    }

    @Test
    fun minutesSince1800ComparesMidnightProperly() {
        val m2330 = RitualLogic.minutesSince1800("23:30")!!
        val m0030 = RitualLogic.minutesSince1800("00:30")!!
        assertEquals(330, m2330)
        assertEquals(390, m0030)
        assertEquals(60, m0030 - m2330)
    }

    @Test
    fun pinHashingAndVerification() {
        assertTrue(PinSecurity.isValidPinFormat("1234"))
        assertFalse(PinSecurity.isValidPinFormat("12a4"))
        val salt = PinSecurity.generateSalt()
        val hash = PinSecurity.hashPin("2580", salt)
        assertNotEquals("2580", hash)
        assertTrue(PinSecurity.verifyPin("2580", salt, hash))
        assertFalse(PinSecurity.verifyPin("0000", salt, hash))
    }

    // --- 4. Gaya Tidur, Kuis Awal, & Ambang 14 Catatan ---

    @Test
    fun sleepStyleInsufficientDataUnder3Records() {
        val twoRecords = DemoData.generateRecords(1L).take(2)
        assertEquals("Belum cukup data", SleepInsightsEngine.sleepStyle(twoRecords).first)
    }

    @Test
    fun sleepStyleClassifiesAllCategories() {
        // Si Teratur
        val teratur = listOf(
            SleepRecordEntity(date = "2026-12-01", sleepStart = "22:30", wakeUp = "06:00", durationMinutes = 450, quality = "Baik"),
            SleepRecordEntity(date = "2026-12-02", sleepStart = "22:40", wakeUp = "06:00", durationMinutes = 440, quality = "Baik"),
            SleepRecordEntity(date = "2026-12-03", sleepStart = "22:25", wakeUp = "06:00", durationMinutes = 455, quality = "Baik")
        )
        assertEquals("Si Teratur", SleepInsightsEngine.sleepStyle(teratur).first)

        // Nokturnal Sosial (Sabtu 2026-12-05 lebih larut > 90 menit dari Rabu/Kamis)
        val nokturnal = listOf(
            SleepRecordEntity(date = "2026-12-02", sleepStart = "22:30", wakeUp = "06:00", durationMinutes = 450, quality = "Baik"),
            SleepRecordEntity(date = "2026-12-03", sleepStart = "22:30", wakeUp = "06:00", durationMinutes = 450, quality = "Baik"),
            SleepRecordEntity(date = "2026-12-05", sleepStart = "01:30", wakeUp = "08:30", durationMinutes = 420, quality = "Cukup")
        )
        assertEquals("Nokturnal Sosial", SleepInsightsEngine.sleepStyle(nokturnal).first)

        // Pejuang Deadline
        val deadline = listOf(
            SleepRecordEntity(date = "2026-12-01", sleepStart = "00:30", wakeUp = "06:00", durationMinutes = 330, quality = "Buruk", reasons = "tugas"),
            SleepRecordEntity(date = "2026-12-02", sleepStart = "01:00", wakeUp = "06:00", durationMinutes = 300, quality = "Buruk", reasons = "tugas"),
            SleepRecordEntity(date = "2026-12-03", sleepStart = "23:30", wakeUp = "06:00", durationMinutes = 390, quality = "Cukup", reasons = "tenang")
        )
        assertEquals("Pejuang Deadline", SleepInsightsEngine.sleepStyle(deadline).first)

        // Pemburu Layar
        val layar = listOf(
            SleepRecordEntity(date = "2026-12-01", sleepStart = "23:30", wakeUp = "06:00", durationMinutes = 390, quality = "Cukup", phoneUsage = true, reasons = "gawai"),
            SleepRecordEntity(date = "2026-12-02", sleepStart = "00:30", wakeUp = "06:30", durationMinutes = 360, quality = "Cukup", phoneUsage = true, reasons = "pikiran"),
            SleepRecordEntity(date = "2026-12-03", sleepStart = "22:30", wakeUp = "06:00", durationMinutes = 450, quality = "Baik", phoneUsage = false, reasons = "tenang")
        )
        assertEquals("Pemburu Layar", SleepInsightsEngine.sleepStyle(layar).first)
    }

    @Test
    fun initialStyleFromQuizMapsAnswers() {
        assertEquals(
            "Pejuang Deadline",
            SleepInsightsEngine.initialStyleFromQuiz(listOf("Larut", "Banyak tugas", "Kopi", "Tidak tentu", "Lelah"))
        )
        assertEquals(
            "Pemburu Layar",
            SleepInsightsEngine.initialStyleFromQuiz(listOf("Larut", "Scroll gawai", "Kamar redup", "Santai", "Biasa"))
        )
    }

    @Test
    fun patternThresholdRequires14Records() {
        val thirteenRecords = DemoData.generateRecords(1L).take(13)
        val report13 = SleepInsightsEngine.analyze(thirteenRecords)
        assertFalse(report13.isPatternUnlocked)
        assertEquals(1, report13.remainingRecordsForPattern)

        val fourteenRecords = DemoData.generateRecords(1L)
        val report14 = SleepInsightsEngine.analyze(fourteenRecords)
        assertTrue(report14.isPatternUnlocked)
        assertEquals(0, report14.remainingRecordsForPattern)
        assertNotNull(report14.patternObservationText)
    }
}