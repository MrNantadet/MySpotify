<div align="center">

<img src="assets/icon.png" width="104" alt="MySpotify">

# MySpotify — Android APK

**A native Spotify player for Android, with the interface in Spanish, English, Italian, Japanese, Simplified Chinese and Traditional Chinese.**

**English** · [Español](README.es.md) · [Italiano](README.it.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md)

[![Download the APK](https://img.shields.io/badge/Download-APK%20%C2%B7%2022.6%20MB-ef3b45?style=for-the-badge)](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3a6ea5?style=flat-square)](#requirements)
[![arm64](https://img.shields.io/badge/CPU-arm64--v8a-555555?style=flat-square)](#requirements)
[![AGPL-3.0](https://img.shields.io/badge/License-AGPL--3.0-c2410c?style=flat-square)](LICENSE)

**[⬇ Download the APK](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)** · [Instalar (español)](README.es.md#edición-android) · [Leer en español](README.es.md) · [Source code](#source-code)

</div>

This repository publishes **MySpotify as an Android APK**. It is the same Go + MyGo player as the desktop app, running natively on the phone with an in-process audio backend (Media3/ExoPlayer + Widevine through the system's `MediaDrm`). Music plays inside the app: no browser, no WebView and no pop-up window opens to play a song.

## Download

| File | Size | Version |
|---|---|---|
| [`MySpotify-0.4.54-android-arm64.apk`](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk) | 22.6 MB | 0.4.54 |

<a id="requirements"></a>

| | |
|---|---|
| Package | `dev.margbug.vinyl` |
| Version | 0.4.54 (versionCode 454) |
| CPU | arm64-v8a (64-bit phones and tablets) |
| Minimum Android | 8.0 Oreo (API 26) |
| Signing | Debug key, for sideloading (not for Google Play) |
| Interface languages | Sistema (follows the phone), Español, English, 简体中文, 繁體中文, Italiano, 日本語 — Spanish by default (Settings › Appearance › Language) |

## Install

### On the phone (recommended)

1. Open this page on the phone and tap **[Download the APK](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)**, or copy the file to the phone by USB.
2. Open the downloaded file: tap it in the notification or in the **Files** app.
3. If Android asks, allow **Install unknown apps** for the browser or file manager you are installing from, then tap **Install**.
4. If the installation is refused because of a signature conflict (another build with the same package installed, such as an official MySpotify), uninstall that app first; you will lose its settings.
5. Open **MySpotify**. You can browse without an account; sign in to Spotify when you want to play the Spotify catalogue. Local music works without signing in.

### With ADB (from a computer)

With [Android platform-tools](https://developer.android.com/tools/releases/platform-tools), USB debugging enabled and the phone connected:

```
adb install -r MySpotify-0.4.54-android-arm64.apk
```

To launch it from the computer:

```
adb shell am start -n dev.margbug.vinyl/dev.mygo.MyGoActivity
```

The same `adb install -r` updates the app in place, keeping settings, the local music permission and the session.

## What is in the APK

- **Native playback, in the app.** Media3/ExoPlayer with Widevine (through the system's `MediaDrm`): no browser and no pop-up window. While music plays, a foreground service keeps it playing in the background and with the screen off; when paused or not playing, the service stops and the notification goes away, so Android can close the app as any other.
- **Notification and lock screen controls.** Cover, title, artist, progress, previous / play-pause / next and playback mode; headphones and media keys work too.
- **Playback modes.** Lineal (list order), Aleatorio (shuffle), Repetir todo (repeat the queue) and Repetir una canción (repeat the current song), in one chip inside Now Playing.
- **Local music from the phone.** Allow audio access and the app lists all the music stored on the device, wherever it is (including folders Android's folder picker won't let you choose); durations are shown, `Artist - Title` names are split and bitrate suffixes such as `(128 kbps)` are dropped. Files play from where they are, without copying them: MP3, FLAC, M4A, AAC, OGG, Opus, WAV, WMA, MKA and MP4. No sign-in is needed for local music.
- **Six interface languages plus System**: Español (default), English, Italiano, 日本語, 简体中文 and 繁體中文. Dates, plural forms, Spanish-style compact numbers and Spotify's headings follow the chosen language; change it at any time in Settings › Appearance › Language.
- **The player and its pages**: home, daily mixes, charts, search, playlists, albums, artists, lyrics from LRCLIB and NetEase with translation, music videos, podcasts, queue, radio, recently played.
- **Phone layout**: compact sidebar, two-column shortcuts, stacked headers, a floating rounded player bar, Now Playing with tabs and animated lyrics, adaptive icon.
- **No analytics or tracking.** Settings, session and the local music permission stay on the phone.

## Source code

The full source of this build is in this repository:

| Path | What it is |
|---|---|
| `internal/player/androidaudio/` | Android audio backend: `AudioPlayerPlugin.kt` (ExoPlayer + Widevine), `AudioControls.kt` (MediaSession, metadata and state), `PlaybackService.kt` (foreground service and MediaStyle notification), `LocalMusic.kt` (audio permission and MediaStore listing), and the Go bindings `androidaudio.go` |
| `internal/app/` | UI and pages; `ui_local.go` (local music), `ui_mode.go` (playback modes), `language.go` (Spanish option and formats) |
| `internal/l10n/es.json` | Spanish catalogue (with the other five languages next to it) |
| `third_party/mygo/` | Fork of [MyGo](https://github.com/egoist/mygo) used through the `replace` directive in `go.mod` |

Build the APK (Go 1.27.3 or later, JDK 17 and the Android SDK):

```
set ANDROID_HOME=C:\Android
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot
go tool mygo build -platform android/arm64
```

The APK is written to `build.noindex/android/vinyl-0.4.54.apk` (rename it to `MySpotify-0.4.54-android-arm64.apk` to distribute that copy). Tests: `go test ./internal/...`. Guides: [Español](README.es.md), [Italiano](README.it.md), [日本語](README.ja.md), [简体中文](README.zh-CN.md), [繁體中文](README.zh-TW.md). The original desktop documentation is in [margbug01/MySpotify](https://github.com/margbug01/MySpotify).

## Notes and disclaimer

- MySpotify is a personal project. It has no connection to Spotify and is not endorsed by it.
- It uses the internal interfaces of Spotify's web player rather than a public API, and Spotify can change them at any time. Using Spotify this way likely goes against its terms of use and could get your account restricted. Use only your own account, at your own risk.
- Playing the Spotify catalogue needs a Spotify account; the APK is signed with a debug key and is meant for sideloading, not for Google Play.
- The app keeps playing local music without Spotify; only the Spotify catalogue, lyrics and videos need the network.

## Credits and license

- Original project: [margbug01/MySpotify](https://github.com/margbug01/MySpotify).
- [MyGo](https://github.com/egoist/mygo), a native UI framework for Go; [Media3 / ExoPlayer](https://github.com/androidx/media) for Android playback.
- Lyrics from [LRCLIB](https://lrclib.net/) and NetEase Cloud Music; [hls.js](https://github.com/video-dev/hls.js) (Apache-2.0) in `internal/player/web/hls.min.js`.
- Spanish translation and the Android edition added in this repository.

License [AGPL-3.0](LICENSE), following the original project. Spotify is a trademark of Spotify AB; the name MySpotify only says what it plays and implies no relationship with Spotify.
