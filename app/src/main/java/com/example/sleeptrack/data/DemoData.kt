package com.example.sleeptrack.data

object DemoData {

    fun generateRecords(profileId: Long): List<SleepRecordEntity> {
        val baseTimestamp = 1733000000000L
        return listOf(
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-11-26",
                sleepStart = "23:15",
                wakeUp = "06:15",
                durationMinutes = 420,
                quality = "Baik",
                phoneUsage = false,
                reasons = "tenang",
                note = "Data simulasi: tidur cukup setelah menyelesaikan ringkasan kuliah.",
                status = "DONE",
                startedAt = baseTimestamp + 1_000L
            ),
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-11-27",
                sleepStart = "00:30",
                wakeUp = "06:30",
                durationMinutes = 360,
                quality = "Cukup",
                phoneUsage = true,
                reasons = "tugas,gawai",
                note = "Data simulasi: begadang mengerjakan laporan praktikum.",
                status = "DONE",
                startedAt = baseTimestamp + 2_000L
            ),
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-11-28",
                sleepStart = "01:15",
                wakeUp = "07:45",
                durationMinutes = 390,
                quality = "Cukup",
                phoneUsage = true,
                reasons = "nongkrong,gawai",
                note = "Data simulasi: diskusi kelompok sampai larut malam.",
                status = "DONE",
                startedAt = baseTimestamp + 3_000L
            ),
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-11-29",
                sleepStart = "22:45",
                wakeUp = "06:15",
                durationMinutes = 450,
                quality = "Baik",
                phoneUsage = false,
                reasons = "tenang",
                note = "Data simulasi: istirahat akhir pekan lebih awal.",
                status = "DONE",
                startedAt = baseTimestamp + 4_000L
            ),
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-11-30",
                sleepStart = "23:30",
                wakeUp = "06:00",
                durationMinutes = 390,
                quality = "Cukup",
                phoneUsage = true,
                reasons = "gawai",
                note = "Data simulasi: meninjau catatan ujian sebelum tidur.",
                status = "DONE",
                startedAt = baseTimestamp + 5_000L
            ),
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-12-01",
                sleepStart = "01:40",
                wakeUp = "06:10",
                durationMinutes = 270,
                quality = "Buruk",
                phoneUsage = true,
                reasons = "tugas,kafein",
                note = "Data simulasi: kejar tenggat proyek perangkat lunak.",
                status = "DONE",
                startedAt = baseTimestamp + 6_000L
            ),
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-12-02",
                sleepStart = "22:30",
                wakeUp = "06:00",
                durationMinutes = 450,
                quality = "Baik",
                phoneUsage = false,
                reasons = "tenang",
                note = "Data simulasi: tidur sesuai target jadwal.",
                status = "DONE",
                startedAt = baseTimestamp + 7_000L
            ),
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-12-03",
                sleepStart = "23:45",
                wakeUp = "06:15",
                durationMinutes = 390,
                quality = "Cukup",
                phoneUsage = true,
                reasons = "pikiran,gawai",
                note = "Data simulasi: sulit memejamkan mata karena memikirkan presentasi.",
                status = "DONE",
                startedAt = baseTimestamp + 8_000L
            ),
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-12-04",
                sleepStart = "00:15",
                wakeUp = "06:45",
                durationMinutes = 390,
                quality = "Cukup",
                phoneUsage = true,
                reasons = "tugas",
                note = "Data simulasi: revisi dokumen perancangan basis data.",
                status = "DONE",
                startedAt = baseTimestamp + 9_000L
            ),
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-12-05",
                sleepStart = "01:00",
                wakeUp = "08:30",
                durationMinutes = 450,
                quality = "Baik",
                phoneUsage = true,
                reasons = "nongkrong,gawai",
                note = "Data simulasi: malam minggu santai bersama teman kos.",
                status = "DONE",
                startedAt = baseTimestamp + 10_000L
            ),
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-12-06",
                sleepStart = "22:50",
                wakeUp = "06:20",
                durationMinutes = 450,
                quality = "Baik",
                phoneUsage = false,
                reasons = "tenang",
                note = "Data simulasi: mematikan notifikasi gawai 30 menit sebelum tidur.",
                status = "DONE",
                startedAt = baseTimestamp + 11_000L
            ),
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-12-07",
                sleepStart = "00:45",
                wakeUp = "06:15",
                durationMinutes = 330,
                quality = "Buruk",
                phoneUsage = true,
                reasons = "tugas,gawai",
                note = "Data simulasi: menyusun slide presentasi kelompok.",
                status = "DONE",
                startedAt = baseTimestamp + 12_000L
            ),
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-12-08",
                sleepStart = "23:10",
                wakeUp = "06:10",
                durationMinutes = 420,
                quality = "Baik",
                phoneUsage = false,
                reasons = "tenang",
                note = "Data simulasi: bangun terasa segar tanpa alarm berulang.",
                status = "DONE",
                startedAt = baseTimestamp + 13_000L
            ),
            SleepRecordEntity(
                profileId = profileId,
                date = "2026-12-09",
                sleepStart = "23:40",
                wakeUp = "06:40",
                durationMinutes = 420,
                quality = "Baik",
                phoneUsage = true,
                reasons = "gawai",
                note = "Data simulasi: menutup hari dengan ritual Selamat Malam.",
                status = "DONE",
                startedAt = baseTimestamp + 14_000L
            )
        )
    }

    suspend fun seed(repository: SleepRepository, profileId: Long) {
        generateRecords(profileId).forEach { record ->
            if (!repository.isDateDuplicate(profileId, record.date)) {
                repository.insertRecord(record)
            }
        }
    }
}