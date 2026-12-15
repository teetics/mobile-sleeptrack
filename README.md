# SleepTrack — Mimpy (SleepTrack HT-04)

> *Teman tidur reaktif dan edukatif untuk mahasiswa — 100% offline-first berbasis Room Database dan Jetpack Compose.*

---

## 1. Informasi Proyek & Akademik

| Atribut | Keterangan |
| :--- | :--- |
| **Nama Aplikasi** | **Mimpy** (Subjudul: **SleepTrack HT-04**) |
| **Mata Kuliah** | Pemrograman Bergerak — SSI3140 (Semester 5) |
| **Institusi** | Universitas Ma Chung |
| **Dosen Pengampu** | Muhammad Nurwegiono, S.Kom., M.Kom. |
| **Kelompok** | Kelompok 4 |
| **Anggota Kelompok** | • Xander Covelin — 322410017<br>• Siti Nur Hadiah — 322410015 |
| **Teknologi Utama** | Kotlin, Jetpack Compose, Material 3, Android Room, Navigation Compose |

---

## 2. Latar Belakang, Pengguna Sasaran, & Batas Keselamatan

### A. Latar Belakang & Masalah
Mahasiswa sering kali mengalami jadwal tidur yang tidak teratur akibat tuntutan tugas kuliah, kegiatan organisasi, serta kebiasaan menggunakan gawai (*screen time*) menjelang tidur. Pencatatan tidur konvensional umumnya terasa merepotkan karena mengharuskan pengguna mengetik waktu tidur secara manual saat sudah mengantuk atau baru bangun.

### B. Pengguna Sasaran
Mahasiswa aktif berusia 18–24 tahun yang ingin memantau kebiasaan tidur harian secara mandiri tanpa memerlukan koneksi internet maupun perangkat *wearable* tambahan.

### C. Tujuan Aplikasi
Menyediakan pencatat tidur lokal (*offline-first* berbasis Room Database) dengan interaksi tanpa mengetik (*no-typing*), ritual dua ketukan (*Selamat Malam* & *Selamat Pagi*), ringkasan dan analisis pola tidur mingguan yang mudah dipahami, serta dukungan sosial ringan melalui fitur *Pamit Tidur*.

### D. Batas Keselamatan & Etika Tegas
- **Bukan Alat Medis:** Aplikasi Mimpy bersifat **edukatif dan pemantauan mandiri (*self-monitoring*)**. Aplikasi ini **tidak mendiagnosis** insomnia, *sleep apnea*, maupun gangguan tidur klinis apa pun, serta tidak menggantikan konsultasi tenaga medis atau psikolog profesional.
- **Bahasa Pengamatan Non-Klinis:** Seluruh umpan balik wawasan menggunakan bahasa pengamatan netral tanpa label diagnosis medis.
- **Privasi Lokal 100%:** Seluruh data disimpan secara lokal di perangkat menggunakan Room Database tanpa pengiriman data ke server eksternal. Akses profil diamankan dengan PIN 4 digit yang di-*hash* menggunakan **SHA-256 + salt**.

---

## 3. Evolusi Pengembangan dari UTS menuju UAS

| Aspek | Prototipe UTS (v1.0-uts) | Aplikasi UAS — Mimpy (v1.0-uas) |
| :--- | :--- | :--- |
| **Arsitektur Navigasi** | 1 halaman (*single-screen*) ditumpuk dalam `LazyColumn`. | Multi-layar terstruktur menggunakan **Navigation Compose** dengan 13+ rute dan Bottom Navigation Bar. |
| **Penyimpanan Data** | Dalam memori sementara (`mutableStateListOf`), data hilang saat aplikasi ditutup. | **Room Database** (SQLite lokal) dengan relasi 1-to-Many (`ProfileEntity` ──< `SleepRecordEntity`). |
| **Interaksi Input** | Input teks manual untuk tanggal, jam, dan teks bebas. | **100% Tanpa Mengetik (*No-Typing*)** menggunakan kalender `DatePickerField`, roda jam `TimeWheelPicker`, *chip*, *toggle*, dan numpad taktil `PinNumpad`. |
| **Keamanan & Multi-Profil** | Tidak ada profil dan keamanan PIN. | Manajemen multi-profil dengan autentikasi PIN 4 digit ter-*hash* SHA-256 + salt. |
| **Fitur Utama** | Form dasar dan ringkasan sederhana di memori. | Ritual Selamat Malam (`OPEN`), Ritual Selamat Pagi (`DONE`), Isi Susulan, Pamit Tidur, Analisis Wawasan (`SleepInsightsEngine`), dan Data Demo 14 Malam. |

