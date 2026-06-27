<div align="center">

# 🎬 JDx Player

### Premium Kotlin/Compose Media Player for Android

**Built on mpvEx (MIT) — extended with AES-256 Privacy Vault, LocalSend Wi-Fi Transfer, Media Toolkit, and glassmorphic UI.**

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=for-the-badge)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://www.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Engine](https://img.shields.io/badge/Engine-libmpv-FF8800?style=for-the-badge)](https://mpv.io)

</div>

---

## 📖 Overview

**JDx Player** is a premium, ad-free Android media player built with Kotlin and Jetpack Compose. It uses **libmpv** as its playback engine (inherited from mpvEx) and extends the base with:

- 🔒 **Privacy Vault** — AES-256-GCM encrypted file storage with SHA-256 filename hashing, secure-erase delete, and internal-only playback
- 📡 **Wi-Fi Transfer** — LocalSend-inspired HTTP server with QR code pairing, UUID auth token, multipart upload support
- 🛠️ **Media Toolkit** — Video trimmer, audio extractor, voice changer, and storage cleaner
- 🎨 **Glassmorphic UI** — Dark theme with gradient feature cards, Material 3 design
- 💎 **Donation Module** — bKash, PayPal, Telegram, GitHub links with tap-to-copy

---

## 🙏 Credits & Attribution

This project is a fork and extension of the following open-source projects. All original copyright notices and license texts are preserved in the source code.

### Base Codebase
- **[mpvEx](https://github.com/marlboro-advance/mpvEx)** by marlboro-advance — MIT License
  - The entire mpv player integration, Compose UI framework, navigation, file browser, subtitle system, and playback controls are from this project.
  - Original copyright: Copyright (c) 2024 marlboro-advance

### Architectural Inspiration (clean-room reimplementation)
- **[Namida](https://github.com/idandrd/namida)** by idandrd — MIT License
  - Inspired the audio library background service architecture and playlist management patterns.
  - No source code was directly copied; patterns were studied and reimplemented from scratch.

- **[LocalSend](https://github.com/localsend/localsend)** by Tien Do Nam — MIT License
  - Inspired the Wi-Fi file transfer protocol (HTTP server + QR pairing + UUID auth).
  - The transfer implementation in JDx Player is a clean-room reimplementation using NanoHTTPD.

- **[Fossify Gallery](https://github.com/FossifyOrg/Gallery)** by FossifyOrg — Apache 2.0
  - Inspired the Privacy Vault's file hiding pattern (extension stripping, filename hashing, secure-erase).
  - The vault implementation uses AES-256-GCM encryption (javax.crypto) and SHA-256 hashing (java.security).

### Libraries
- libmpv / mpv-android — GPLv2+
- NanoHTTPD — BSD-3-Clause
- ZXing — Apache 2.0
- Jetpack Compose — Apache 2.0
- Material 3 Components — Apache 2.0

---

## 📦 Project Structure

```
jdx-player/
├── app/src/main/java/app/marlboroadvance/mpvex/
│   ├── jdx/                        # JDx Player custom features (NEW)
│   │   ├── JdxHubScreen.kt         # Hub with 4 feature cards (5th tab)
│   │   ├── vault/VaultScreen.kt     # AES-256 encrypted privacy vault
│   │   ├── transfer/TransferScreen.kt # LocalSend-inspired Wi-Fi transfer
│   │   ├── toolkit/ToolkitHomeScreen.kt # Trim, extract, voice change, cleaner
│   │   └── donation/DonationScreen.kt  # bKash/PayPal/Telegram donation
│   ├── ui/browser/                  # mpvEx browser screens (from upstream)
│   ├── ui/player/                   # mpvEx player screens (from upstream)
│   ├── ui/preferences/              # mpvEx settings (from upstream)
│   └── ...                          # 200+ other mpvEx source files
├── gradle/libs.versions.toml        # Version catalog
└── README.md                        # This file
```

---

## 🔧 Building

```bash
git clone https://github.com/The-JDdev/jdx-player.git
cd jdx-player
./gradlew assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk
```

**Prerequisites:** JDK 17+, Android SDK (compileSdk 36), Android NDK (for libmpv native build)

---

## 📄 License

MIT License — see [LICENSE](LICENSE).

The base mpvEx code is MIT-licensed by marlboro-advance. JDx Player custom features (in `app/src/main/java/.../jdx/`) are MIT-licensed by JD.

libmpv is GPLv2+. The combined work complies with both MIT and GPLv2+ terms.

---

<div align="center">

**Built by JD**

</div>
