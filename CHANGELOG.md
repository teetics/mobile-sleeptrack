# Changelog — Mimpy (SleepTrack HT-04)

Seluruh perubahan penting proyek **Mimpy (SleepTrack HT-04)** untuk memenuhi spesifikasi UAS dicatat dalam berkas ini.

## [Unreleased]

### Added
- **Dokumentasi & Rancangan (`docs/`):**
    - `docs/UTS_EVALUATION.md`: Evaluasi kesenjangan implementasi UTS terhadap kebutuhan UAS.
    - `docs/UAS_CONCEPT.md`: Konsep aplikasi Mimpy, batasan etika non-medis, ritual 2 ketukan, Pamit Tidur, dan Gaya Tidur.
    - `docs/wireframe-uas.png` & `docs/navigation-flow.png`: Wireframe 9 layar dan diagram alur rute Navigation Compose.
    - `docs/database-design.md` & `docs/erd.png`: Kamus data tabel `profiles` dan `sleep_records` serta diagram ERD.
    - `docs/design-tokens.md` & `docs/HANDOFF_TO_UI.md`: Token warna Soft Claymorphism (Light & Night Mode) dan kontrak serah-terima ke UI.
- **Aset Visual (`res/drawable-nodpi/`):**
    - 5 pose maskot orisinal Mimpy berlatar transparan (`mimpy_mengantuk.webp`, `mimpy_segar.webp`, `mimpy_begadang.webp`, `mimpy_senang.webp`, `mimpy_tidur.webp`) masing-masing di bawah 150 KB.
- **Lapisan Data Room (`com.example.sleeptrack.data`):**
    - `ProfileEntity` & `SleepRecordEntity` dengan relasi ForeignKey `CASCADE` dan Unique Index `(profileId, date)`.
    - `ProfileDao` & `SleepRecordDao` untuk CRUD lengkap, pelacakan sesi `OPEN`, filter multi-kriteria, dan statistik dashboard.
    - `AppDatabase`, `SleepRepository`, serta `DemoData` (seeder 14 malam).
- **Logika Bisnis & Keamanan (`com.example.sleeptrack`):**
    - `SleepUtils`: Validasi kalender `YYYY-MM-DD`, rentang durasi 1–20 jam, deteksi duplikat tanggal, dan batas catatan 200 karakter.
    - `RitualLogic`: Alur ritual 2 ketukan (*Selamat Malam* `OPEN` → *Selamat Pagi* `DONE`) dan evaluasi status *Pamit Tidur*.
    - `PinSecurity`: Pembuatan salt acak dan hashing PIN 4 digit menggunakan SHA-256.
    - `SleepInsightsEngine`: Mesin analitik berbasis aturan (korelasi gawai, faktor pemicu, dan klasifikasi 5 *Gaya Tidur*).
- **Pengujian Otomatis (`test/` & `androidTest/`):**
    - `SleepUtilsTest`: 18 pengujian unit untuk durasi, validasi, ritual, Pamit Tidur, PIN SHA-256, dan mesin analitik.
    - `SleepRecordDaoTest`: Pengujian instrumen in-memory database untuk CRUD, constraint duplikat tanggal, filter, dan statistik.

### Fixed
- Mengatasi konflik *built-in Kotlin* AGP 9.3.3 dengan plugin KSP (`2.2.10-2.0.2`) melalui pengaturan `android.disallowKotlinSourceSets=false` pada `gradle.properties`.