---

## 4. Daftar Lengkap Layar Aplikasi (`ui/screens/`)

1. **`OnboardingScreen`**: Alur 3 slide pengenalan aplikasi, kuis gaya tidur awal 5 pertanyaan (tanpa mengetik), dan wizard pembuatan profil (nama, avatar pose Mimpy, target jam tidur/bangun, PIN 4 digit).
2. **`AuthScreen`**: Pemilihan profil tersimpan dan halaman login PIN 4 digit dengan penanganan salah PIN yang ramah tanpa *crash*.
3. **`HomeScreen` (Beranda)**: Sapaan personal dengan maskot Mimpy dinamis, banner sesi tidur aktif (`OPEN`), 4 ringkasan utama Room reaktif (Flow), kartu Pita Keteraturan, Cerita Pagi, dan akses cepat ritual.
4. **`HistoryScreen` (Riwayat)**: Daftar riwayat dengan filter rentang tanggal, filter kualitas, filter gawai, pengurutan Terbaru/Terlama, tombol Reset Filter, serta dua kondisi *empty state* berbeda dengan maskot Mimpy.
5. **`FormScreen` (Form Tambah/Ubah)**: Formulir pencatatan dengan kalkulasi durasi *real-time*, validasi tanggal ganda, validasi durasi 1–16 jam, dan tiga tombol aksi (Simpan, Batal, Reset).
6. **`DetailScreen` (Detail Catatan)**: Menampilkan rincian catatan tidur lengkap dengan tanggal, durasi, kualitas, alasan, gawai, dan catatan tambahan, serta tombol Ubah dan Hapus dengan dialog konfirmasi.
7. **`GoodNightScreen` (Ritual Selamat Malam)**: Memulai sesi `OPEN`, meredupkan antarmuka, menampilkan status `"Sedang tidur..."`, serta pintasan kirim *Pamit Tidur*.
8. **`GoodMorningScreen` (Ritual Selamat Pagi)**: Konfirmasi jam bangun (dengan deteksi otomatis sesi `OPEN` > 16 jam yang memunculkan dialog *"Lupa tekan pagi?"*), emoji kesegaran, alasan, dan penyelesaian catatan menjadi `DONE`.
9. **`CatchUpScreen` (Isi Susulan)**: Mencatat hari lampau yang terlewat dengan tanggal lampau dan default jam target profil.
10. **`PamitTidurScreen` (Pamit Tidur & Berbagi)**: 6+ template pesan obrolan, fitur Janji Tidur ke teman, dan berbagi kartu Gaya Tidur via `Intent.ACTION_SEND`.
11. **`InsightsScreen` (Wawasan)**: Arketipe gaya tidur mingguan, alasan terbanyak, Pita Keteraturan, analisis Pola Tidurmu (terbuka setelah 14 catatan selesai), dan banner disclaimer edukatif.
12. **`ProfileScreen` (Profil & Pengaturan)**: Edit identitas/avatar, target waktu, ganti PIN lama/baru via `PinNumpad`, tombol Isi Data Demo (14 Malam), Tentang Aplikasi, Keluar (Ganti Profil), dan Hapus Semua Data dengan konfirmasi 2 tahap.
13. **`AboutScreen` (Tentang Aplikasi)**: Informasi versi, batas etika non-medis, dan penjelasan keamanan penyimpanan lokal 100%.

