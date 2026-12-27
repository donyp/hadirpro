# Product Requirements Document (PRD)
# Aplikasi Absensi Karyawan Android: HadirPro

| Metadata | Detail |
| :--- | :--- |
| **Nama Produk** | HadirPro (Enterprise Attendance & Workforce Management) |
| **Platform Target** | Android (Minimum SDK 26 / Android 8.0, Target SDK 35 / Android 15) |
| **Versi Dokumen** | 1.0.0 |
| **Status** | Draft (Siap Review & Implementasi) |
| **Terakhir Diperbarui** | 27 Desember 2026 |

---

## 1. Ringkasan Eksekutif & Visi Produk

**HadirPro** adalah aplikasi absensi karyawan berbasis Android yang dirancang untuk menjawab kebutuhan perusahaan modern (WFO, WFH, Hybrid, dan Tim Lapangan/Field). Aplikasi ini menggabungkan kemudahan penggunaan (*zero-friction check-in*) dengan keamanan tingkat enterprise (*anti-spoofing*, *geofencing*, *liveness face recognition*, dan *device binding*) serta dukungan penuh untuk mode *offline-first*.

### Masalah yang Diselesaikan
1. **Kecurangan Absensi (Titip Absen & Fake GPS):** Sistem validasi berlapis mencegah manipulasi lokasi, foto statis, dan penggunaan multi-akun pada satu perangkat.
2. **Keterlambatan Sinkronisasi Data:** Karyawan di area dengan sinyal buruk tetap dapat melakukan absensi yang tersimpan aman secara lokal dan otomatis tersinkronisasi saat online.
3. **Proses Administrasi HR Manual:** Pengajuan cuti, izin, sakit, lembur, dan koreksi absensi terintegrasi dalam satu alur persetujuan (*approval workflow*) real-time.
4. **Pengalaman Pengguna yang Kaku:** Antarmuka modern berbasis Material Design 3 yang responsif, cepat, dan informatif.

---

## 2. Target Pengguna & Persona

| Persona | Peran | Kebutuhan Utama |
| :--- | :--- | :--- |
| **Karyawan Kantor (WFO/Hybrid)** | Staf reguler | Clock-in/out cepat (< 5 detik), melihat jadwal shift, sisa cuti, dan rekap kehadiran bulanan. |
| **Karyawan Lapangan (Field/Sales)** | Kurir, teknisi, sales | Absensi berbasis titik kunjungan klien, foto bukti lokasi, dan kemampuan *offline-first*. |
| **Manager / Supervisor** | Kepala divisi / tim | Memantau kehadiran tim hari ini secara real-time, menyetujui/menolak pengajuan cuti & lembur dengan cepat. |
| **HRD / Admin (Web Companion)** | Pengelola SDM | Mengatur lokasi geofence, jadwal shift, kebijakan keterlambatan, dan ekspor data siap *payroll*. |

---

## 3. Arsitektur Ekosistem

```text
+-----------------------+       HTTPS / TLS 1.3       +-----------------------+
|   HadirPro Android    | <=========================> |   Backend REST API    |
| (Kotlin + Compose)    |     (JWT + Cert Pinning)    | (Auth, Attendance,    |
| - Room (Offline DB)   |                             |  Approval, Payroll)   |
| - ML Kit (Face/Live)  |                             +-----------+-----------+
| - FusedLocation (GPS) |                                         |
+-----------------------+                             +-----------v-----------+
                                                      |  Web Admin Dashboard  |
                                                      | (HRD & Management)    |
                                                      +-----------------------+
```

*Catatan: Fokus utama PRD ini adalah **Aplikasi Android HadirPro** dan kontrak integrasinya dengan Backend.*

---

## 4. Fitur Lengkap & Spesifikasi Fungsional

### 4.1. Autentikasi, Keamanan Akun & Device Binding
- **Login Multi-Metode:** Email/NIK + Password, serta dukungan SSO Perusahaan (OAuth2 / Google Workspace) jika diaktifkan HRD.
- **Device Binding (1 Akun = 1 Perangkat):**
  - Saat login pertama kali, perangkat didaftarkan menggunakan kombinasi *Android Keystore Hardware-backed Key* dan *Device Fingerprint*.
  - Jika user mencoba login di perangkat baru, akses ditolak dengan pesan informatif dan opsi **"Ajukan Reset Perangkat"** ke HRD.
