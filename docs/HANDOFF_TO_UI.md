# Panduan Serah-Terima Lapisan Data & Logika ke UI (`HANDOFF_TO_UI.md`)

Dokumen ini merangkum seluruh kontrak kelas, fungsi, aset, dan alur kerja lapisan data (`titis-data`) agar implementasi antarmuka pengguna (`xander-ui`) terhubung tanpa mengubah struktur database maupun validasi.

---

## 1. Akses Database & Repository
Gunakan singleton `AppDatabase` dan bungkus dengan `SleepRepository` di dalam `ViewModel`:

```kotlin
val db = AppDatabase.getInstance(context)
val repository = SleepRepository(
    profileDao = db.profileDao(),
    sleepRecordDao = db.sleepRecordDao()
)