# AI Usage – SleepTrack (Mimpy)

Dokumen ini mencatat transparansi penggunaan asisten kecerdasan buatan (AI) sebagai alat bantu selama proses pengembangan proyek **Mimpy (SleepTrack HT-04)**.

---

## 1. Catatan Penggunaan AI — Siti Nur Hadiah (Titis) / Tahap Awal (Commit 1–16)
- **Alat AI:** ChatGPT / Gemini
- **Tujuan:** Berdiskusi mengenai struktur Room Database (Entity, DAO, Repository), pengamanan PIN SHA-256 + salt, logika analitik `SleepInsightsEngine`, serta perancangan komponen UI Soft Claymorphism dasar.
- **Verifikasi:** Seluruh kode yang disarankan diuji ulang, dipahami, dan disesuaikan dengan kebutuhan proyek sebelum digabungkan.

---

## 2. Catatan Penggunaan AI — Xander Covelin / Tahap Lanjutan (Commit 17–25)

Berikut adalah rincian penggunaan AI oleh Xander Covelin dalam menyelesaikan implementasi fitur lanjutan, perbaikan defect, dan dokumentasi akhir:

| Tanggal | Alat AI | Prompt / Topik | Tujuan | Bagian yang Digunakan | Modifikasi / Pemahaman Mahasiswa |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **13 Des 2026** | ChatGPT | *"How to implement FormScreen in Jetpack Compose supporting both add and edit modes with Room DAO and unique date constraint handling."* | Memahami struktur form reaktif untuk mode tambah dan ubah serta penanganan *SQLiteConstraintException*. | Kerangka logika `saveSleepRecord` di `SleepViewModel.kt` dan struktur `FormScreen.kt`. | Mahasiswa menyesuaikan penanganan duplikat tanggal dan pesan error berbahasa Indonesia sesuai standar spesifikasi UAS. |
| **14 Des 2026** | ChatGPT | *"Best practices for implementing DateRangePicker and dynamic filters in Jetpack Compose without typing (no-typing UI)."* | Menyusun filter multi-kriteria untuk layar Riwayat (`HistoryScreen.kt`) dengan *empty state* ganda. | Implementasi logika filter reaktif dan kondisi *empty state* 1 dan 2. | Mahasiswa menyesuaikan komponen `DateRangeField` dan `ClayChip` agar 100% tanpa mengetik (*no-typing*). |
| **14 Des 2026** | ChatGPT | *"Implementing sleep rituals (Good Night OPEN session and Good Morning DONE conversion with 16-hour overdue check)."* | Mengembangkan logika anti-duplikasi sesi `OPEN` dan pengecekan durasi ritual pagi. | Fungsi `startGoodNightRitual`, `completeGoodMorningRitual`, dan dialog *"Lupa tekan pagi?"*. | Mahasiswa menambahkan *mutex* anti-klik ganda (`isSubmitting`) untuk mencegah *double tap* dan *crash*. |
| **15 Des 2026** | ChatGPT | *"How to implement secure profile PIN change workflow and two-step confirmation dialog for wiping local Room database."* | Menyusun alur verifikasi PIN lama via `PinNumpad` dan konfirmasi hapus data bertahap. | Logika `changeProfilePin` dan dialog konfirmasi hapus 2 tahap di `ProfileScreen.kt`. | Mahasiswa memastikan `PinSecurity.verifyPin` terintegrasi dengan benar dan sesi `SessionManager` dibersihkan dengan aman. |
| **15 Des 2026** | ChatGPT | *"Structuring comprehensive test cases markdown table for Android UAS project (25 test cases)."* | Menyusun tabel format Markdown untuk 25 test case (`TC-01` s.d. `TC-25`). | Struktur kolom dan skenario uji pada `docs/test-cases.md`. | Mahasiswa menyesuaikan hasil aktual berdasarkan verifikasi pengujian perangkat dan *unit test* di Android Studio. |

---

## 3. Tanggung Jawab Tim
AI digunakan semata-mata sebagai alat bantu referensi dan diskusi teknis. Anggota tim (Titis & Xander) bertanggung jawab penuh atas pemahaman kode, pengujian fungsional, kelulusan *unit test*, serta penjelasan saat presentasi proyek UAS.
