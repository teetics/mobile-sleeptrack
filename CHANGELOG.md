# Changelog

Seluruh perubahan penting pada proyek **Mimpy (SleepTrack HT-04)** didokumentasikan pada berkas ini.

## [Unreleased]
### Planned (Tahap 1 — Data & Logika)
- Perancangan konsep UAS, wireframe 9 layar, dan diagram alur navigasi.
- Perancangan skema Room Database (`ProfileEntity` & `SleepRecordEntity`) beserta ERD dan kamus data.
- Penambahan aset maskot Mimpy (5 pose `.webp`) dan spesifikasi *design tokens*.
- Konfigurasi dependensi Room, KSP, ViewModel, dan Navigation Compose.
- Implementasi Entity, DAO, `AppDatabase`, `SleepRepository`, dan `DemoData`.
- Implementasi validasi data, logika ritual tidur (*Selamat Malam* & *Selamat Pagi*), *hashing* PIN SHA-256, serta analitik *Gaya Tidur*.
- Pengujian *unit test* dan *instrumented DAO test*.

### Planned (Tahap 2 — UI & Integrasi)
- Implementasi sistem desain Clay Mimpy dan komponen input tanpa mengetik.
- Integrasi alur navigasi 4 tab, Onboarding, Login PIN, Ritual Tidur, CRUD Riwayat, Wawasan, Pamit Tidur, dan Pengaturan Profil.

## [1.0-uts] - Prototipe UTS
### Added
- Pencatatan riwayat tidur satu layar (*single-screen*) menggunakan Jetpack Compose (`MainActivity.kt`, `SleepRecordForm.kt`, `SleepRecordHistory.kt`).
- Kalkulasi durasi tidur lintas tengah malam (`calculateSleepDuration()`) dan ringkasan statistik sederhana (`SleepSummary.kt`).
- Dokumentasi awal kebutuhan (`docs/requirements.md`), skenario pengujian (`docs/test-cases.md`), dan *unit test* utilitas (`SleepUtilsTest.kt`).