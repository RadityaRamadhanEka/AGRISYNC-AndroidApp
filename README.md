# 🌾 AgriSync - Smart Agriculture Platform

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI%20Framework-Jetpack%20Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-757575?style=flat-square&logo=materialdesign&logoColor=white)](https://m3.material.io/)

**AgriSync** adalah aplikasi Android berbasis **Smart Farming** yang mengintegrasikan pemantauan Internet of Things (IoT), kecerdasan buatan (AI), teknologi *Digital Twin*, serta manajemen finansial dan produksi pertanian. Aplikasi ini dirancang untuk membantu petani, pengelola agribisnis, dan teknisi dalam mengoptimalkan hasil panen, menghemat energi, serta mendeteksi hama dan penyakit tanaman secara presisi.

---

## 📌 Daftar Isi
- [Fitur Utama](#-fitur-utama)
- [Teknologi & Tech Stack](#-teknologi--tech-stack)
- [Struktur Proyek](#-struktur-proyek)
- [Arsitektur Navigation & Layar](#-arsitektur-navigation--layar)
- [Persyaratan Sistem](#-persyaratan-sistem)
- [Cara Menginstal & Menjalankan](#-cara-menginstal--menjalankan)
- [Roadmap Pengembangan AI & ML](#-roadmap-pengembangan-ai--ml)
- [Lisensi & Kontribusi](#-lisensi--kontribusi)

---

## 🚀 Fitur Utama

AgriSync menyediakan lebih dari **20+ layar interaktif** dengan fitur-fitur unggulan sebagai berikut:

### 🔐 1. Autentikasi & Onboarding
* **Splash & Onboarding Screen**: Alur penyambutan interaktif bagi pengguna baru.
* **Login & Register**: Sistem masuk dan pendaftaran akun pengguna.

### 📊 2. Dashboard & Pemantauan Utam (AgriSync Home)
* Ringkasan kondisi lingkungan pertanian (suhu, kelembapan, kelembapan tanah, cuaca).
* Akses cepat ke seluruh modul dan navigasi aplikasi.

### 📡 3. IoT Control Center & Energi
* **IoT Control Center**: Pengendalian aktuator (pompa air, penyiram otomatis, lampu UV) secara *real-time*.
* **Energy Overview**: Monitoring konsumsi daya listrik/panel surya dan efisiensi energi sistem IoT.
* **Device Connectivity**: Status koneksi sensor, gateway, dan perangkat IoT pertanian.

### 🤖 4. AI Plant Scanner & Rekomendasi Pintar
* **Plant Scan Screen**: Pemindaian gambar daun/tanaman untuk mendeteksi gejala penyakit atau hama.
* **AI Recommendation Screen**: Rekomendasi tindakan spesifik, penggunaan pupuk, dan perawatan medis tanaman berbasis AI.

### 🌐 5. Digital Twin Pertanian
* **Digital Twin Screen**: Visualisasi virtual ekosistem lahan pertanian, pemetaaan sensor, dan simulasi kondisi lingkungan tanah secara digital.

### 📈 6. Manajemen Produksi & Simulasi Finansial
* **Production Management**: Penjadwalan masa tanam, pengelolaan pupuk, serta estimasi tanggal panen.
* **Analytics Detail**: Grafik mendalam tren pertumbuhan, tingkat kelembapan, dan histori panen.
* **Break-Even Point (BEP) Simulator**: Kalkulator & simulator titik impas keuangan usaha tani.
* **Feasibility Analysis**: Analisis kelayakan investasi agribisnis.

### 👩‍🌾 7. Fitur Petani & Komunitas
* **Farmer Feature Hub**: Katalog fitur khusus petani termasuk obrolan konsultasi pakar, catatan panen harian, artikel edukasi, dan pemantauan harga pasar harian.

### ⚙️ 8. Pengaturan & Personalization
* **Settings Screen**: Pengaturan aplikasi termasuk dukungan **Dark Mode / Light Mode** yang dinamis.
* **Edit Profile**: Pembaruan informasi akun dan profil lokasi lahan.
* **Notification Preferences**: Pengaturan preferensi notifikasi bahaya/peringatan sensor.

---

## 🛠️ Teknologi & Tech Stack

* **Bahasa Pemrograman**: [Kotlin](https://kotlinlang.org/)
* **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Declarative UI)
* **Design System**: [Material Design 3 (M3)](https://m3.material.io/)
* **Theming**: Custom `AgriTheme` dengan dukungan penuh **Edge-to-Edge** & **System Dynamic Colors / Dark Mode**.
* **Target Android SDK**: SDK 35 / 37 (Android 15 Ready)
* **Minimum Android SDK**: SDK 24 (Android 7.0 Nougat)
* **Gradle Build System**: Gradle Kotlin DSL (`build.gradle.kts`) dengan Version Catalogs (`libs.versions.toml`).

---

## 📂 Struktur Proyek

```text
AGRISYNC-AndroidApp/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   └── java/com/example/myapplication/
│       │       ├── MainActivity.kt                # Alur utama & routing navigasi
│       │       └── ui/
│       │           ├── ActivityLogScreen.kt       # Log aktivitas sistem
│       │           ├── AiRecommendationScreen.kt  # Rekomendasi AI
│       │           ├── AnalyticsDetailScreen.kt    # Detail analitik
│       │           ├── AuthScreen.kt              # Login & Register UI
│       │           ├── BreakEvenSimulatorScreen.kt# Simulator BEP
│       │           ├── DeviceConnectivityScreen.kt# Status koneksi IoT
│       │           ├── DigitalTwinScreen.kt       # Visualisasi Digital Twin
│       │           ├── EditProfileScreen.kt       # Profil pengguna
│       │           ├── EnergyOverviewScreen.kt    # Monitoring Energi
│       │           ├── Farmer*.kt                 # Modul fitur petani & komunitas
│       │           ├── FeasibilityAnalysisScreen.kt# Analisis Kelayakan Usaha
│       │           ├── HomeScreen.kt              # Dashboard Utama
│       │           ├── IotControlCenterScreen.kt  # Kontrol Perangkat IoT
│       │           ├── NotificationPreferencesScreen.kt
│       │           ├── OnboardingScreen.kt        # Onboarding
│       │           ├── PlantScanScreen.kt         # UI Scan Tanaman
│       │           ├── ProductionManagementScreen.kt
│       │           ├── SettingsScreen.kt          # Pengaturan Aplikasi
│       │           ├── SplashScreen.kt            # Splash Screen
│       │           ├── WelcomeScreen.kt           # Screen Selamat Datang
│       │           └── theme/                     # Warna, Tipografi & Tema (AgriTheme)
│       └── test/                                  # Unit Testing
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 🗺️ Arsitektur Navigation & Layar

Aplikasi menggunakan alur navigasi berbasis state terpusat di [`MainActivity.kt`](file:///C:/Users/LENOVO/AndroidStudioProjects/AGRISYNC-AndroidApp/app/src/main/java/com/example/myapplication/MainActivity.kt). Setiap layar diidentifikasi dengan `currentScreen` ID:

| ID Screen | Nama Komponen UI | Deskripsi / Fungsi |
| :--- | :--- | :--- |
| `10` | `SplashScreen` | Layar animasi pembuka |
| `11` | `OnboardingScreen` | Pengenalan fitur aplikasi |
| `12` | `WelcomeScreen` | Pilihan opsi Masuk / Daftar / Bantuan |
| `13` | `LoginScreen` | Form autentikasi masuk |
| `14` | `RegisterScreen` | Form pendaftaran akun baru |
| `0` | `AgriSyncHomeScreen` | Dashboard utama aplikasi |
| `1` | `AnalyticsDetailScreen` | Grafik & statistik data sensor/panen |
| `2` | `DigitalTwinScreen` | Simulasi lahan & sensor digital |
| `3` | `AiRecommendationScreen` | Rekomendasi pintar dari AI |
| `4` | `ProductionManagementScreen` | Pengelolaan alur & siklus produksi |
| `5` | `FeasibilityAnalysisScreen` | Analisis kelayakan usaha tani |
| `6` | `BreakEvenSimulatorScreen` | Kalkulator simulasi titik impas |
| `7` | `ActivityLogScreen` | Catatan riwayat aktivitas |
| `8` | `IotControlCenterScreen` | Pusat kontrol perangkat & saklar IoT |
| `9` | `EnergyOverviewScreen` | Monitoring penggunaan energi |
| `15` | `FarmerFeatureScreen` | Hub fitur komunitas, harga pasar & edukasi |
| `16` | `SettingsScreen` | Pengaturan aplikasi & saklar Tema |
| `17` | `EditProfileScreen` | Pengeditan data profil pengguna |
| `18` | `DeviceConnectivityScreen` | Pengaturan & pairing perangkat IoT |
| `19` | `NotificationPreferencesScreen` | Pengaturan frekuensi notifikasi |
| `20` | `PlantScanScreen` | Pemindaian kesehatan tanaman |

---

## 💻 Persyaratan Sistem

Untuk menjalankan proyek ini di lingkungan pengembangan local Anda:

1. **Android Studio**: Jellyfish (2023.3.1) / Ladybug (2024.2.1) atau versi lebih baru.
2. **JDK**: Java Development Kit 11 atau 17.
3. **Android SDK**: Build Tools 35.0.0+, Android API Level 35/37.
4. **Perangkat Uji**: Emulator Android (API Level 24+) atau Perangkat Fisik Android dengan USB Debugging aktif.

---

## 📥 Cara Menginstal & Menjalankan

1. **Clone Repositori Ini**:
   ```bash
   git clone https://github.com/RadityaRamadhanEka/AGRISYNC-AndroidApp.git
   cd AGRISYNC-AndroidApp
   ```

2. **Buka Proyek di Android Studio**:
   * Buka Android Studio -> `Open an Existing Project` -> Pilih folder `AGRISYNC-AndroidApp`.

3. **Sinkronkan Gradle**:
   * Tunggu hingga Gradle Sync selesai men-download dependensi yang dibutuhkan.

4. **Jalankan Aplikasi**:
   * Pilih target emulator atau perangkat fisik Android yang terhubung.
   * Klik tombol **Run** (`Shift + F10` atau ikon Play) di Android Studio.

---

## 🔮 Roadmap Pengembangan AI & ML

Fitur mendatang yang sedang disiapkan untuk modul **PlantScan** & **AI Agriculture**:
- [x] **Integrasi CameraX & Upload Foto Galeri**: Live preview kamera dengan lifecycle aman (kamera otomatis mati saat keluar layar), jepret foto (`ImageCapture`), kontrol flash/kamera, dan upload foto galeri untuk pengujian.
- [ ] **TensorFlow Lite (On-Device ML)**: Integrasi model klasifikasi penyakit daun lokal (`.tflite`) untuk pemindaian instan tanpa koneksi internet.
- [ ] **Gemini Vision API (Cloud LLM)**: Analisis multimodal gambar tanaman untuk diagnosa penyakit secara komprehensif beserta solusi pengobatan berbahasa Indonesia.
- [ ] **IoT Telemetry Backend**: Integrasi WebSocket / MQTT untuk penerimaan data sensor IoT secara *real-time*.

---

## 📄 Lisensi & Hak Cipta

Proyek ini dikembangkan untuk kebutuhan platform **AgriSync Smart Agriculture System**.  
Hak cipta dilindungi oleh tim pengembang AgriSync.
