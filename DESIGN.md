# DESIGN.md: Sistem Desain & Spesifikasi UI/UX HadirPro

Dokumen ini mendefinisikan arah visual, token desain, komponen UI, interaksi, dan spesifikasi layar untuk aplikasi Android **HadirPro** berbasis **Material Design 3 (M3)**.

> **Design Read:** Reading this as an enterprise workforce & attendance Android app for Indonesian office, hybrid, and field employees, in a crisp functional-utility style, **Dial: ENERGY 2 / RHYTHM 2 / MOTION 2**.

---

## 1. Filosofi, Liveliness Dials & Identity Motif

### 1.1. Liveliness Dials
- **ENERGY 2 (Balanced):** Profesional dan tenang untuk penggunaan harian pukul 07:00 pagi, tetapi tetap tegas pada satu titik fokus utama (aksi Clock-In / Clock-Out) agar tidak terasa hambar.
- **RHYTHM 2 (Consistent with intentional breaks):** Layout daftar dan ringkasan konsisten, namun Hero Attendance Card di Beranda memiliki skala, kontras, dan struktur yang jelas berbeda dari grid ringkasan di bawahnya.
- **MOTION 2 (Purposeful transitions):** Animasi hanya hadir untuk umpan balik nyata: transisi antar tab (`250ms`), *progress ring* pada verifikasi wajah, dan *haptic feedback* saat absensi tercatat. Tidak ada animasi dekoratif (*floating/bounce*) pada elemen statis.

### 1.2. Identity Motif
- **Motif "Time-Stamped Precision":** Penggunaan angka *tabular* (`tnum`) untuk seluruh data waktu dan durasi, dipadukan dengan bingkai sudut membulat `20dp` dan garis batas tipis (`1dp` `outline`) tanpa bayangan berat, sehingga tampilan terasa seperti instrumen pencatat waktu yang presisi.

### 1.3. Alasan Keputusan Desain (R-31 Purpose Log)
- **Warna (`#2563EB` Indigo-Blue + Slate Netral):** Dipilih untuk memberi kesan dapat dipercaya dan kontras tinggi di luar ruangan (cahaya matahari) maupun di dalam ruangan, sambil membatasi aksen utama hanya pada aksi absensi dan elemen aktif (R-29).
- **Tipografi (Plus Jakarta Sans + Inter):** Plus Jakarta Sans memberi karakter modern pada judul dan jam digital, sementara Inter menjaga keterbacaan teks kecil (alamat GPS, timestamp, status) pada layar ponsel padat informasi (R-06).
- **Struktur Flat + Subtle Border:** Menghindari bayangan tebal agar antarmuka tidak terasa berat saat memuat banyak baris log harian dan jadwal (R-12).
- **Variasi Radius (`20dp` Card, `14dp` Button/Input, `50%` Status Pill):** Membedakan kontainer, kontrol aksi, dan label status secara hierarkis tanpa membuat seluruh elemen berbentuk kapsul (R-11).

---

## 2. Sistem Warna (Color Tokens)

Palet dibatasi pada **1 warna utama (`primary`)**, **netral slate**, dan **warna semantik status** yang hanya muncul untuk kondisi kehadiran atau peringatan nyata (R-29). Seluruh pasangan teks dan latar wajib memenuhi rasio kontras minimum WCAG AA (`4.5:1` teks normal, `3:1` teks besar) (R-25).

### 2.1. Light Mode Tokens
| Token | Hex | Penggunaan |
| :--- | :--- | :--- |
| `primary` | `#2563EB` | Tombol utama (Clock-In), tab aktif, link aksi, ring fokus |
| `onPrimary` | `#FFFFFF` | Teks & ikon di atas warna `primary` |
| `primaryContainer` | `#DBEAFE` | Latar chip aktif, highlight card shift hari ini |
| `onPrimaryContainer` | `#1E3A8A` | Teks di dalam `primaryContainer` |
| `secondary` | `#0F172A` | Header teks utama, elemen kontras tinggi |
| `background` | `#F8FAFC` | Latar belakang utama layar (off-white lembut) |
| `surface` | `#FFFFFF` | Latar belakang Card, Bottom Sheet, Top App Bar |
| `surfaceVariant` | `#F1F5F9` | Latar belakang input field, skeleton loader, divider halus |
| `outline` | `#CBD5E1` | Border tipis `1dp` pada card atau input field |
| `onSurface` | `#0F172A` | Teks utama (Body & Title) |
| `onSurfaceVariant` | `#475569` | Teks sekunder, label, caption, timestamp (kontras >= 4.5:1 di `#FFFFFF` & `#F8FAFC`) |

