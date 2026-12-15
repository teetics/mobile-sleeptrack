# Panduan Presentasi & Simulasi *Defense* — Mimpy (SleepTrack HT-04)

Dokumen ini adalah panduan dan kerangka presentasi berdurasi **15–18 menit** untuk Ujian Akhir Semester (UAS) mata kuliah **Pemrograman Bergerak (SSI3140)**, Universitas Ma Chung.

---

## 1. Pembagian Waktu Presentasi (Total 15–18 Menit)

| Waktu | Topik Utama | Anggota Pembicara | Poin Kunci & Penekanan |
| :--- | :--- | :--- | :--- |
| **Menit 0–2** | Latar Belakang & Batas Etika | Siti Nur Hadiah (Titis) | Masalah kurang tidur mahasiswa, target pengguna (18–24 tahun), tujuan aplikasi, dan **batas etika tegas** (edukasi mandiri, bukan diagnosis medis). |
| **Menit 2–5** | Evolusi Arsitektur dari UTS ke UAS | Siti Nur Hadiah (Titis) | Perbandingan prototipe UTS (*in-memory*, 1 halaman) dengan UAS (Room Database, Navigation Compose, PIN SHA-256, *no-typing UI*). |
| **Menit 5–11** | Demonstrasi Langsung (*Live Demo*) | Xander Covelin | Alur Onboarding/PIN, Beranda reaktif Flow, Ritual Malam/Pagi & Isi Susulan, CRUD Form/Detail/Hapus, Filter Riwayat, Wawasan (Data Demo 14 malam), Pamit Tidur, dan Uji Persistensi. |
| **Menit 11–18** | Penjelasan Teknis & *Defense* Sesi Tanya Jawab | Titis & Xander | Penjelasan lapisan data (Room/DAO/Repository), mesin wawasan (`SleepInsightsEngine`), serta simulasi modifikasi kode langsung jika diminta dosen. |

---

## 2. Panduan Isi Sesi per Bagian

### A. Menit 0–2: Latar Belakang & Batas Keselamatan (Pembiara: Titis)
- **Masalah:** Mahasiswa sering mengalami jadwal tidur tidak teratur akibat tugas dan penggunaan gawai. Pencatatan konvensional merepotkan.
- **Solusi:** Aplikasi **Mimpy (SleepTrack HT-04)** — *Teman tidur untuk mahasiswa*.
- **Batas Keselamatan (Penting!):** Menekankan bahwa Mimpy adalah alat **edukatif dan pemantauan mandiri (*self-monitoring*)**. Aplikasi ini **tidak mendiagnosis** insomnia atau gangguan tidur klinis serta bukan pengganti dokter/psikolog.

### B. Menit 2–5: Evolusi Arsitektur UTS menuju UAS (Pembicara: Titis)
- Menjelaskan migrasi dari struktur *single-screen* UTS (data hilang saat restart) ke arsitektur profesional UAS:
  - **Navigation Compose** (13+ rute dan Bottom Navigation Bar adaptif).
  - **Room Database** (persistensi lokal 100% *offline-first*).
  - **Keamanan PIN 4 Digit** (*hashing* SHA-256 + salt).
  - **Antarmuka Tanpa Mengetik (*No-Typing*)**: Penggunaan kalender, roda jam (*TimeWheelPicker*), chip kesegaran, dan numpad taktil.

