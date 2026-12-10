package com.example.sleeptrack

import com.example.sleeptrack.data.DemoData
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
            validateSleepRecord("", "22:00", "06:00", "Baik")
        )
    }

    @Test
    fun invalidCalendarDateIsRejected() {
        assertEquals(
            "Format tanggal tidak valid (gunakan YYYY-MM-DD).",
            validateSleepRecord("2026-02-30", "22:00", "06:00", "Baik")
        )
    }

    @Test
    fun duplicateDateIsRejected() {
        assertEquals(
            "Catatan untuk tanggal ini sudah ada.",
            validateSleepRecord("2026-10-27", "22:00", "06:00", "Baik", isDuplicateDate = true)
        )
    }

    @Test
    fun durationOutsideRangeIsRejected() {
        assertEquals(
            "Durasi tidur harus antara 1 sampai 20 jam.",
            validateSleepRecord("2026-10-27", "23:30", "00:00", "Buruk")
        )
    }

    @Test
    fun noteOver200CharsIsRejected() {
        val longNote = "a".repeat(201)
        assertEquals(
            "Catatan maksimal 200 karakter.",
            validateSleepRecord("2026-10-27", "22:00", "06:00", "Baik", note = longNote)
        )
    }

    @Test
    fun invalidQualityIsRejected() {
        assertEquals(
            "Pilih kualitas tidur yang tersedia.",
            validateSleepRecord("2026-10-27", "22:00", "06:00", "Bagus")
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
                reasons = listOf("tenang")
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

    // --- 3. Ritual Selamat Malam / Pagi & Pamit Tidur ---

    @Test
    fun ritualGoodNightAndGoodMorningFlow() {
        val openSession = RitualLogic.startGoodNightRitual(
            profileId = 1L,
            date = "2026-12-10",
            sleepStart = "23:15",
            phoneUsage = true,
            reasons = listOf("tugas", "gawai")
        )
        assertEquals("OPEN", openSession.status)
        assertNull(openSession.wakeUp)
        assertNull(openSession.durationMinutes)

        val result = RitualLogic.completeGoodMorningRitual(
            openRecord = openSession,
            wakeUp = "06:15",
            quality = "Baik",
            note = "Bangun tepat waktu"
        )
        assertTrue(result.isSuccess)
        val doneRecord = result.getOrThrow()
        assertEquals("DONE", doneRecord.status)
        assertEquals("06:15", doneRecord.wakeUp)
        assertEquals(420, doneRecord.durationMinutes)
        assertEquals("Baik", doneRecord.quality)
    }

    @Test
    fun pamitStatusEvaluatesTargetDifference() {
        assertEquals("Pamit Tepat Waktu", RitualLogic.evaluatePamitStatus("22:30", "22:30"))
        assertEquals("Pamit Tepat Waktu", RitualLogic.evaluatePamitStatus("22:45", "22:30"))
        assertEquals("Pamit Sedikit Larut", RitualLogic.evaluatePamitStatus("23:15", "22:30"))
        assertEquals("Pamit Begadang", RitualLogic.evaluatePamitStatus("00:30", "22:30"))
    }

    // --- 4. PIN SHA-256 Security ---

    @Test
    fun pinHashingAndVerification() {
        assertTrue(PinSecurity.isValidPinFormat("1234"))
        assertFalse(PinSecurity.isValidPinFormat("12a4"))
        assertFalse(PinSecurity.isValidPinFormat("123"))

        val salt = PinSecurity.generateSalt()
        val hash = PinSecurity.hashPin("2580", salt)

        assertNotEquals("2580", hash)
        assertTrue(PinSecurity.verifyPin("2580", salt, hash))
        assertFalse(PinSecurity.verifyPin("0000", salt, hash))
    }

    // --- 5. Mesin Analitik & Gaya Tidur ---

    @Test
    fun insightsEngineAnalyzesDemoRecords() {
        val demoRecords = DemoData.generateRecords(profileId = 1L)
        assertEquals(14, demoRecords.size)

        val report = SleepInsightsEngine.analyze(demoRecords)
        assertEquals(14, report.completedCount)
        assertTrue(report.averageDurationMinutes in 380..420)
        assertNotNull(report.topReason)
        assertTrue(report.insightCards.size >= 3)
        assertTrue(report.sleepStyleTitle.isNotBlank())
    }
}