- **Biometric App Lock / Quick Auth:** Mendukung Sidik Jari (*Fingerprint*) atau *Face Unlock* sistem untuk membuka aplikasi atau konfirmasi cepat setelah sesi idle.
- **Manajemen Sesi:** Access Token (berumur pendek) + Refresh Token yang disimpan aman di *EncryptedSharedPreferences* / *Keystore*.

### 4.2. Sistem Absensi Inti (Clock-In, Break, Clock-Out, Overtime)
- **Alur Clock-In & Clock-Out:**
  - Validasi otomatis status hari ini (Hari Kerja, Libur Nasional, Cuti, atau Shift Khusus).
  - Tombol interaktif (*Tap* atau *Slide-to-Confirm*) untuk mencegah ketidaksengajaan (*accidental tap*).
  - Pencatatan timestamp menggunakan **Server Time / NTP-synced Time** (bukan jam lokal HP yang bisa dimanipulasi user).
- **Mode Kerja Dinamis:**
  - **WFO (Work From Office):** Wajib berada dalam radius Geofence kantor atau terhubung ke BSSID Wi-Fi kantor yang terdaftar.
  - **WFH (Work From Home):** GPS dicatat untuk keperluan audit, tanpa memblokir radius kantor (atau menggunakan koordinat rumah yang didaftarkan).
  - **Field / Dinas Luar:** Memungkinkan absensi di luar radius kantor dengan syarat menyertakan catatan tujuan/nama klien dan foto lokasi.
- **Pelacakan Jam Istirahat (Break):** Tombol opsional *Mulai Istirahat* dan *Selesai Istirahat* untuk perusahaan yang menerapkan pemotongan jam istirahat ketat.

### 4.3. Validasi Keamanan Multi-Layer (Anti-Fraud)
1. **Geofencing & Location Verification:**
   - Menggunakan `FusedLocationProviderClient` dengan prioritas `PRIORITY_HIGH_ACCURACY`.
   - Mendukung zona **Radius Lingkaran** (misal: 50m sampai 200m dari titik koordinat) dan **Polygon** (untuk area pabrik/kampus yang tidak simetris).
   - **Wi-Fi BSSID Fallback:** Jika GPS terhalang di dalam gedung bertingkat, aplikasi dapat memvalidasi MAC Address (BSSID) router Wi-Fi kantor yang di-whitelist oleh HRD.
2. **Anti-Fake GPS & Environment Integrity:**
   - Mendeteksi `isMock` / `isFromMockProvider` pada objek `Location`.
   - Memblokir aplikasi jika terdeteksi aplikasi *Mock Location* aktif, *Developer Options* (opsional sesuai kebijakan), perangkat di-**Root**, atau berjalan di **Emulator**.
   - Integrasi **Play Integrity API** untuk memverifikasi keaslian perangkat dan binary aplikasi.
3. **Face Recognition & Liveness Detection (Anti-Spoofing):**
   - Menggunakan **CameraX** + **Google ML Kit Face Detection**.
   - **Active/Passive Liveness:** Meminta pengguna melakukan aksi acak ringan (misal: *kedip mata*, *senyum*, atau *tengok kiri/kanan sedikit*) untuk memastikan wajah asli, bukan foto/layar HP lain.
   - Ekstraksi embedding wajah / pengiriman foto selfie terkompresi dengan watermark metadata (koordinat, timestamp, akurasi GPS) ke server untuk pencocokan biometrik.

### 4.4. Mode Offline-First & Auto-Sync
- **Skenario Tanpa Internet:** Jika karyawan berada di area *blank spot*, absensi tetap bisa dilakukan.
- **Mekanisme Lokal:**
  - Data absensi (foto terenkripsi, koordinat GPS, timestamp monotonic + offset, status validasi lokal) disimpan ke database lokal **Room** dengan status `PENDING_SYNC`.
  - Payload ditandatangani secara kriptografis (*HMAC / Keystore signature*) agar tidak dapat diubah sebelum dikirim.
