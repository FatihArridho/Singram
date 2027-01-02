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

The app keeps the NagramX and Niagram feature sets on top of the latest Telegram Android code.

**Core**
- Telegram Android 13.5.0 (7494) with MTProto layer 239
- Local Telegram Premium (premium features without a subscription)
- No sponsored messages or ads in chats
- 16 KB memory page size support (Android 15+), APK Signature Scheme v2 + v3

**Sin Settings**
- Searchable settings hub: General, Appearance, Chats, Ghost Mode, Spy Mode, Translator, Passcode, Experimental, About
- Export / import all settings, reset to defaults, restart the app

**Appearance & UI**
- Bottom bar: position (left / center / right), tab selection, icon style, blur, button width, layout reset
- Liquid Glass and blur: refraction strength and angle, glass opacity, frosted menus, rim highlight (Android 12+, true refraction on 13+)
- Font engine: import TTF/OTF for regular, bold, italic and monospace, input text size, system font, disable bold, weight fallback
- Emoji: system emoji or custom imported emoji sets
- Chat header capsule: layout, compact mode, centered title, hidden background, topic icon, avatar badge, position
- Splash screen toggle, tablet mode, name/date formats, Solar Hijri calendar

**Chats & messages**
- Custom input bar, sticker size, double-tap actions, attach menu and chat menu items
- Default video quality (original / 1080p / 720p / 480p), auto-pause video, media preview
- Reply, save, direct share, select range, forward without caption or quote
- Local single checkmark, iOS sounds, hide sending status
- Link preview through a third-party proxy, strip tracking parameters, disable previews by default
- Message details, copy text from protected chats, admin actions and permissions menus
- Join date in member menu, online status in groups, reaction speed flags, remove zalgo text
- Confirm before calling, sending voice or video messages
- Custom media download folder

**Ghost Mode**
- Don't read messages, don't read stories, don't send online, don't send typing
- Send without sound, read on interaction, shortcuts, status indicator, go offline automatically
- Long-press an option to exclude it from ghost-mode toggling

**Spy Mode**
- Local database that keeps deleted messages
- Filters, database export, clear database
- Save media by chat type: private chats, groups, public / private channels

**Translator**
- Providers: Google, Yandex, LingoCloud, Bing, Microsoft, DeepL, Telegram API, TranSmart, DeepLX, Volcengine
- AI translator: Gemini or any OpenAI-compatible endpoint, custom prompt, temperature, model list
- Target language, do-not-translate list, auto-translate channels, whole-chat translation, translate button

**Privacy & security**
- Per-account passcode, panic code, hidden account
- Message previews while locked, session management
- Read-receipt and typing controls, hide phone number, ignore blocked users
- Local "verified" badge, hide forwarded-from for blocked users

**Media, storage & performance**
- Download boost presets (balanced / extreme / unlimited), parallel downloads, upload boost, enhanced file loader
- Custom storage path, archive and executable file handling, group call audio bitrate
- Hardware / software video rendering preference

**Network & proxy**
- DNS: system, Telegram, Cloudflare, Google, Tencent, AliDNS, custom DoH
- Proxy: HTTP/HTTPS, SOCKS5, web proxy (WS), IPv6 toggle, proxy rotation, follow Telegram proxy
- Datacenter status and ping diagnostics

**Experimental**
- Disable sensitive content filtering
- Allow screenshots everywhere (bypass FLAG_SECURE), save protected and self-destructing media
- Unlimited pinned chats and favorite stickers
- Extra chat and media tweaks

**Notifications**
- In-app, Google FCM, UnifiedPush or microG push services

**Updates**
- Built-in update checker with a selectable update channel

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

The CI workflow in `.github/workflows/build.yml` does exactly this on demand (manual dispatch): commits alone never start a build.

---

## 🇮🇩 Bahasa Indonesia

### Tentang

Singram adalah client Telegram pribadi saya untuk Android. Kodenya hasil gabungan **NagramX** dan **Niagram** (kelanjutan NagramX yang mengikuti rilis Telegram Android terbaru), tetap membawa kustomisasi dari fork-fork tersebut, ditambah fitur Telegram terbaru dan MTProto layer terbaru.

Ini bukan aplikasi Telegram resmi, dan bukan build resmi dari NagramX, Niagram, atau Telegram. Pakai dengan risiko sendiri.

### Fitur

Aplikasi tetap membawa fitur NagramX dan Niagram di atas kode Telegram Android terbaru.

