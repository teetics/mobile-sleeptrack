# Rancangan Database Room — Mimpy (SleepTrack HT-04)

Aplikasi **Mimpy (SleepTrack HT-04)** menggunakan **Android Room Persistence Library** (SQLite lokal) tanpa koneksi internet, dengan relasi **1-to-Many (1-N)** antara `ProfileEntity` dan `SleepRecordEntity`[cite: 5, 7].

## 1. Diagram Hubungan Entitas (ERD)
Diagram ERD tersimpan di [`docs/erd.png`](erd.png)[cite: 7].
- **Relasi:** `ProfileEntity (1) ────< (N) SleepRecordEntity`[cite: 7]
- **Foreign Key:** `SleepRecordEntity.profileId` merujuk ke `ProfileEntity.id` (`onDelete = ForeignKey.CASCADE`)[cite: 7].
- **Unique Index:** `(profileId, date)` untuk menjamin maksimal satu catatan per tanggal per profil[cite: 5, 7].

## 2. Kamus Data

### A. Tabel `profiles` (`ProfileEntity`)
| Kolom | Tipe Kotlin | Constraint | Keterangan |
| :--- | :--- | :--- | :--- |
| `id` | `Long` | `PRIMARY KEY AUTOINCREMENT` | ID unik profil pengguna |
| `nickname` | `String` | `NOT NULL` | Nama panggilan (2–20 karakter) |
| `avatarId` | `Int` | `NOT NULL` | ID pilihan avatar/pose maskot |
| `pinHash` | `String` | `NOT NULL` | Hash SHA-256 dari `salt + pin` |
| `salt` | `String` | `NOT NULL` | Salt acak pengaman PIN |
| `targetBedtime` | `String` | `NOT NULL` | Target jam mulai tidur (`HH:mm`) |
| `targetWake` | `String` | `NOT NULL` | Target jam bangun tidur (`HH:mm`) |
| `initialStyle` | `String` | `NOT NULL` | Gaya tidur awal hasil kuis onboarding |
| `createdAt` | `Long` | `NOT NULL` | Timestamp pembuatan profil[cite: 5, 7] |

### B. Tabel `sleep_records` (`SleepRecordEntity`)
| Kolom | Tipe Kotlin | Constraint | Keterangan |
| :--- | :--- | :--- | :--- |
| `id` | `Long` | `PRIMARY KEY AUTOINCREMENT` | ID unik catatan tidur |
| `profileId` | `Long` | `NOT NULL, FK, UNIQUE(profileId, date)` | Pemilik catatan tidur |
| `date` | `String` | `NOT NULL, UNIQUE(profileId, date)` | Tanggal tidur (`yyyy-MM-dd`) |
| `sleepStart` | `String` | `NOT NULL` | Jam mulai tidur (`HH:mm`) |
| `wakeUp` | `String?` | `NULLABLE` | Jam bangun (`HH:mm`), `null` jika `OPEN` |
| `durationMinutes` | `Int?` | `NULLABLE` | Durasi tidur dalam menit (`Int`) |
| `quality` | `String` | `NOT NULL` | Kualitas: `"Buruk"`, `"Cukup"`, `"Baik"` |
| `phoneUsage` | `Boolean` | `NOT NULL` | Penggunaan gawai sebelum tidur |
| `reasons` | `String` | `NOT NULL` | Kode alasan dipisah koma |
| `note` | `String` | `NOT NULL` | Catatan opsional (maks. 200 karakter) |
| `status` | `String` | `NOT NULL` | Status sesi: `"OPEN"` atau `"DONE"` |
| `startedAt` | `Long` | `NOT NULL` | Timestamp mulai ritual tidur[cite: 5, 7] |

## 3. Pemetaan ke 8 Elemen Wajib Dosen
1. **ID** → `id: Long`
2. **Tanggal** → `date: String`
3. **Mulai Tidur** → `sleepStart: String`
4. **Bangun** → `wakeUp: String?`
5. **Durasi** → `durationMinutes: Int?`
6. **Kualitas** → `quality: String`
7. **Gawai** → `phoneUsage: Boolean`
8. **Catatan** → `note: String`[cite: 7]

## 4. Daftar Kueri DAO untuk UI
- **CRUD & Sesi:** `insert`, `getAllByProfile(profileId)`, `getById(id)`, `update`, `delete`, `getOpenRecord(profileId)`[cite: 8].
- **Filter:** `getFilteredRecords(profileId, startDate?, endDate?, quality?, phoneUsage?)`[cite: 7, 8].
- **Ringkasan Dashboard:** `getTotalCount`, `getAverageDuration`, `getMostFrequentQuality`, `getPhoneUsageCount`[cite: 7, 8].