### 2.2. Dark Mode Tokens
*(Mendukung penuh Light/Dark Mode toggle di Pengaturan serta mengikuti tema sistem, terverifikasi pada kedua mode sesuai R-21 & R-34).*

| Token | Hex | Penggunaan |
| :--- | :--- | :--- |
| `primary` | `#60A5FA` | Tombol utama, elemen aktif (kontras optimal di latar gelap) |
| `onPrimary` | `#0F172A` | Teks & ikon di atas `primary` |
| `primaryContainer` | `#1E3A8A` | Latar chip aktif & highlight card |
| `onPrimaryContainer` | `#DBEAFE` | Teks di dalam `primaryContainer` |
| `background` | `#0B1120` | Latar belakang utama (Deep Navy Slate) |
| `surface` | `#131C31` | Latar belakang Card & Bottom Sheet |
| `surfaceVariant` | `#1E293B` | Latar input field & kontainer sekunder |
| `outline` | `#334155` | Border card & divider |
| `onSurface` | `#F8FAFC` | Teks utama |
| `onSurfaceVariant` | `#94A3B8` | Teks sekunder & caption (kontras >= 4.5:1 di `#131C31`) |

### 2.3. Semantic Status Colors (Light / Dark)
| Status | Light Hex | Dark Hex | Makna |
| :--- | :--- | :--- | :--- |
| **Success / On-Time** | `#15803D` (Bg: `#DCFCE7`) | `#4ADE80` (Bg: `#14532D`) | Tepat waktu, di dalam geofence, pengajuan disetujui |
| **Warning / Late** | `#B45309` (Bg: `#FEF3C7`) | `#FBBF24` (Bg: `#78350F`) | Terlambat, menunggu persetujuan (`Pending`), mode offline |
| **Danger / Error** | `#B91C1C` (Bg: `#FEE2E2`) | `#F87171` (Bg: `#7F1D1D`) | Alpha, di luar radius, Mock GPS terdeteksi, ditolak |
| **Info / Leave** | `#0369A1` (Bg: `#E0F2FE`) | `#38BDF8` (Bg: `#0C4A6E`) | Cuti, Izin, WFH, Dinas Luar |

---

## 3. Tipografi (Typography System)

| Role | Font & Weight | Size / Line Height | Letter Spacing | Penggunaan |
| :--- | :--- | :--- | :--- | :--- |
| `displayLarge` | Plus Jakarta Sans Bold | `36sp` / `44sp` | `-0.5sp` | Jam Digital Live di Home (**wajib `fontFeatureSettings = "tnum"`**) |
| `headlineMedium` | Plus Jakarta Sans SemiBold | `24sp` / `32sp` | `-0.2sp` | Judul halaman, sapaan pengguna |
| `titleMedium` | Plus Jakarta Sans SemiBold | `16sp` / `24sp` | `0sp` | Judul Card, nama bulan pada kalender |
| `bodyLarge` | Inter Regular | `16sp` / `24sp` | `0.15sp` | Konten utama, deskripsi pengajuan |
| `bodyMedium` | Inter Regular | `14sp` / `20sp` | `0.25sp` | Teks sekunder, alamat lokasi kantor |
| `labelLarge` | Inter SemiBold | `14sp` / `20sp` | `0.1sp` | Teks di dalam Tombol (*Button*) |
| `labelSmall` | Inter Medium | `11sp` / `16sp` | `0.3sp` | Status Badge (`Tepat Waktu`, `Pending`), label Bottom Nav |

---

## 4. Spacing, Radius & Elevation

- **Grid System:** Kelipatan `4dp` dan `8dp`.
  - Margin horizontal layar standar: `20dp`.
  - Jarak antar Card vertikal: `16dp`.
  - Padding internal Card: `16dp` sampai `20dp`.
- **Corner Radius:**
  - Card Utama & Bottom Sheet: `20dp` (`RoundedCornerShape(20.dp)`).
  - Tombol Utama & Input Field: `14dp`.
  - Status Badge / Pill Chip: `50%` (khusus indikator status fungsional, bukan untuk tombol atau card).
- **Elevation & Border:**
  - Gaya **Flat Surface + Subtle Border (`1dp` `outline`)** pada Light Mode, dan kontras permukaan bertingkat pada Dark Mode.

---

## 5. Komponen UI Utama (Component Specs)