- **Background Sync:** Menggunakan **WorkManager** dengan *NetworkType.CONNECTED* constraint dan *Exponential Backoff*. Notifikasi lokal muncul saat sinkronisasi berhasil.

### 4.5. Manajemen Shift & Jadwal Kerja
- **Tipe Jadwal:**
  - *Fixed Shift* (Senin sampai Jumat, 08:00 sampai 17:00).
  - *Rotating Shift* (Shift Pagi, Siang, Malam pada kalender bulanan).
  - *Flexible Hours* (Minimal 8 jam kerja/hari dengan rentang jam masuk 07:00 sampai 10:00).
- **Tukar Shift (Shift Swap):** Karyawan dapat mengajukan pertukaran jadwal dengan rekan satu divisi (membutuhkan persetujuan rekan & atasan).
- **Tampilan Kalender:** Kalender bulanan interaktif dengan indikator warna (Hadir, Terlambat, Izin/Cuti, Libur, Alpha).

### 4.6. Pengajuan & Approval Workflow (ESS - Employee Self-Service)
Semua pengajuan memiliki status: `Draft` -> `Pending` -> `Approved` / `Rejected` / `Cancelled`.
1. **Cuti (Leave):** Cuti tahunan, cuti melahirkan, cuti menikah, dll. Menampilkan kalkulasi saldo sisa cuti secara real-time.
2. **Sakit & Izin:** Mendukung lampiran foto/PDF (misal: Surat Keterangan Dokter) dari kamera atau galeri (maksimal 5MB, kompresi otomatis).
3. **Lembur (Overtime):** Pengajuan pra-lembur atau klaim pasca-lembur dengan durasi, alasan, dan bukti check-out lembur.
4. **Koreksi Absensi (Attendance Correction):** Jika karyawan lupa *clock-out* atau terjadi kendala teknis, dapat mengajukan koreksi jam dengan menyertakan alasan untuk disetujui atasan.
5. **Dinas Luar / Kunjungan Klien:** Check-in kunjungan multi-titik dalam satu hari kerja, lengkap dengan nama klien, ringkasan hasil kunjungan, dan foto bukti.

### 4.7. Modul Khusus Manager / Supervisor
*(Ditampilkan secara kondisional berdasarkan role pengguna)*
- **Dashboard Kehadiran Tim:** Melihat daftar anggota tim yang sudah hadir, terlambat, izin/cuti, atau belum absen hari ini.
- **Approval Inbox:** Daftar antrean persetujuan (cuti, lembur, koreksi absen, tukar shift) dengan aksi cepat **Setujui** / **Tolak** (wajib mengisi alasan jika menolak).
- **Delegasi Approval:** Kemampuan mendelegasikan wewenang persetujuan ke rekan sejawat saat manager sedang cuti.

### 4.8. Rekapitulasi, Timesheet & Kesiapan Payroll
- **Ringkasan Bulanan:** Total hari hadir, total jam kerja efektif, total keterlambatan (menit), total jam lembur, dan jumlah ketidakhadiran.
- **Riwayat Detail Harian:** Log lengkap jam masuk, jam pulang, lokasi map mini, foto selfie (thumbnail), dan status validasi.
- **Estimasi Tunjangan/Potongan (Opsional):** Menampilkan estimasi poin kedisiplinan atau informasi siap-payroll jika perusahaan mengaktifkan modul ini.

### 4.9. Notifikasi & Pengingat Pintar
- **Smart Reminder (Local Notification):** Pengingat 15 menit sebelum jam masuk dan saat jam pulang tiba (hanya aktif di hari kerja dan otomatis batal jika user sudah melakukan absensi).
- **Push Notification (FCM):**
  - Status pengajuan cuti/lembur/koreksi disetujui atau ditolak.
  - Pengumuman perusahaan dari HRD.
  - Pengingat untuk Manager jika ada pengajuan yang belum diproses > 24 jam.

---

## 5. Persyaratan Non-Fungsional (NFR)

