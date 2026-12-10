# Evaluasi Prototipe UTS — SleepTrack (v1.0-uts)

Dokumen ini merangkum hasil evaluasi kode prototipe UTS (`mobile-sleeptrack`) sebelum pengembangan tahap UAS menjadi aplikasi **Mimpy (SleepTrack HT-04)** berbasis persistensi lokal Room.

## 1. Kekurangan Teknis & Fungsional Prototipe UTS
1. **Tidak Memiliki Primary Key (`id`):** Model `SleepRecord` pada versi UTS belum memiliki atribut `id` unik sehingga setiap catatan tidak dapat diidentifikasi secara spesifik untuk fitur edit maupun hapus satuan.
2. **Data Hilang Saat Aplikasi Ditutup (In-Memory Only):** Seluruh daftar catatan tidur hanya disimpan di dalam `mutableStateListOf` pada `MainActivity.kt`. Begitu aplikasi ditutup atau di-*restart*, seluruh data pengguna hilang.
3. **Input Tanggal dan Jam Masih Berupa Teks Ketikan:** Pengguna mengetik manual tanggal (`yyyy-MM-dd`) dan jam (`HH:mm`) menggunakan `OutlinedTextField`, yang rawan salah format (*typo*) dan menambah beban interaksi saat pengguna mengantuk.
4. **Arsitektur Satu Layar (*Single-Screen*):** Formulir pencatatan, ringkasan, dan riwayat ditumpuk dalam satu `LazyColumn` pada `MainActivity.kt` tanpa navigasi antarlayar maupun pemisahan profil pengguna.
5. **Ringkasan Hanya Dihitung di Memori:** Statistik ringkasan (`SleepSummary`) dihitung langsung dari *list* sementara di memori menggunakan fungsi utilitas statis, belum terhubung dengan kueri agregasi database yang reaktif (`Flow`).
6. **Ketidaksinkronan Dokumen Laporan UTS dengan Kode Asli:** Terdapat perbedaan struktur antara dokumen laporan UTS dan implementasi kode aktual:
    - Laporan mencantumkan atribut `id` bertipe `UUID`, sedangkan kode asli belum memiliki `id`.
    - Laporan mencantumkan durasi bertipe `Double` (`durasiJam`), sedangkan kode asli menghitung durasi dalam satuan menit bertipe `Int` (`calculateSleepDuration(): Int`).
    - Laporan mencantumkan 4 tingkat kualitas tidur (termasuk label `"Sangat Baik"`), sedangkan kode asli menggunakan 3 tingkat kualitas (`"Buruk"`, `"Cukup"`, `"Baik"`).

## 2. Keputusan Penyeragaman untuk Tahap UAS
- **Struktur Data Standar:** Menggunakan Room Database dengan entitas `ProfileEntity` dan `SleepRecordEntity` yang memiliki `id: Long` (`autoGenerate = true`).
- **Tipe Durasi & Kualitas:** Menyeragamkan seluruh aplikasi ke tipe data kode asli UTS: `durationMinutes: Int` (menit) dan 3 level kualitas (`Buruk`, `Cukup`, `Baik`) dengan emoji konsisten.
- **Kesinambungan Logika UTS:** Mempertahankan fungsi `calculateSleepDuration()` dari `SleepUtils.kt` beserta *unit test* UTS (`SleepUtilsTest.kt`) agar tetap lulus sebagai bukti kesinambungan UTS ke UAS.
- **Interaksi Tanpa Mengetik:** Mengganti seluruh input tanggal, jam, kualitas, alasan, dan gawai menjadi komponen pilihan (kalender, roda jam/dial, *chip*, *toggle*, dan *numpad*), menyisakan input teks hanya untuk nama panggilan dan catatan opsional.