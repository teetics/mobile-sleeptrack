# Konsep Pengembangan UAS — Mimpy (SleepTrack HT-04)

**Identitas Proyek:**
- **Nama Aplikasi:** Mimpy (Subjudul: SleepTrack HT-04)
- **Kelompok:** Kelompok 4 — Siti Nur Hadiah (322410015) & Xander Covelin (322410017)
- **Tagline:** *Teman tidur untuk mahasiswa*

## 1. Masalah, Pengguna Sasaran, dan Tujuan
- **Masalah:** Mahasiswa sering mengalami jadwal tidur tidak teratur akibat tuntutan tugas kuliah, kegiatan organisasi, serta kebiasaan menggunakan gawai sebelum tidur. Pencatatan tidur konvensional umumnya terasa merepotkan karena mengharuskan pengguna mengetik waktu tidur secara manual saat sudah mengantuk atau baru bangun.
- **Pengguna Sasaran:** Mahasiswa aktif berusia 18–24 tahun yang ingin memantau kebiasaan tidur harian secara mandiri tanpa memerlukan koneksi internet maupun perangkat *wearable* tambahan.
- **Tujuan Aplikasi:** Menyediakan pencatat tidur lokal (*offline-first* berbasis Room Database) dengan interaksi dua ketukan (*Selamat Malam* & *Selamat Pagi*), ringkasan pola tidur mingguan yang mudah dipahami, serta dukungan sosial ringan melalui fitur *Pamit Tidur*.

## 2. Batas Etika & Keamanan Informasi
- **Bukan Alat Medis:** Mimpy bersifat **edukatif dan *self-monitoring***. Aplikasi ini **tidak** mendiagnosis insomnia, *sleep apnea*, maupun gangguan tidur klinis, serta tidak menggantikan konsultasi tenaga medis/psikolog profesional.
- **Bahasa Pengamatan Non-Klinis:** Seluruh umpan balik pada fitur *Wawasan* dan *Pola Tidurmu* menggunakan bahasa pengamatan netral (contoh: *"Dalam 14 catatan terakhir, gawai muncul pada 64% malam"*) tanpa label diagnosis medis.
- **Privasi Lokal:** Seluruh data disimpan secara lokal di perangkat pengguna menggunakan Room Database tanpa pengiriman ke server eksternal. Akses profil dilindungi PIN 4 digit yang di-*hash* dengan **SHA-256 + salt** untuk privasi antar-pengguna pada perangkat yang sama.

## 3. Fitur Utama & Mekanisme Interaksi
1. **Ritual Dua Ketukan (*Selamat Malam* & *Selamat Pagi*):**
    - **Selamat Malam:** Pengguna cukup menekan tombol *Selamat Malam* sebelum tidur; sistem otomatis mencatat waktu mulai (`OPEN`), meredupkan layar dengan ilustrasi Mimpy tidur, dan menawarkan pintasan *Pamit Tidur*.
    - **Selamat Pagi:** Saat bangun, pengguna menekan *Selamat Pagi* untuk mengonfirmasi jam bangun (default jam saat ini atau diubah via roda jam), memilih level kesegaran/kualitas (`Buruk`, `Cukup`, `Baik`), serta faktor penyebab opsional, lalu menutup catatan (`DONE`).
    - **Isi Susulan & Catatan Basi:** Mendukung pengisian susulan untuk hari yang terlewat (otomatis terisi dari target jam profil) serta deteksi catatan `OPEN` yang melewati 16 jam (*Lupa tekan pagi*).
2. **Pamit Tidur & Janji Tidur:**
    - Menyediakan minimal 6 template pesan pamit tidur ramah mahasiswa untuk dikirim ke grup obrolan (WhatsApp/LINE/Telegram) melalui *Android Share Sheet* (`Intent.ACTION_SEND`) agar pengguna lebih mudah berhenti bermain gawai.
    - *Janji Tidur* memungkinkan pengguna membagikan target jam tidur malam ini kepada teman tanpa menyimpan kontak/data pihak ketiga di dalam aplikasi.
3. **Gaya Tidur Mingguan & Pola Tidurmu:**
    - Mengelompokkan kebiasaan tidur berdasarkan minimal 3 catatan ke dalam arketipe ringan: *Si Teratur*, *Nokturnal Sosial*, *Pejuang Deadline*, *Pemburu Layar*, atau *Penjelajah Malam*.
    - Bagian *Pola Tidurmu* baru terbuka setelah terkumpul minimal **14 catatan** guna memastikan observasi berbasis data yang memadai.
4. **Interaksi Tanpa Mengetik:**
    - Seluruh input menggunakan kontrol pilihan (kalender, roda jam/dial, *chip* alasan, *emoji selector*, *toggle* gawai, dan *PIN numpad*). Input teks dibatasi hanya pada nama panggilan (2–20 karakter) dan catatan opsional (maksimal 200 karakter).

## 4. Hipotesis yang Belum Terbukti (Catatan Keterbatasan)
- **Efek Pamit Tidur:** Hipotesis bahwa mengirim pesan *Pamit Tidur* ke grup obrolan secara signifikan mempercepat waktu tidur pengguna belum diuji secara empiris.
- **Efek Janji Tidur:** Hipotesis bahwa membagikan target tidur (*Janji Tidur*) meningkatkan kepatuhan jadwal tidur mahasiswa memerlukan evaluasi longitudinal di luar cakupan rilis UAS ini.