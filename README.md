# Singram

A personal Telegram client for Android, built by mixing [NagramX](https://github.com/risin42/NagramX) and [Niagram](https://github.com/HSSkyBoy/Niagram) on top of Telegram Android.

- **Telegram version:** 13.5.0 (7494)
- **MTProto layer:** 239
- **Package name:** `com.singram.messenger`
- **Repository:** [FatihArridho/Singram](https://github.com/FatihArridho/Singram)

---

## 🇬🇧 English

### About

Singram is my personal Telegram client. It takes the merged code of NagramX and Niagram (a NagramX continuation that tracks the latest Telegram Android releases) and keeps the extra customization that those forks provide, together with the latest Telegram features and the latest MTProto layer.

It is not an official Telegram app. Use it at your own risk.

### Features

- **Modern settings & deep customization** – UI, chat behavior and visual controls.
- **Custom font engine** – system font matching, TTF/OTF import, applied across the whole interface.
- **Enhanced media controls** – default video quality, streaming parameters, optimized rendering.
- **Privacy options** – granular message database management, read-status controls and more.
- **Adaptive layout** – tablet and foldable support, dual-pane and landscape scaling.
- **Modern Android support** – 16 KB memory page size (Android 15+), APK Signature Scheme v2 + v3.

### Compatibility

- **Minimum:** Android 7.0 (API 24)
- **Target:** Android 17 (API 37)
- **Architectures:** `arm64-v8a` (built by CI), `armeabi-v7a` and `x86_64` (supported by the source)

### Download

There are no official store releases. The APK is produced by GitHub Actions:

- Open the [Actions](https://github.com/FatihArridho/Singram/actions) tab.
- Pick the latest successful **Build APK** run.
- Download the `NagramX-arm64-v8a` artifact (rename pending) and install it on your phone.

Every APK is signed with a locally generated development key, so it is not published anywhere else.

### Building from source

Prerequisites: JDK 21, Android SDK (API 37, Build-Tools 37.0.0), NDK 27.2.12479018, CMake 3.31+, NASM.

```bash
git clone --recursive https://github.com/FatihArridho/Singram.git
cd Singram

# Optional: your own Telegram API credentials
cat > local.properties <<EOF
sdk.dir=/path/to/android-sdk
TELEGRAM_APP_ID=<your_app_id>
TELEGRAM_APP_HASH=<your_app_hash>
EOF

./gradlew TMessagesProj:assembleStaging
```

The CI workflow in `.github/workflows/build.yml` does exactly this on every push to the `ci-build` branch.

---

## 🇮🇩 Bahasa Indonesia

### Tentang

Singram adalah client Telegram pribadi saya untuk Android. Kodenya hasil gabungan **NagramX** dan **Niagram** (kelanjutan NagramX yang mengikuti rilis Telegram Android terbaru), tetap membawa kustomisasi dari fork-fork tersebut, ditambah fitur Telegram terbaru dan MTProto layer terbaru.

Ini bukan aplikasi Telegram resmi, dan bukan build resmi dari NagramX, Niagram, atau Telegram. Pakai dengan risiko sendiri.

### Fitur

- **Pengaturan modern & kustomisasi mendalam** – UI, perilaku chat, dan tampilan.
- **Mesin font khusus** – pencocokan font sistem, impor TTF/OTF, diterapkan ke seluruh antarmuka.
- **Kontrol media lebih lengkap** – kualitas video default, parameter streaming, rendering yang dioptimalkan.
- **Opsi privasi** – manajemen database pesan, kontrol status baca, dan lainnya.
- **Tata letak adaptif** – dukungan tablet dan layar lipat, mode dua panel, penyesuaian landscape.
- **Dukungan Android modern** – ukuran halaman memori 16 KB (Android 15+), APK Signature Scheme v2 + v3.

### Kompatibilitas

- **Minimal:** Android 7.0 (API 24)
- **Target:** Android 17 (API 37)
- **Arsitektur:** `arm64-v8a` (dibangun CI), `armeabi-v7a` dan `x86_64` (didukung source)

### Download

Belum ada rilis resmi di store. APK dibuat lewat GitHub Actions:

- Buka tab [Actions](https://github.com/FatihArridho/Singram/actions).
- Pilih run **Build APK** terakhir yang berhasil.
- Unduh artifact `NagramX-arm64-v8a`, lalu install di HP.

Setiap APK ditandatangani dengan key development yang dibuat lokal, jadi tidak ada di tempat lain.

### Build dari source

Prasyarat: JDK 21, Android SDK (API 37, Build-Tools 37.0.0), NDK 27.2.12479018, CMake 3.31+, NASM.

```bash
git clone --recursive https://github.com/FatihArridho/Singram.git
cd Singram

# Opsional: API ID/hash Telegram milikmu
cat > local.properties <<EOF
sdk.dir=/path/to/android-sdk
TELEGRAM_APP_ID=<app_id_kamu>
TELEGRAM_APP_HASH=<app_hash_kamu>
EOF

./gradlew TMessagesProj:assembleStaging
```

Workflow CI di `.github/workflows/build.yml` melakukan hal yang sama setiap kali ada push ke branch `ci-build`.

---

## 💖 Credits / Kredit

Singram stands on the work of many upstream projects and contributors. Terima kasih untuk semua proyek dan kontributor upstream:

- [Telegram Android](https://github.com/TelegramMessenger/Telegram-Android) – the official open-source Android client
- [NagramX](https://github.com/risin42/NagramX)
- [Niagram](https://github.com/HSSkyBoy/Niagram)
- [Nagram](https://github.com/NextAlone/Nagram)
- [Nekogram](https://github.com/Nekogram/Nekogram)
- [AyuGram](https://github.com/AyuGram/AyuGram4A)
- [Cherrygram](https://github.com/arsLan4k1390/Cherrygram)
- [Dr4iv3rNope / NotSoAndroidAyuGram](https://github.com/Dr4iv3rNope/NotSoAndroidAyuGram)
- [exteraGram](https://github.com/exteraSquad/exteraGram)
- [NagramXTurbo](https://github.com/temporaryna/NagramXTurbo)
- [OctoGram](https://github.com/OctoGramApp/OctoGram)

---

## 🔒 Privacy / Privasi

The app includes the same libraries as its upstream projects (Firebase Crashlytics & Analytics). Diagnostic reporting can be disabled in the app settings. Aplikasi memakai library yang sama dengan proyek upstream (Firebase Crashlytics & Analytics); pelaporan diagnostik bisa dimatikan di pengaturan aplikasi.
