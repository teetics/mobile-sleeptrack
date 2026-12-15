# Kontribusi Anggota Kelompok — SleepTrack (Mimpy)

Proyek **Mimpy (SleepTrack HT-04)** dikembangkan secara kolaboratif oleh Kelompok 4 untuk memenuhi Ujian Akhir Semester (UAS) mata kuliah **Pemrograman Bergerak (SSI3140)** di Universitas Ma Chung.

Berikut adalah rincian kontribusi nyata masing-masing anggota berdasarkan pembagian tugas dan riwayat pengembangan:

---

### 1. Siti Nur Hadiah (322410015)
- **Lapisan Data & Room Database (Commit 1–6):** Merancang arsitektur persistensi lokal *offline-first* menggunakan Room Database, meliputi `ProfileEntity`, `SleepRecordEntity` (dengan relasi *Foreign Key* `CASCADE` dan indeks unik `(profileId, date)`), `ProfileDao`, `SleepRecordDao`, `AppDatabase`, dan `SleepRepository`.
- **Keamanan & Logika Bisnis Inti (Commit 7–10):** Mengimplementasikan pengamanan PIN 4 digit dengan *hashing* SHA-256 dan *salt* (`PinSecurity.kt`), aturan validasi kalender & durasi (`SleepUtils.kt`), serta logika dasar ritual 2 ketukan & evaluasi status (`RitualLogic.kt`).
- **Mesin Analitik & Desain Visual (Commit 11–14):** Membangun mesin analitik berbasis aturan (`SleepInsightsEngine.kt`) untuk menghitung pita keteraturan, korelasi gawai, dan klasifikasi 5 *Gaya Tidur*, serta merancang token warna Soft Claymorphism (Light & Night mode) bersama komponen UI reusable (`ClayCard`, `ClayButton`, `ClayChip`, `MimpyImage`, `SoftGradientBackground`).
- **Layar Onboarding & Autentikasi PIN (Commit 15–16):** Mengembangkan alur *onboarding* interaktif, kuis gaya tidur awal, manajemen sesi `SessionManager` (`SharedPreferences`), serta layar pemilihan profil dan login PIN (`AuthScreen.kt`).

---

### 2. Xander Covelin (322410017)
- **Formulir & Manajemen Catatan (Commit 17):** Mengimplementasikan layar Form Tambah dan Ubah Catatan Tidur (`FormScreen.kt`) dengan komponen input tanpa mengetik (*no-typing*), perhitungan durasi *real-time*, validasi tanggal ganda, dan penanganan *SQLiteConstraintException*.
- **Riwayat & Filter Multi-Kriteria (Commit 18):** Mengembangkan layar Riwayat Tidur (`HistoryScreen.kt`) lengkap dengan panel filter reaktif (rentang tanggal kalender, chip kualitas, chip gawai, pengurutan Terbaru/Terlama, Reset Filter), serta dua kondisi *empty state* berbeda dengan maskot Mimpy.
- **Detail, Ubah, & Hapus Catatan (Commit 19):** Membangun layar Detail Catatan (`DetailScreen.kt`) dengan penanganan ID tidak ditemukan (*anti-crash*), tampilan rincian lengkap, serta dialog konfirmasi hapus data 2 tahap.
- **Ritual Tidur & Isi Susulan (Commit 20):** Menyelesaikan logika dan antarmuka Ritual Selamat Malam (`GoodNightScreen.kt`), Ritual Selamat Pagi dengan deteksi catatan `OPEN` > 16 jam (`GoodMorningScreen.kt`), Isi Susulan (`CatchUpScreen.kt`), dan pencegahan duplikasi sesi (*mutex / isSubmitting*).
- **Beranda Reaktif & Wawasan Edukatif (Commit 21):** Menghubungkan Beranda (`HomeScreen.kt`) dengan 4 ringkasan reaktif berbasis *Flow*, sapaan personal, pose maskot Mimpy dinamis, serta menyempurnakan layar Wawasan (`InsightsScreen.kt`) dengan syarat minimal 14 catatan selesai.
- **Fitur Pamit Tidur & Berbagi Aman (Commit 22):** Menyempurnakan layar Pamit Tidur (`PamitTidurScreen.kt`) dengan 3 mode berbagi (6+ template chat, Janji Tidur, dan Kartu Gaya Tidur) serta helper berbagi aman `shareTextSafely(...)` tanpa izin khusus.
- **Manajemen Profil, Data Demo, & Halaman Tentang (Commit 23):** Mengembangkan layar Profil (`ProfileScreen.kt`) untuk edit nama/avatar, ganti PIN via `PinNumpad`, tombol isi data demo 14 malam (`DemoData.seed`), keluar akun, penghapusan data 2 tahap, serta halaman Tentang Aplikasi (`AboutScreen.kt`).
- **Audit Defect, Pengujian, & Dokumentasi Akhir (Commit 24–25):** Melakukan audit menyeluruh terhadap persistensi, rotasi layar (` rememberSaveable`), mode gelap (*Dark Mode*), pembersihan seluruh *warning* compiler, penyusunan dokumen pengujian `docs/test-cases.md` (25 skenario `PASS`), pengambilan screenshot aplikasi, serta finalisasi `README.md`, `CONTRIBUTIONS.md`, `CHANGELOG.md`, `AI_USAGE.md`, dan `PRESENTATION.md`.

---

### Kontribusi Bersama
- Melakukan diskusi arsitektur dan pembagian modul aplikasi *SleepTrack — Mimpy* sesuai spesifikasi studi kasus UAS Pemrograman Bergerak.
- Melaksanakan pengujian fungsional terpadu, verifikasi *unit test* (`SleepUtilsTest` & `SleepRecordDaoTest`), serta memastikan aplikasi ter-compile bersih tanpa error.