### 5.1. Live Attendance Card (Focal Point di Home)
- Menampilkan Jam Digital Real-Time (`tnum`) + Tanggal & Hari.
- **Geofence Status Pill:** Indikator fungsional di bagian atas card (selalu disertai ikon + teks, bukan warna saja):
  - Hijau + ikon lokasi aktif: *"Dalam Radius Kantor ([JARAK]m), GPS Akurat"*
  - Merah + ikon peringatan: *"Di Luar Radius ([JARAK]m)"* + tombol aksi *"Refresh Lokasi"*
  - Kuning + ikon offline: *"Mode Offline, Tersimpan Lokal"*
- **Dual Time Slot:** Menampilkan `Jam Masuk` dan `Jam Pulang` berdampingan (`--:--` jika belum tercatat).
- **Action Button (Slide-to-Clock-In atau Primary Button):**
  - Tinggi `56dp` (memenuhi minimum touch target `>= 48dp`), label aksi spesifik (*"Clock In Sekarang"* / *"Clock Out Sekarang"*), bukan teks generik.

### 5.2. Camera Liveness Overlay
- Layar penuh (*Edge-to-Edge*) dengan preview CameraX menghadap depan.
- **Face Frame Guide:** Bingkai oval di tengah layar dengan *progress ring* melingkar:
  - Abu-abu saat mencari wajah.
  - Biru saat wajah terdeteksi dan menampilkan instruksi spesifik (*"Kedipkan mata Anda"*).
  - Hijau + *Haptic Feedback* saat Liveness lolos dan otomatis mengambil gambar.
- Kartu kecil di bawah layar menampilkan koordinat lokasi dan jam server saat ini.

### 5.3. Status Badge (Pill)
- Padding horizontal `10dp`, vertikal `4dp`.
- Teks `labelSmall` dengan ikon status atau titik indikator (`6dp`) di sebelah kiri. Hanya digunakan untuk status nyata (bukan label dekoratif seperti "New" atau "Fast").

### 5.4. Bottom Navigation Bar
Maksimal **4 atau 5 tab utama** (menggunakan Material 3 `NavigationBar`). Setiap item wajib menuju layar yang benar-benar ada (R-24):
1. **Beranda** (Home / Absensi)
2. **Jadwal** (Kalender Shift & Riwayat Absen)
3. **Pengajuan** (Cuti, Izin, Lembur, Koreksi)
4. **Persetujuan** *(Hanya muncul jika Role = Manager/Supervisor, lengkap dengan badge jumlah antrean nyata dari API)*
5. **Profil** (Akun, Keamanan Perangkat, Pengaturan)

---

## 6. Arsitektur Informasi & Spesifikasi Layar

*(Catatan: Seluruh nilai angka atau nama yang dicontohkan di bawah menggunakan placeholder eksplisit `[REAL DATA]` agar implementasi tidak menggunakan data fiktif).*

### 6.1. Layar Beranda (`HomeScreen`)
- **Top Bar:** Avatar inisial atau foto profil user (`[AVATAR]`), Sapaan (`"Halo, [NAMA]"`), Jabatan/Divisi, serta Ikon Notifikasi (dengan badge jumlah unread jika `> 0`).
- **Banner Peringatan (Kondisional):** Muncul di paling atas jika ada item `PENDING_SYNC` (offline) atau jika *Mock Location* terdeteksi.
- **Hero Card:** Live Attendance Card (Clock-In / Clock-Out / Istirahat).
- **Ringkasan Bulan Ini (2x2 Grid):**
  - Hadir (`[REAL DATA] Hari`)
  - Terlambat (`[REAL DATA]x, [REAL DATA]m`)
  - Sisa Cuti (`[REAL DATA] Hari`)
  - Lembur (`[REAL DATA] Jam`)
- **Aktivitas Hari Ini / Pengumuman HR:** Timeline singkat aktivitas absensi hari ini.

### 6.2. Layar Jadwal & Riwayat (`ScheduleScreen`)
- **Horizontal Week/Month Calendar Strip:** Dapat diperluas (*expandable*) menjadi kalender bulanan penuh.
- **Detail Hari Terpilih:** Menampilkan jam shift terjadwal, jam aktual masuk/pulang, foto selfie thumbnail (dapat di-tap untuk zoom), lokasi pada peta mini, dan status validasi.
- **Filter Bulan:** Dropdown pilih bulan yang benar-benar memfilter data dari repository (bukan kontrol pasif).

