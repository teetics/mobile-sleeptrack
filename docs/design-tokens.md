# Design Tokens — Mimpy (SleepTrack HT-04)

Spesifikasi token visual berbasis gaya **Soft Claymorphism** untuk aplikasi **Mimpy (SleepTrack HT-04)** agar konsisten antara rancangan desain dan implementasi Jetpack Compose[cite: 8, 11].

## 1. Palet Warna (Light Mode & Night Mode)

### A. Light Mode (Siang / Normal)
| Token | Hex | Peran Visual |
| :--- | :--- | :--- |
| `CreamBackground` | `#FDFBF7` | Warna dasar layar (putih krem hangat) |
| `CreamSurface` | `#F6F2EA` | Permukaan kartu (*ClayCard*) dan kontainer |
| `PeriwinklePrimary` | `#6C7EE1` | Warna aksen utama, tombol aksi, indikator aktif |
| `PeriwinkleContainer` | `#E3E7FA` | Latar kontainer aksen & *chip* terpilih |
| `LavenderAccent` | `#B8A9E6` | Aksen sekunder wawasan & kartu tidur |
| `MintAccent` | `#8FD9B6` | Status kualitas **Baik** & target tercapai |
| `PeachAccent` | `#F7B59C` | Status kualitas **Cukup** & pengingat lembut |
| `ButterYellowAccent` | `#FCE181` | Sorotan bintang, skor, & catatan hangat |
| `TextPrimaryLight` | `#23263A` | Teks utama kontras tinggi |
| `TextSecondaryLight` | `#626780` | Teks pendukung & label |
| `OutlineLight` | `#E2DDD3` | Garis tepi halus |

### B. Night Mode (Mode Malam / Ritual Selamat Malam)
| Token | Hex | Peran Visual |
| :--- | :--- | :--- |
| `NightBackground` | `#141625` | Latar redup ramah mata saat malam hari |
| `NightSurface` | `#1E2136` | Permukaan kartu mode malam |
| `PeriwinkleNight` | `#96A4F7` | Aksen utama mode malam |
| `LavenderNight` | `#C7BAFA` | Aksen sekunder mode malam |
| `MintNight` | `#74C6A0` | Indikator positif mode malam |
| `PeachNight` | `#E89E84` | Indikator peringatan lembut mode malam |
| `ButterYellowNight` | `#EBD06D` | Aksen hangat mode malam |
| `TextPrimaryNight` | `#F2F4FC` | Teks utama mode malam |
| `TextSecondaryNight` | `#A4A9C4` | Teks pendukung mode malam |

## 2. Bentuk, Radius, dan Bayangan Clay
- **Corner Radius Utama (`ClayCard` & kontainer besar):** `28.dp`[cite: 8]
- **Corner Radius Tombol (`ClayButton`):** `20.dp`
- **Corner Radius Chip (`ClayChip`):** `16.dp`
- **Spesifikasi Bayangan Clay (*Dual-Shadow & Highlight*):**
    - *Outer Drop Shadow (bawah-kanan):* `elevation = 8.dp`, warna `#266C7EE1` (15% opacity periwinkle/gelap).
    - *Inner Top-Left Highlight:* Border tipis `1.5.dp` dengan gradasi putih `#CCFFFFFF` (Light Mode) atau `#26FFFFFF` (Night Mode) pada sisi atas-kiri untuk efek timbul lembut (*soft clay*)[cite: 8, 11].

## 3. Tipografi
- **Font Family:** Sans-serif membulat (*Rounded Sans* / sistem default Compose dengan *letter-spacing* ramah baca).
- **Skala Tipografi:**
    - `DisplayLarge`: `28.sp`, `Bold` — Sapaan utama & durasi besar.
    - `HeadlineMedium`: `20.sp`, `SemiBold` — Judul layar & kartu utama.
    - `TitleMedium`: `16.sp`, `SemiBold` — Judul sub-bagian & kartu ringkasan.
    - `BodyMedium`: `14.sp`, `Normal` — Konten utama, deskripsi wawasan, dan catatan.
    - `LabelMedium`: `12.sp`, `Medium` — *Chip*, label waktu, dan teks pendukung.

## 4. Aset Maskot Mimpy (`drawable-nodpi`)
Seluruh aset maskot disimpan dalam format `.webp` transparan di `app/src/main/res/drawable-nodpi/` dengan ukuran file masing-masing di bawah `150 KB`[cite: 8]:
1. `mimpy_mengantuk.webp` — Pose menguap/mengantuk (ritual *Selamat Malam*).
2. `mimpy_segar.webp` — Pose segar & bersemangat (ritual *Selamat Pagi* / kualitas *Baik*).
3. `mimpy_begadang.webp` — Pose mata lelah dengan ikon bulan/laptop (analisis *Begadang* / *Pejuang Deadline*).
4. `mimpy_senang.webp` — Pose tersenyum ceria (sapaan *Beranda* & target tercapai).
5. `mimpy_tidur.webp` — Pose tertidur pulas di atas bantal awan (layar redup sesi tidur `OPEN`).