**Inti**
- Telegram Android 13.5.0 (7494) dengan MTProto layer 239
- Telegram Premium lokal (fitur premium tanpa langganan)
- Tanpa pesan sponsor atau iklan di chat
- Dukungan halaman memori 16 KB (Android 15+), APK Signature Scheme v2 + v3

**Sin Settings**
- Pusat pengaturan dengan pencarian: General, Appearance, Chats, Ghost Mode, Spy Mode, Translator, Passcode, Experimental, About
- Export / import semua pengaturan, reset ke default, restart aplikasi

**Tampilan & UI**
- Bottom bar: posisi (kiri / tengah / kanan), pilihan tab, gaya ikon, blur, lebar tombol, reset layout
- Liquid Glass dan blur: kekuatan dan sudut refraksi, opacity kaca, menu frosted, rim highlight (Android 12+, refraksi penuh di 13+)
- Mesin font: impor TTF/OTF untuk regular, bold, italic, monospace, ukuran teks input, font sistem, matikan bold, fallback berat font
- Emoji: emoji sistem atau set emoji kustom yang diimpor
- Kapsul header chat: layout, mode ringkas, judul di tengah, sembunyikan latar, ikon topik, badge avatar, posisi
- Toggle splash screen, mode tablet, format nama/tanggal, kalender Hijriah Solar

**Chat & pesan**
- Input bar kustom, ukuran sticker, aksi double-tap, item menu lampiran dan menu chat
- Kualitas video default (asli / 1080p / 720p / 480p), auto-pause video, preview media
- Reply, simpan, direct share, pilih rentang, forward tanpa caption atau quote
- Centang satu secara lokal, suara iOS, sembunyikan status pengiriman
- Preview link lewat proxy pihak ketiga, hapus parameter tracking, matikan preview secara default
- Detail pesan, salin teks dari chat yang dibatasi, menu aksi admin dan izin
- Tanggal join di menu member, status online di grup, penanda kecepatan reaksi, hapus teks zalgo
- Konfirmasi sebelum menelepon, kirim voice atau video message
- Folder unduhan media kustom

**Ghost Mode**
- Tidak membaca pesan, tidak membaca story, tidak mengirim online, tidak mengirim typing
- Kirim tanpa suara, baca saat berinteraksi, shortcut, indikator status, otomatis offline
- Tekan lama sebuah opsi untuk mengecualikannya saat Ghost Mode di-toggle

**Spy Mode**
- Database lokal untuk menyimpan pesan yang sudah dihapus
- Filter, export database, hapus database
- Simpan media per jenis chat: chat pribadi, grup, channel publik / privat

**Translator**
- Penyedia: Google, Yandex, LingoCloud, Bing, Microsoft, DeepL, Telegram API, TranSmart, DeepLX, Volcengine
- AI translator: Gemini atau endpoint OpenAI-compatible apa pun, prompt kustom, temperature, daftar model
- Bahasa target, daftar bahasa yang tidak diterjemahkan, auto-translate channel, terjemahkan seluruh chat, tombol terjemahkan

**Privasi & keamanan**
- Passcode per akun, panic code, sembunyikan akun
- Preview pesan saat terkunci, manajemen sesi
- Kontrol status baca dan typing, sembunyikan nomor HP, abaikan user yang diblokir
- Badge "verified" lokal, sembunyikan forwarded-from untuk user yang diblokir

**Media, penyimpanan & performa**
- Preset download boost (balanced / extreme / unlimited), unduhan paralel, upload boost, enhanced file loader
- Path penyimpanan kustom, penanganan file arsip dan executable, bitrate audio panggilan grup
- Preferensi rendering video hardware / software

**Jaringan & proxy**
- DNS: sistem, Telegram, Cloudflare, Google, Tencent, AliDNS, DoH kustom
- Proxy: HTTP/HTTPS, SOCKS5, web proxy (WS), toggle IPv6, rotasi proxy, ikuti proxy Telegram
- Status datacenter dan diagnostik ping

**Experimental**
- Matikan filter konten sensitif
- Izinkan screenshot di mana saja (bypass FLAG_SECURE), simpan media terproteksi dan sekali-lihat
- Pin chat dan sticker favorit tanpa batas
- Berbagai tweak chat dan media tambahan

**Notifikasi**
- Push in-app, Google FCM, UnifiedPush, atau microG

**Update**
- Pemeriksa update bawaan dengan pilihan channel update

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

Workflow CI di `.github/workflows/build.yml` melakukan hal yang sama saat diminta (manual dispatch): commit saja tidak memicu build.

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