---

## 5. Model Data & Struktur Room Database

Aplikasi Mimpy menggunakan **Android Room Persistence Library** dengan relasi Foreign Key `CASCADE` dan Unique Index:
- **`ProfileEntity`**: Menyimpan `id`, `nickname`, `avatarId`, `pinHash`, `salt`, `targetBedtime`, `targetWake`, `initialStyle`, dan `createdAt`.
- **`SleepRecordEntity`**: Menyimpan `id`, `profileId`, `date`, `sleepStart`, `wakeUp`, `durationMinutes`, `quality`, `phoneUsage`, `reasons`, `note`, `status` (`"OPEN"` atau `"DONE"`), dan `startedAt`.

---

## 6. Cara Menjalankan Aplikasi & Data Demo

1. Clone repository proyek ke komputer lokal Anda.
2. Buka proyek menggunakan **Android Studio** (Electric Eel atau versi terbaru).
3. Tunggu proses **Gradle Sync** selesai.
4. Hubungkan perangkat Android fisik atau jalankan emulator (minimal SDK 24).
5. Jalankan aplikasi (`Run 'app'`).
6. Ikuti alur Onboarding untuk membuat profil baru atau gunakan fitur **"Isi Data Demo (14 Malam)"** di menu Profil untuk langsung mengisi 14 hari riwayat tidur guna menguji fitur Wawasan dan Pola Tidurmu.

---

## 7. Desain Wireframe, Alur Navigasi, & Screenshot Aplikasi

### A. Tautan Rancangan Desain
- Wireframe UAS: [`docs/wireframe-uas.png`](docs/wireframe-uas.png)
- Alur Navigasi: [`docs/navigation-flow.png`](docs/navigation-flow.png)
- Diagram ERD: [`docs/erd.png`](docs/erd.png)

### B. Screenshot Antarmuka Utama

#### 1. Layar Beranda
![Beranda Mimpy](docs/screenshots/01-beranda.png)

#### 2. Layar Riwayat & Filter
![Riwayat dan Filter](docs/screenshots/02-riwayat-filter.png)

#### 3. Formulir Pencatatan Tidur
![Formulir Pencatatan](docs/screenshots/03-form.png)

#### 4. Detail Catatan & Konfirmasi Hapus
![Detail Catatan](docs/screenshots/04-detail-hapus.png)

#### 5. Layar Wawasan & Analisis
![Wawasan Tidur](docs/screenshots/05-wawasan.png)

---

## 8. Ringkasan Pengujian & Dokumentasi

- **Unit Testing**: Seluruh **26 unit test** (`SleepUtilsTest` & `SleepRecordDaoTest`) lulus tanpa error (`BUILD SUCCESSFUL`).
- **Skenario Pengujian**: 25 test case lengkap (`TC-01` s.d. `TC-25`) terdokumentasi dalam [`docs/test-cases.md`](docs/test-cases.md) dengan status **PASS**.

---

## 9. Dokumentasi Pendukung

- [`docs/test-cases.md`](docs/test-cases.md) — Skenario dan hasil pengujian lengkap (25 test case).
- [`docs/UAS_CONCEPT.md`](docs/UAS_CONCEPT.md) — Konsep pengembangan dan batasan etika.
- [`docs/database-design.md`](docs/database-design.md) — Kamus data tabel Room.
- [`docs/design-tokens.md`](docs/design-tokens.md) — Spesifikasi warna Soft Claymorphism.
- [`CONTRIBUTIONS.md`](CONTRIBUTIONS.md) — Pembagian kontribusi anggota kelompok.
- [`AI_USAGE.md`](AI_USAGE.md) — Dokumentasi penggunaan asisten AI.
