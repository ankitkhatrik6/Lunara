<div align="center">

# Lunara for Android

### A free and open source music player with no sign-in required

Browse and stream the YouTube Music catalogue, play it through Media3,
and follow synced lyrics from multiple providers.
No account, no cookies, no tracking.

<br />

[![Platform](https://img.shields.io/badge/Platform-Android-27CE65?style=flat-square&logoColor=27CE65&labelColor=000000&logo=android)](#installation)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-27CE65?style=flat-square&logoColor=27CE65&labelColor=000000&logo=kotlin)](#technology)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack_Compose-27CE65?style=flat-square&logoColor=27CE65&labelColor=000000&logo=jetpackcompose)](#technology)
[![Media3](https://img.shields.io/badge/Audio-Media3-27CE65?style=flat-square&logoColor=27CE65&labelColor=000000&logo=android)](#technology)
[![Gradle](https://img.shields.io/badge/Build-Gradle-27CE65?style=flat-square&logoColor=27CE65&labelColor=000000&logo=gradle)](#building)
[![License](https://img.shields.io/badge/License-GPL--3.0-27CE65?style=flat-square&logoColor=27CE65&labelColor=000000&logo=gnu)](LICENSE)

[![Releases](https://img.shields.io/github/v/release/ankitkhatrik6/lunara?include_prereleases&sort=semver&label=Release&color=27CE65&style=flat-square&logoColor=27CE65&labelColor=000000&logo=github)](https://github.com/ankitkhatrik6/lunara/releases/latest)
[![No sign-in](https://img.shields.io/badge/Sign--in-Not_required-27CE65?style=flat-square&logoColor=27CE65&labelColor=000000)](#privacy)

<br />

[Overview](#overview) &nbsp;|&nbsp; [Features](#features) &nbsp;|&nbsp; [Installation](#installation) &nbsp;|&nbsp; [Architecture](#architecture) &nbsp;|&nbsp; [Building](#building) &nbsp;|&nbsp; [Privacy](#privacy)

</div>

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Installation](#installation)
- [Privacy](#privacy)
- [Architecture](#architecture)
- [Technology](#technology)
- [Building](#building)
- [Troubleshooting](#troubleshooting)
- [License](#license)
- [Author](#author)

---

## Overview

Lunara is a GPL-3.0 Android music player with a sign-in-free, account-free listening experience. It combines the YouTube Music InnerTube catalogue with Media3 playback, a persistent player, and synced lyrics, all without requiring a Google or YouTube account.

## Features

### Discovery and Catalogue

| Feature | Description |
|---------|-------------|
| **YouTube Music catalogue** | InnerTube-powered browse pages, artists, albums, and playlists. |
| **Live home discovery** | A signed-out home feed with live discovery content. |

### Playback

| Feature | Description |
|---------|-------------|
| **Media3 / ExoPlayer** | Audio playback through AndroidX Media3 with notification and lock screen controls. |
| **Queue, radio, and autoplay** | Manage the queue, start radio from a track, and keep playing automatically. |
| **Persistent player** | A persistent mini-player and an expanded player sheet. |

### Lyrics

| Feature | Description |
|---------|-------------|
| **Synced lyrics** | Time-synced lyrics through Paxsenix, LRCLIB, KuGou, LyricsPlus, and related lyric modules. |

### Library

| Feature | Description |
|---------|-------------|
| **Downloads** | Save tracks for offline playback. |
| **Local music** | Play audio files already on the device. |
| **Favorites, history, and playlists** | Stored locally on the device. |
| **Wrapped** | Weekly, monthly, and yearly listening summary screens. |

### Interface

| Feature | Description |
|---------|-------------|
| **Compose Material 3** | A Jetpack Compose Material 3 interface with Lunara branding. |

## Installation

Download the latest signed APK from the [Releases](https://github.com/ankitkhatrik6/lunara/releases/latest) page and install it on your device.

> [!NOTE]
> If you previously installed an earlier or unofficial build of Lunara, uninstall it once before installing the latest release. See [Troubleshooting](#troubleshooting) for details.

## Privacy

Lunara never restores or uses a Google or YouTube account cookie. The catalogue and discovery feed operate signed out.

| Policy | Detail |
|--------|--------|
| **Account** | No sign-in and no account are required. |
| **Cookies** | No Google or YouTube account cookie is restored or used. |
| **Discovery** | The catalogue and home feed run in a signed-out state. |
| **Data on device** | Favorites, history, playlists, and downloads are stored locally. |

## Architecture

Lunara is a multi-module Gradle project. The `app` module contains the application and UI, and the other modules provide the catalogue and lyrics sources it depends on.

| Module | Purpose |
|--------|---------|
| `app` | Application entry point, Compose UI, playback service, local data, and downloads. |
| `innertube` | YouTube Music InnerTube client and stream resolution. |
| `lrclib` | LRCLIB lyrics provider. |
| `paxsenix` | Paxsenix lyrics provider. |
| `betterlyrics` | Better Lyrics provider. |
| `kugou` | KuGou lyrics provider. |
| `shazamkit` | ShazamKit integration. |

## Technology

| Area | Choice |
|------|--------|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Audio | AndroidX Media3 (ExoPlayer) |
| Catalogue | YouTube Music InnerTube |
| Lyrics | Paxsenix, LRCLIB, KuGou, LyricsPlus |
| Build | Gradle (Kotlin DSL), multi-module |

## Building

### Requirements

- JDK 17 or newer
- Android SDK

### Build commands

```bash
git clone https://github.com/ankitkhatrik6/lunara.git
cd lunara

# Unit tests
./gradlew testDebugUnitTest

# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease
```

### Build outputs

| Build type | Path |
|------------|------|
| Debug | `app/build/outputs/apk/debug/app-debug.apk` |
| Release | `app/build/outputs/apk/release/app-release.apk` |

## Troubleshooting

<details>
<summary><b>"App not installed" or "package conflict"</b></summary>

<br />

This happens when a build is installed over a previous build that has the same package name but a different signing certificate, or when the version code is not increased. To resolve it:

1. Uninstall the previously installed Lunara build.
2. Install the latest release APK.

Subsequent updates from the same release channel install without conflict.

</details>

<details>
<summary><b>"Play Protect blocked this app because the developer is unknown"</b></summary>

<br />

Play Protect shows this warning for applications that are not distributed through Google Play. When the warning appears, choose to install anyway, or add Lunara to the allowed list in the Play Store settings under Play Protect.

</details>

## License

Lunara is distributed under the [GNU General Public License v3.0](LICENSE). See the license file for the upstream attribution and fork requirements.

Lunara is an independent project. It is not affiliated with, endorsed by, or sponsored by Google LLC, YouTube, or Spotify AB.

## Author

Designed and developed by **Ankit**, a BSc CSIT student and full-stack developer based in Kathmandu, Nepal.

[![GitHub](https://img.shields.io/badge/GitHub-ankitkhatrik6-27CE65?style=flat-square&logoColor=27CE65&labelColor=000000&logo=github)](https://github.com/ankitkhatrik6)
[![Portfolio](https://img.shields.io/badge/Portfolio-ankitkhatri.me-27CE65?style=flat-square&logoColor=27CE65&labelColor=000000&logo=googlechrome)](https://ankitkhatri.me)
[![Instagram](https://img.shields.io/badge/Instagram-21ank1t-27CE65?style=flat-square&logoColor=27CE65&labelColor=000000&logo=instagram)](https://instagram.com/21ank1t)

---

<div align="center">

Built with Kotlin and Jetpack Compose.

</div>