### C. Menit 5–11: Demonstrasi Langsung (*Live Demo*) (Pembicara: Xander)
Urutan demo aplikasi yang disarankan di emulator/perangkat:
1. **Onboarding & Pembuatan Profil:** Menunjukkan slide interaktif, kuis gaya tidur awal, input nama panggilan, pemilihan pose maskot Mimpy, target waktu tidur/bangun, dan pembuatan PIN 4 digit via `PinNumpad`.
2. **Beranda Reaktif (`HomeScreen`):** Menampilkan sapaan personal, pose maskot dinamis, dan 4 ringkasan Room berbasis `Flow`.
3. **Ritual Selamat Malam & Pamit Tidur:** Menekan `"Mulai Tidur Sekarang"`, melihat layar redup status `"Sedang tidur..."` (tanpa duplikat), serta mengirim pesan *Pamit Tidur* via Android Share Sheet (`Intent.ACTION_SEND`).
4. **Ritual Selamat Pagi & Isi Susulan:** Menyelesaikan tidur dengan konfirmasi jam bangun dan emoji kesegaran, serta mendemonstrasikan menu *Isi Susulan* untuk tanggal lampau.
5. **Form Tambah/Ubah & Detail/Hapus (`FormScreen` & `DetailScreen`):** Menambah catatan baru, validasi durasi 1–16 jam, mengubah catatan, serta menghapus catatan melalui dialog konfirmasi dua tahap.
6. **Riwayat & Filter Multi-Kriteria (`HistoryScreen`):** Menyaring catatan berdasarkan rentang tanggal kalender, chip kualitas, chip gawai, dan pengurutan Terbaru/Terlama, serta menunjukkan dua *empty state* berbeda.
7. **Wawasan & Data Demo (`InsightsScreen`):** Mengetuk tombol **"Isi Data Demo (14 Malam)"** di profil untuk langsung membuka analisis Pola Tidurmu dan arketipe Gaya Tidur mingguan.
8. **Uji Persistensi:** Melakukan *force close* aplikasi dari pengaturan sistem dan membukanya kembali untuk membuktikan data dan sesi tetap aman tersimpan.

### D. Menit 11–18: Tanya Jawab & *Defense* Teknis (Pembicara: Titis & Xander)
- **Titis:** Siap menjelaskan struktur Room Database (`ProfileEntity`, `SleepRecordEntity`, `SleepRecordDao`), pengamanan PIN SHA-256, dan logika analitik `SleepInsightsEngine`.
- **Xander:** Siap menjelaskan implementasi UI reaktif, *state hoisting*, Navigation Compose, penanganan *SQLiteConstraintException*, dan helper berbagi aman `shareTextSafely`.

---

## 3. Panduan Simulasi Modifikasi Kode (*Live Coding / Defense*)

Jika dosen pengampu meminta modifikasi kode secara langsung pada saat presentasi, berikut adalah referensi berkas kunci beserta lokasi baris yang aman dan cepat untuk diubah:

1. **Mengubah Pesan Validasi atau Batas Durasi Tidur:**
   - **File:** `com/example/sleeptrack/SleepUtils.kt`
   - **Fungsi:** `validateSleepRecord(...)` atau `calculateSleepDuration(...)`.
   - **Contoh Tugas:** *"Ubah batas minimal durasi tidur menjadi 2 jam (120 menit)."* -> Ubah angka `60` pada `duration !in 60..960` menjadi `120`.

2. **Menambah Informasi pada Kartu Ringkasan atau Riwayat:**
   - **File:** `com/example/sleeptrack/ui/screens/HistoryScreen.kt`
   - **Komponen:** `HistoryItemCard(...)`.
   - **Contoh Tugas:** *"Tambahkan teks label khusus pada item riwayat jika catatan menggunakan gawai."* -> Modifikasi baris teks pada `HistoryItemCard`.

3. **Mengubah Kategori Filter atau Urutan Default:**
   - **File:** `com/example/sleeptrack/ui/screens/HistoryScreen.kt`
   - **Variabel:** `var sortDescending by remember { mutableStateOf(true) }`.
   - **Contoh Tugas:** *"Ubah urutan default riwayat menjadi terlama terlebih dahulu."* -> Ubah nilai default `true` menjadi `false`.

4. **Menyesuaikan Teks Pesan Pamit Tidur:**
   - **File:** `com/example/sleeptrack/ui/screens/PamitTidurScreen.kt`
   - **Variabel:** `val PAMIT_TIDUR_TEMPLATES`.
   - **Contoh Tugas:** *"Tambahkan 1 template pesan pamit tidur baru."* -> Tambahkan string baru ke dalam *list* `PAMIT_TIDUR_TEMPLATES`.