### 6.3. Layar Pengajuan (`RequestHubScreen`)
- **Quick Action Grid:** 4 tombol untuk membuat pengajuan baru: *Ajukan Cuti*, *Lapor Sakit/Izin*, *Ajukan Lembur*, *Koreksi Absen*.
- **Daftar Riwayat Pengajuan:** Tab filter (`Semua`, `Menunggu`, `Disetujui`, `Ditolak`).
- **Form Pengajuan:**
  - Date Range Picker.
  - Indikator sisa kuota cuti otomatis berkurang saat memilih tanggal.
  - Area Upload Lampiran (Kamera langsung atau Galeri PDF/Gambar) dengan preview thumbnail.

### 6.4. Layar Persetujuan Manager (`ApprovalScreen`)
- **Ringkasan Tim Hari Ini:** Chip filter cepat (`Semua`, `Hadir`, `Izin/Cuti`, `Belum Absen`) dengan jumlah dari data real API.
- **Antrean Approval Card:** Menampilkan nama karyawan, jenis pengajuan, tanggal, alasan, dan lampiran.
- **Aksi Cepat:** Tombol `Tolak` (memunculkan dialog wajib isi catatan) dan `Setujui` dengan konfirmasi jelas.

### 6.5. Layar Profil & Keamanan (`ProfileScreen`)
- Informasi Karyawan (NIK, Departemen, Atasan Langsung).
- **Status Keamanan Perangkat:** Menampilkan nama perangkat yang terikat (*Bound Device*), status Biometrik App Lock (Toggle fungsional), dan tombol *"Ajukan Ganti Perangkat"*.
- **Preferensi:** Tema (Sistem / Terang / Gelap), Pengingat Absensi (Toggle), Tentang Aplikasi & Versi.

---

## 7. Motion & Micro-interactions

- **Haptic Feedback:**
  - `HapticFeedbackType.LongPress` / `TextHandleMove` saat menggeser atau menekan tombol Clock-In.
  - Pola getar sukses saat verifikasi wajah Liveness selesai.
- **Transisi Layar:** Gunakan `AnimatedContent` antar tab Bottom Navigation (durasi `250ms`, kurva `FastOutSlowInEasing`), dan hormati preferensi *Remove Animations* di sistem Android.
- **Loading State:** Menggunakan **Shimmer / Skeleton Loading** yang menyerupai bentuk Card asli pada saat memuat data.

---

## 8. Penanganan Edge Cases & UI States (R-27)

Setiap layar yang menampilkan data wajib memiliki **Loading State**, **Empty State**, dan **Error State**:

| Kondisi | Perilaku UI yang Diharapkan |
| :--- | :--- |
| **Izin Lokasi/Kamera Ditolak** | Tampilkan *Empty State* dengan penjelasan mengapa izin dibutuhkan dan tombol **"Buka Pengaturan"** (deep link ke Android App Settings). |
| **Mock Location / Fake GPS Terdeteksi** | Nonaktifkan tombol Clock-In, tampilkan *Blocking Card* berwarna merah dengan pesan jelas: *"Aplikasi lokasi palsu terdeteksi. Matikan Fake GPS untuk melanjutkan absensi."* |
| **Kamera Gelap / Wajah Tidak Terlihat** | Tampilkan teks panduan dinamis di overlay kamera: *"Cari tempat yang lebih terang"* atau *"Posisikan wajah di dalam bingkai"*. |
| **Tidak Ada Koneksi Internet** | Tampilkan *Top Banner* kuning tipis: *"Mode Offline: absensi akan disimpan & dikirim otomatis saat online"*. Tombol Clock-In tetap aktif. |
| **Empty State (Belum Ada Pengajuan)** | Tampilkan pesan *"Belum ada pengajuan bulan ini"* dan tombol CTA sekunder *"Buat Pengajuan"*. |
| **Error Jaringan / Server** | Tampilkan pesan error yang jelas beserta tombol **"Coba Lagi"** yang memicu ulang request. |

---

## 9. Checklist Aksesibilitas (a11y)

- [ ] Seluruh area sentuh (*touch target*) minimal berukuran `48dp x 48dp` (R-03).
- [ ] Semua ikon tanpa teks wajib memiliki `contentDescription` yang bermakna untuk TalkBack (R-39).
- [ ] Kontras teks terhadap latar belakang memenuhi rasio minimal `4.5:1` (normal) dan `3:1` (teks besar) di Light & Dark Mode (R-25, R-34).
- [ ] Tidak mengandalkan warna saja untuk membedakan status; selalu sertai dengan ikon atau label teks.
- [ ] Layout tetap rapi dan tidak terpotong (*clipping*) saat pengguna mengatur ukuran font sistem ke `Large` atau `Largest`.
