# HadirPro Android

Aplikasi absensi karyawan berbasis Android (Kotlin, Jetpack Compose, Material 3, Hilt, Room, CameraX, ML Kit, WorkManager).

## Dokumen Utama
- [PRD.md](PRD.md): Spesifikasi produk, fitur, dan roadmap.
- [AGENT.md](AGENT.md): Panduan arsitektur, standar kode, keamanan, dan testing.
- [DESIGN.md](DESIGN.md): Sistem desain visual, token warna Light/Dark Mode, tipografi, dan spesifikasi layar.
- [API_SPEC.yaml](API_SPEC.yaml): Kontrak OpenAPI 3.1.0 untuk integrasi backend.

## Cara Membuka dan Menjalankan
1. Buka folder proyek ini di **Android Studio** (Ladybug atau lebih baru dengan JDK 17).
2. Tunggu proses **Gradle Sync** selesai.
3. Jalankan unit test melalui terminal:
   ```bash
   ./gradlew testDebugUnitTest
   ```
4. Jalankan aplikasi pada emulator atau perangkat fisik Android (API 26+).

## Struktur Ringkas
- `app/src/main/java/com/hadirpro/app/core/`: Design system, Room database, location/geofence, security, network, notification, dan sync worker.
- `app/src/main/java/com/hadirpro/app/feature/`: Fitur `auth`, `attendance`, `schedule`, `request`, `approval`, `visit`, dan `profile`.
- `app/src/test/`: Unit tests (`HomeViewModelTest`, `GeofenceValidatorTest`, `LoginViewModelTest`, `ApprovalViewModelTest`).
- `app/src/androidTest/`: Compose UI tests (`HomeScreenTest`).
