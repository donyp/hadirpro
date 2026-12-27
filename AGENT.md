# AGENT.md: Panduan Arsitektur, Standar Kode & Aturan AI Agent

Dokumen ini adalah panduan wajib bagi developer maupun AI Coding Agent yang bekerja pada repositori aplikasi Android **HadirPro**.

> **Routing UI & Copywriting:** Untuk seluruh pekerjaan UI, komponen Compose, atau teks *user-facing*, agent wajib membaca [DESIGN.md](file:///d:/DOWNLOAD/gbt/DESIGN.md) sebagai arah desain terlebih dahulu, lalu menerapkan skill **antislop** sebagai filter kualitas, termasuk menjalankan **Delivery Gate** sebelum menyerahkan hasil.

---

## 1. Tech Stack & Dependencies Utama

Proyek ini menggunakan ekosistem **Modern Android Development (MAD)** dengan 100% **Kotlin**.

| Komponen | Teknologi / Library | Catatan Penggunaan |
| :--- | :--- | :--- |
| **Bahasa** | Kotlin 2.0+ | Gunakan Coroutines & `Flow` untuk operasi asinkron. Hindari RxJava. |
| **UI Toolkit** | Jetpack Compose + Material 3 | 100% Compose (tanpa XML layout baru). Gunakan Compose BOM terbaru. |
| **Arsitektur** | Clean Architecture + MVI / MVVM | Unidirectional Data Flow (UDF) wajib diterapkan pada setiap screen. |
| **Dependency Injection** | Hilt (`dagger.hilt`) | Gunakan `@HiltViewModel` dan `@Singleton` / `@ViewModelScoped` secara tepat. |
| **Navigasi** | Navigation Compose (Type-Safe) | Gunakan `@Serializable` route objects (Kotlinx Serialization). |
| **Networking** | Ktor Client atau Retrofit + OkHttp | Wajib konverter `kotlinx.serialization`, interceptors untuk Auth & Certificate Pinning. |
| **Local Database** | Room | Sebagai *Single Source of Truth* (SSOT) untuk fitur offline-first. |
| **Preferences / Secrets** | Jetpack DataStore + Android Keystore | Jangan pernah menyimpan token/secret di `SharedPreferences` biasa. |
| **Kamera & Face/Liveness** | CameraX + Google ML Kit Face Detection | Proses analisis gambar dilakukan pada `ImageAnalysis.Analyzer` di background executor. |
| **Lokasi & Geofence** | Google Play Services Location (`FusedLocationProviderClient`) | Wajib cek permission & status mock location sebelum membaca koordinat. |
| **Background Sync** | WorkManager + HiltWorker | Untuk sinkronisasi data absensi yang tertunda saat offline. |
| **Image Loading** | Coil 3 (`coil-compose`) | Untuk memuat avatar, thumbnail absensi, dan lampiran. |
| **Logging** | Timber | Jangan gunakan `Log.d` / `println` langsung. Matikan debug log di build `release`. |
| **Testing** | JUnit 5, MockK, Turbine, Compose UI Test | Wajib ada unit test untuk setiap `UseCase` dan `ViewModel`. |

---

## 2. Arsitektur & Struktur Proyek

Aplikasi menggunakan struktur **Clean Architecture** yang dibagi per-fitur (*Package-by-Feature*):

```text
app/
├── src/main/java/com/hadirpro/app/
│   ├── core/
│   │   ├── common/          # Result wrapper, DispatcherProvider, Date/Time utils
│   │   ├── designsystem/    # Theme, Color, Typography, Reusable Compose Components
│   │   ├── network/         # OkHttp/Retrofit setup, AuthInterceptor, CertPinner
│   │   ├── database/        # RoomDatabase, TypeConverters, Base DAO
│   │   ├── security/        # KeystoreManager, RootDetector, MockLocationChecker
│   │   └── sync/            # WorkManager Workers (AttendanceSyncWorker)
│   ├── feature/
│   │   ├── auth/            # data/, domain/, presentation/
│   │   ├── attendance/      # data/, domain/, presentation/ (Clock-in/out, Camera, Geofence)
│   │   ├── schedule/        # data/, domain/, presentation/ (Shift & Calendar)
│   │   ├── request/         # data/, domain/, presentation/ (Cuti, Izin, Lembur, Koreksi)
│   │   ├── approval/        # data/, domain/, presentation/ (Manager Inbox)
│   │   └── profile/         # data/, domain/, presentation/ (Settings, Device Info)
│   ├── navigation/          # AppNavHost, BottomBar, Type-safe Routes
│   └── HadirProApp.kt       # @HiltAndroidApp
└── src/test/                # Unit tests mencerminkan struktur package main
```

### Aturan Ketergantungan Layer (*Dependency Rule*)
1. **`presentation/`** (Composable Screens, ViewModels, UI State, UI Events):
   - Hanya boleh bergantung pada **`domain/`** (UseCases & Domain Models).
   - **DILARANG** mengimpor Retrofit DTO, Room Entity, atau kelas Android Context langsung ke dalam ViewModel (gunakan abstraksi interface jika butuh akses sistem).
2. **`domain/`** (Pure Kotlin: Entities, Repository Interfaces, UseCases):
   - Tidak boleh memiliki dependensi ke framework Android (`android.*`) atau library data (Room/Retrofit).
3. **`data/`** (Repository Implementations, Remote DataSources, Local DataSources, Mappers):
   - Mengimplementasikan interface dari `domain/`.
   - Bertanggung jawab memetakan DTO/Entity ke Domain Model menggunakan fungsi ekstensi (`toDomain()`, `toEntity()`).

---

## 3. Konvensi Penulisan Kode (Coding Standards)

### 3.1. Jetpack Compose & State Management
- **Stateless Composables:** Pisahkan `*Route` (yang memegang `ViewModel` dan mengoleksi `StateFlow` dengan `collectAsStateWithLifecycle()`) dan `*Screen` (pure stateless Composable yang hanya menerima `uiState` dan `onEvent: (UiEvent) -> Unit`).
- **Single UiState & Sealed Events:**
  ```kotlin
  data class AttendanceUiState(
      val isLoading: Boolean = false,
      val currentLocation: GeoPoint? = null,
      val isWithinGeofence: Boolean = false,
      val errorMessage: String? = null
  )

  sealed interface AttendanceEvent {
      data object OnClockInClicked : AttendanceEvent
      data class OnFaceVerified(val imagePath: String) : AttendanceEvent
  }
  ```
- **Side Effects:** Gunakan `Channel` / `SharedFlow` (one-off events) untuk navigasi, toast, atau snackbar agar tidak ter-trigger ulang saat rotasi layar.
- **Modifier:** Setiap public Composable wajib menerima `modifier: Modifier = Modifier` sebagai parameter opsional pertama setelah parameter wajib.
- **Preview:** Tambahkan `@Preview(showBackground = true)` dan `@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)` pada komponen utama untuk memverifikasi Light & Dark Mode.

### 3.2. Penamaan, UI States & Gaya Kotlin
- Gunakan `val` secara default; gunakan `var` hanya jika mutasi benar-benar diperlukan.
- Gunakan nama yang deskriptif untuk UseCase: `SubmitClockInUseCase`, `GetMonthlyAttendanceUseCase`, `ValidateGeofenceUseCase`.
- Hindari *magic numbers* dan *hardcoded strings* di UI: semua teks user-facing wajib masuk ke `strings.xml` tanpa karakter em dash (`—`).
- Setiap layar yang menampilkan data wajib menangani **Loading**, **Empty**, dan **Error** state secara eksplisit.
- Gunakan `java.time` (`Instant`, `LocalDate`, `LocalTime`, `ZonedDateTime`) untuk semua manipulasi tanggal dan waktu. Jangan gunakan `java.util.Date` atau `SimpleDateFormat`.

---

## 4. Aturan Keamanan & Anti-Fraud (Wajib Dipatuhi)

1. **Validasi Waktu:** Jangan pernah mempercayai `System.currentTimeMillis()` sebagai waktu final absensi. Gunakan selisih waktu (*offset*) yang dikalibrasi dari header `Date` server atau `SystemClock.elapsedRealtime()`.
2. **Lokasi & Anti-Mock:**
   - Selalu periksa `LocationCompat.isMock(location)` (atau `location.isMock` di API 31+).
   - Jika mock location terdeteksi, blokir aksi absensi dan catat flag keamanan ke payload audit.
3. **Kamera & Privasi:**
   - Foto selfie absensi disimpan sementara di `context.cacheDir`, dikompresi (maks 800KB, WebP/JPEG), dan langsung dihapus setelah berhasil di-upload ke server. Jangan simpan foto selfie ke galeri publik (`DCIM/`).
4. **Data Sensitif:**
   - Jangan pernah mencetak token, koordinat presisi, atau data pribadi karyawan ke `Timber` di build `release`.
   - Jangan pernah menaruh API Key, Base URL rahasia, atau Signing Key di dalam kode sumber (`git`). Gunakan `local.properties` / `BuildConfig` / environment variables CI.

---

## 5. Strategi Offline-First & Sinkronisasi

1. Saat user menekan Clock-In/Out:
   - Simpan record ke tabel Room `pending_attendance` terlebih dahulu dengan `syncStatus = PENDING`.
   - Jika internet tersedia, langsung kirim ke API. Jika sukses, update `syncStatus = SYNCED`.
   - Jika gagal (timeout/no network), jadwalkan `AttendanceSyncWorker` via `WorkManager` (`ExistingWorkPolicy.APPEND_OR_REPLACE`) dengan `BackoffPolicy.EXPONENTIAL`.
2. **Idempotency Key:** Setiap transaksi absensi yang dibuat di perangkat **wajib** menghasilkan `clientTransactionId` (UUID v4) agar server tidak mencatat absensi ganda jika terjadi retry jaringan.

---

## 6. Standar Testing

Setiap fitur baru atau perbaikan bug wajib disertai test:
- **Unit Test (`src/test`):**
  - Wajib menguji seluruh `UseCase` dan `ViewModel` (menggunakan `Turbine` untuk verifikasi emisi `StateFlow`).
  - Wajib menguji skenario *edge case* (lokasi di luar radius, mock GPS terdeteksi, token expired, mode offline).
- **UI Test (`src/androidTest`):**
  - Verifikasi alur kritis (Login, tombol Clock-In disabled saat di luar geofence, form pengajuan cuti).
- **Perintah Verifikasi Sebelum Commit:**
  ```bash
  ./gradlew testDebugUnitTest ktlintCheck lintDebug
  ```

---

## 7. Git Workflow & Commit Convention

Gunakan standar **Conventional Commits**:
- `feat(attendance): add liveness blink detection on camera screen`
- `fix(sync): handle idempotency key on offline retry`
- `refactor(auth): migrate token storage to keystore`
- `docs: update DESIGN.md color tokens`
- `test(request): add unit tests for SubmitLeaveUseCase`

---

## 8. Larangan Keras untuk AI Agent

- **JANGAN** membuat layout XML baru; gunakan Jetpack Compose sepenuhnya.
- **JANGAN** menggunakan `GlobalScope` atau `runBlocking` di kode produksi (kecuali di test).
- **JANGAN** melewati pengecekan *Mock Location*, *Device Binding*, atau *Certificate Pinning* bahkan untuk alasan mempermudah testing; gunakan *Build Variant / Flavor* (`mock` vs `prod`) atau *Dependency Injection* (`FakeSecurityChecker`) khusus di source set `debug`/`test`.
- **JANGAN** mengabaikan *Permission Denial* (Kamera & Lokasi); selalu sediakan UI *Rationale* dan tombol menuju *App Settings* jika user menolak permanen.
- **JANGAN** membuat tombol, filter, atau menu navigasi pasif (*placebo controls*) yang tidak memiliki aksi nyata.
- **JANGAN** memodifikasi file konfigurasi Gradle (`build.gradle.kts`, `libs.versions.toml`) tanpa memastikan kompatibilitas versi library.