| Kategori | Target & Spesifikasi |
| :--- | :--- |
| **Performa** | Cold start aplikasi < 1.5 detik; proses Clock-In (buka kamera hingga sukses submit) < 5 detik pada jaringan 4G. |
| **Keamanan Data** | TLS 1.3 dengan *Certificate Pinning*; enkripsi database lokal (SQLCipher opsional untuk data sensitif); token disimpan di Android Keystore; obfuscation penuh dengan R8/ProGuard. |
| **Privasi (UU PDP)** | Persetujuan eksplisit (*Consent*) sebelum mengakses Kamera & Lokasi; lokasi hanya diambil saat proses absensi/kunjungan (*foreground only*, bukan *background tracking* 24 jam kecuali mode khusus kurir). |
| **Kompatibilitas** | Android 8.0 (API 26) hingga Android 15 (API 35); mendukung berbagai rasio layar (compact phone hingga foldable/tablet). |
| **Ketersediaan & Reliabilitas** | Crash-free users > 99.5% (dipantau via Firebase Crashlytics); mekanisme *graceful degradation* saat offline. |

---

## 6. Model Data Inti (Ringkasan Entitas)

1. **`User`:** `id`, `employeeCode`, `fullName`, `email`, `role` (`EMPLOYEE`, `MANAGER`, `ADMIN`), `department`, `avatarUrl`, `boundDeviceId`.
2. **`ShiftSchedule`:** `id`, `date`, `shiftName`, `startTime`, `endTime`, `workMode` (`WFO`, `WFH`, `FIELD`), `geofenceLocations[]`, `allowedBssids[]`.
3. **`AttendanceRecord`:** `id`, `userId`, `date`, `clockInTime`, `clockOutTime`, `clockInLatLng`, `clockOutLatLng`, `clockInPhotoUrl`, `status` (`ON_TIME`, `LATE`, `EARLY_LEAVE`, `ABSENT`), `verificationMethod` (`GPS`, `WIFI`, `OFFLINE`), `syncStatus` (`SYNCED`, `PENDING`, `FAILED`).
4. **`LeaveOrOvertimeRequest`:** `id`, `userId`, `type` (`LEAVE`, `SICK`, `PERMIT`, `OVERTIME`, `CORRECTION`), `startDate`, `endDate`, `reason`, `attachmentUrl`, `status` (`PENDING`, `APPROVED`, `REJECTED`), `approverId`, `approverNote`.

---

## 7. Metrik Keberhasilan (KPIs Target)

*(Target operasional yang akan diukur pasca-peluncuran melalui analitik aplikasi)*:
- **Adoption Rate:** Target > 95% karyawan aktif menggunakan aplikasi dalam 14 hari pertama peluncuran.
- **Check-in Success Rate:** Target > 99% percobaan absensi berhasil tanpa error teknis.
- **Average Check-in Duration:** Target rata-rata waktu dari buka aplikasi hingga Clock-In selesai <= 6 detik.
- **Approval Turnaround Time:** Target waktu rata-rata persetujuan cuti/lembur turun hingga < 4 jam kerja.
- **Fraud Reduction:** Target insiden manipulasi absensi < 0.1% dari total transaksi absensi.

---

## 8. Roadmap Pengembangan

### Fase 1: MVP (Core Attendance & Security)
- Autentikasi + Device Binding.
- Dashboard Home + Clock-In/Out dengan GPS Geofencing & Selfie CameraX.
- Riwayat Absensi & Jadwal Shift Dasar.
- Pengajuan Cuti/Sakit/Izin & Approval Manager dasar.

### Fase 2: Enterprise & Anti-Fraud
- Liveness Detection (ML Kit kedip/gerak wajah) + Anti-Fake GPS & Play Integrity API.
- Offline-First Queue dengan WorkManager & Signed Payload.
- Wi-Fi BSSID Validation & Polygon Geofence.
- Lembur, Koreksi Absen, & Tukar Shift.

### Fase 3: Field Workforce & Analytics
- Mode Kunjungan Klien (Field Visit Check-in) + Upload Dokumen Multi-file.
- Smart Notifications & Geofence Auto-Prompt.
- Ringkasan Timesheet lanjutan & Integrasi Export/Payroll API.
