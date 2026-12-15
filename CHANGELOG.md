# Changelog — Mimpy (SleepTrack HT-04)

Seluruh catatan perubahan penting proyek **Mimpy (SleepTrack HT-04)** dicatat dalam berkas ini berdasarkan versi rilis dari tahap UTS hingga Ujian Akhir Semester (UAS).

---

## [v1.0-uts] — Versi Proyek Prototipe UTS
### Added
- **Prototipe Satu Halaman (*Single-Screen*):** Tampilan utama berbasis `LazyColumn` yang menumpuk ringkasan, formulir, dan riwayat dalam satu layar.
- **Penyimpanan Memori Sementara (*In-Memory*):** Pengelolaan daftar catatan tidur menggunakan `mutableStateListOf` selama aplikasi berjalan.
- **Logika Perhitungan Dasar:** Fungsi utilitas `calculateSleepDuration()` beserta *unit test* dasar (`SleepUtilsTest.kt`).
- **Komponen M3 Awal:** Formulir input teks manual untuk tanggal (`yyyy-MM-dd`) dan waktu (`HH:mm`).

---

## [v2.0-uas] — Versi Rilis Lengkap UAS (Saat Ini)
### Added
- **Arsitektur Multi-Layar (Navigation Compose):**
    - Penerapan 13+ rute navigasi terstruktur (`Onboarding`, `Auth`, `Home`, `History`, `Form`, `Detail`, `GoodNight`, `GoodMorning`, `CatchUp`, `PamitTidur`, `Insights`, `Profile`, `About`).
    - Bottom Navigation Bar 4 tab utama yang secara cerdas disembunyikan pada layar otentikasi, form, detail, dan onboarding.
- **Persistensi Room Database (SQLite Lokal):**
    - Migrasi penuh ke Room Database dengan entitas `ProfileEntity` dan `SleepRecordEntity` (relasi *Foreign Key* `CASCADE` dan indeks unik `(profileId, date)`).
    - DAO lengkap untuk CRUD, pelacakan sesi `OPEN`, dan kueri agregasi reaktif berbasis `Flow`.
- **Keamanan & Multi-Profil:**
    - Manajemen multi-profil pengguna dengan pengamanan PIN 4 digit menggunakan *hashing* **SHA-256 + salt** (`PinSecurity.kt`).
    - Pengelolaan sesi persisten menggunakan `SessionManager` (`SharedPreferences`).
- **Antarmuka 100% Tanpa Mengetik (*No-Typing UI*):**
    - Penggantian input teks manual dengan komponen khusus: `DatePickerField`, `DateRangeField`, `TimeWheelPicker` (`TimePickerField`), `QualityEmojiSelector`, `ReasonChips`, `PhoneToggle`, dan `PinNumpad`.
- **Fitur Utama & Ritual Tidur:**
    - Ritual Selamat Malam (`OPEN` session tanpa duplikasi) dan Ritual Selamat Pagi (`DONE` dengan konfirmasi jam bangun dan deteksi sesi basi > 16 jam).
    - Fitur Isi Susulan untuk mencatat hari lampau yang terlewat.
    - Fitur Pamit Tidur & Berbagi Aman (`Intent.ACTION_SEND` dengan 6+ template chat dan Janji Tidur).
- **Mesin Analitik Wawasan (`SleepInsightsEngine`):**
    - Kalkulasi Pita Keteraturan, arketipe Gaya Tidur mingguan, alasan begadang terbanyak, serta analisis Pola Tidurmu (terbuka setelah terkumpul minimal 14 catatan selesai).
- **Pengujian Otomatis & Dokumentasi:**
    - 26 *unit test* hijau (`SleepUtilsTest` & `SleepRecordDaoTest`).
    - Dokumen pengujian `docs/test-cases.md` memuat 25 skenario uji lengkap (`TC-01` s.d. `TC-25`).
    - Rangkaian screenshot UI di `docs/screenshots/` serta dokumentasi pendukung (`UAS_CONCEPT.md`, `database-design.md`, `design-tokens.md`).

### Fixed
- Mengatasi konflik *built-in Kotlin* AGP 9.3.3 dengan plugin KSP (`2.2.10-2.0.2`) melalui pengaturan `android.disallowKotlinSourceSets=false` pada `gradle.properties`.
- Perbaikan anti-crash pada penanganan ID Detail tidak ditemukan, validasi *SQLiteConstraintException* pada tanggal ganda, serta pencegahan klik ganda (*mutex / isSubmitting*).
- Penanganan perubahan konfigurasi (rotasi layar) dengan `rememberSaveable` pada seluruh layar interaktif.
